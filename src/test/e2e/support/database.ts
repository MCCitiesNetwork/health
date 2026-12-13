// Reads Health's database file. The SQL is kept here, so a schema change is made in one place.
import { createHash } from 'node:crypto';
import { join } from 'node:path';
import { DatabaseSync } from 'node:sqlite';
import { waitUntil, type PlayerWrapper } from '@plugwright/runner';
import type { Server } from './server.js';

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

export function query(server: Server, sql: string, ...params: (string | Buffer)[]): Record<string, unknown>[] {
    const database = new DatabaseSync(join(server.directory!, 'plugins', 'Health', 'database.db'), { readOnly: true });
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

export async function waitForSaved(server: Server, player: PlayerWrapper | string, check: (saved: Saved) => boolean): Promise<void> {
    const name = typeof player === 'string' ? player : player.username;
    await waitUntil(() => check(saved(server, name)), { message: 'x' })
        .catch(() => { throw new Error(`saved for ${name}: ${JSON.stringify(saved(server, name))}`); });
}
