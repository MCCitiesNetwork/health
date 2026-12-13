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
        diseases: ids('SELECT DISTINCT disease_id AS id FROM PLAYER_DISEASE_LOOKUP WHERE player_uuid = ? ORDER BY id'),
        treatments: ids('SELECT DISTINCT treatment_id AS id FROM PLAYER_TREATMENT_LOOKUP WHERE player_uuid = ? ORDER BY id'),
        vaccines: ids('SELECT vaccine_id AS id FROM VACCINATION_RECORD WHERE player_uuid = ? ORDER BY id'),
        bloodstream: Object.fromEntries(
            query(server, 'SELECT treatment_id AS id, internal_amount AS amount FROM PLAYER_BLOODSTREAM WHERE player_uuid = ?', id)
                .map(row => [String(row.id), Number(row.amount)])),
    };
}

export const basins = (server: Server): string[] =>
    query(server, 'SELECT block_pos_x AS x, block_pos_y AS y, block_pos_z AS z FROM BLOCK_POSITION')
        .map(row => `${row.x} ${row.y} ${row.z}`);

export async function waitForSaved(server: Server, player: PlayerWrapper | string, check: (saved: Saved) => boolean): Promise<void> {
    const name = typeof player === 'string' ? player : player.username;
    await waitUntil(() => check(saved(server, name)), { message: 'x' })
        .catch(() => { throw new Error(`saved for ${name}: ${JSON.stringify(saved(server, name))}`); });
}
