// Reads Health's database file. The SQL is kept here, so a schema change is made in one place.
import { createHash } from 'node:crypto';
import { readFileSync, renameSync, rmSync } from 'node:fs';
import { DatabaseSync } from 'node:sqlite';
import { expect, type PlayerWrapper } from '@plugwright/runner';
import { healthFile, waitFor, type Server } from './server.js';

/** The id an offline-mode server gives a name. */
function offlineId(name: string): Buffer {
    const id = createHash('md5').update(`OfflinePlayer:${name}`).digest();
    id[6] = (id[6] & 0x0f) | 0x30;
    id[8] = (id[8] & 0x3f) | 0x80;
    return id;
}

export interface Saved {
    diseases: string[];
    treatments: string[];
    vaccines: string[];
    bloodstream: Record<string, number>;
}

function query(server: Server, sql: string, ...params: (string | Buffer)[]): Record<string, unknown>[] {
    const database = new DatabaseSync(healthFile(server, 'database.db'), { readOnly: true });
    try {
        return database.prepare(sql).all(...params) as Record<string, unknown>[];
    } finally {
        database.close();
    }
}

/** What is saved for a player, on disk. */
export function saved(server: Server, name: string): Saved {
    const id = offlineId(name);
    const ids = (sql: string) => query(server, sql, id).map(row => String(row.id));
    return {
        diseases: ids('SELECT DISTINCT diseaseId AS id FROM PlayerDisease WHERE playerUuid = ? ORDER BY id'),
        treatments: ids('SELECT DISTINCT treatmentId AS id FROM PlayerTreatment WHERE playerUuid = ? ORDER BY id'),
        vaccines: ids('SELECT vaccineId AS id FROM VaccinationRecord WHERE playerUuid = ? ORDER BY id'),
        bloodstream: Object.fromEntries(
            query(server, 'SELECT treatmentId AS id, internalAmount AS amount FROM PlayerBloodstream WHERE playerUuid = ?', id)
                .map(row => [String(row.id), Number(row.amount)])),
    };
}

export const basins = (server: Server): string[] =>
    query(server, 'SELECT blockPosX AS x, blockPosY AS y, blockPosZ AS z FROM BlockPosition')
        .map(row => `${row.x} ${row.y} ${row.z}`);

/** Throws unless the file is intact and every row it refers to exists. */
export function expectSoundDatabase(server: Server): void {
    expect(query(server, 'PRAGMA integrity_check')[0].integrity_check).toBe('ok');
    expect(query(server, 'PRAGMA foreign_key_check')).toHaveLength(0);
}

export async function waitForSaved(server: Server, player: PlayerWrapper, check: (saved: Saved) => boolean): Promise<void> {
    await waitFor(`saved for ${player.username}`, () => saved(server, player.username), check);
}

/** Turns the database into one Health 4.x would have left, with the same rows. The server must be stopped. */
export function downgradeTo4(server: Server): void {
    const current = healthFile(server, 'database.db');
    const old = healthFile(server, 'database-4.db');
    const migration = (name: string) =>
        readFileSync(new URL(`../../../../main/resources/sql/migrations/${name}.sql`, import.meta.url), 'utf8');
    rmSync(old, { force: true });
    const database = new DatabaseSync(old);
    try {
        database.exec(migration('V1__initial_schema'));
        database.exec(migration('V2__player_bloodstream'));
        database.prepare('ATTACH DATABASE ? AS now').run(current);
        database.exec(`
            INSERT INTO DISEASE SELECT diseaseId FROM now.Disease;
            INSERT INTO SYMPTOM SELECT symptomId FROM now.Symptom;
            INSERT INTO TREATMENT SELECT treatmentId FROM now.Treatment;
            INSERT INTO VACCINE SELECT vaccineId FROM now.Vaccine;
            INSERT INTO VACCINATION_RECORD SELECT vaccinationRecordId, playerUuid, vaccineId, vaccineExpiryDate FROM now.VaccinationRecord;
            INSERT INTO PLAYER_DISEASE_LOOKUP SELECT playerUuid, diseaseId, symptomId FROM now.PlayerDiseaseSymptom;
            INSERT INTO PLAYER_TREATMENT_LOOKUP SELECT playerUuid, treatmentId, symptomId FROM now.PlayerTreatment;
            INSERT INTO PLAYER_BLOODSTREAM SELECT playerUuid, treatmentId, internalAmount FROM now.PlayerBloodstream;
            INSERT INTO BLOCK_POSITION SELECT blockPosWorld, blockPosX, blockPosY, blockPosZ FROM now.BlockPosition;
            CREATE TABLE schema_version (
                version INTEGER NOT NULL PRIMARY KEY,
                description TEXT NOT NULL,
                applied_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
            );
            INSERT INTO schema_version (version, description) VALUES (1, 'initial schema'), (2, 'player bloodstream');
        `);
    } finally {
        database.close();
    }
    for (const suffix of ['-wal', '-shm']) rmSync(current + suffix, { force: true });
    renameSync(old, current);
}
