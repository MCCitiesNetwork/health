// Console helpers: the probe plugin, LuckPerms, PlaceholderAPI and Health's files.
import { readFileSync, writeFileSync } from 'node:fs';
import { join } from 'node:path';
import { waitUntil, expect, type PlayerWrapper } from '@plugwright/runner';
import { RELOAD } from './permissions.js';
import { say } from './player.js';

/** The parts of plugwright's `server` these helpers use. */
export interface Server {
    execute(cmd: string, timeoutMs?: number): Promise<string>;
    readonly directory: string | null;
    restart(options?: { whileStopped?: () => Promise<void> }): Promise<void>;
}

export function plain(text: string): string {
    return text.replace(/§./g, '');
}

/** Runs `/probe ...` and returns its answer; an error answer throws. */
export async function probe(server: Server, ...args: string[]): Promise<string> {
    const reply = plain(await server.execute(`probe ${args.join(' ')}`));
    // A late answer to an earlier command can share the reply: LuckPerms answers asynchronously.
    const line = reply.split('\n').map(l => l.trim()).filter(l => l.startsWith('probe: ')).pop();
    if (line === undefined || line.startsWith('probe: error')) {
        throw new Error(`probe ${args.join(' ')}: ${JSON.stringify(reply)}`);
    }
    return line.slice('probe: '.length);
}

/** Repeats a block command until it is done: the server refuses it while a chunk it touches is
 *  still loading, as just after a teleport. */
export async function changeWorld(server: Server, command: string, done: string): Promise<void> {
    let reply = '';
    await waitUntil(async () => (reply = plain(await server.execute(command))).includes(done), { timeout: 10000, message: 'x' })
        .catch(() => { throw new Error(`${command}: ${JSON.stringify(reply)}`); });
}

/** Sets a permission through LuckPerms and waits until the online player has that value. */
export async function grant(server: Server, player: PlayerWrapper, node: string, value = true): Promise<void> {
    await server.execute(`lp user ${player.username} permission set ${node} ${value}`);
    await waitUntil(async () => (await probe(server, 'perm', player.username, node)) === String(value), {
        timeout: 10000, message: `${player.username} never got ${node}=${value}`,
    });
}

/** A `%health_...%` placeholder's value for a player. */
export async function placeholder(server: Server, player: PlayerWrapper, name: string): Promise<string> {
    return plain(await server.execute(`papi parse ${player.username} %health_${name}%`)).trim();
}

export async function waitForPlaceholder(server: Server, player: PlayerWrapper, name: string, value: string, timeout = 8000): Promise<void> {
    let last = '';
    await waitUntil(async () => (last = await placeholder(server, player, name)) === value, { timeout, message: 'x' })
        .catch(() => { throw new Error(`${player.username}: %health_${name}% is "${last}", expected "${value}"`); });
}

export const NOTHING = 'nothing';

export const infect = (server: Server, player: PlayerWrapper, disease: string) =>
    server.execute(`health give disease ${disease} --player ${player.username}`).then(plain);

/** Waits until Health has loaded the player's records. */
export async function waitForSession(server: Server, player: PlayerWrapper): Promise<void> {
    await waitUntil(async () => (await placeholder(server, player, 'diseases')) !== '...', {
        timeout: 8000, message: `${player.username} has no Health session`,
    });
}

/** Waits for the player's diseases, as Health names them, in any order. */
export async function waitForDiseases(server: Server, player: PlayerWrapper, ...names: string[]): Promise<void> {
    let last = '';
    const sorted = (text: string) => text.split(', ').sort().join();
    await waitUntil(async () => {
        last = await placeholder(server, player, 'diseases');
        return sorted(last) === sorted(names.length === 0 ? NOTHING : names.join(', '));
    }, { timeout: 10000, message: 'x' })
        .catch(() => { throw new Error(`${player.username} has "${last}", expected ${JSON.stringify(names)}`); });
}

function healthFile(server: Server, relative: string): string {
    if (!server.directory) throw new Error('This environment has no server directory');
    return join(server.directory, 'plugins', 'Health', relative);
}

export const readHealthFile = (server: Server, relative: string) => readFileSync(healthFile(server, relative), 'utf8');

export const writeHealthFile = (server: Server, relative: string, text: string) =>
    writeFileSync(healthFile(server, relative), text, 'utf8');

/** Runs `/health reload` as a player: RCON closes before the answer comes. */
export async function reload(server: Server, player: PlayerWrapper, expected = 'Reload complete'): Promise<void> {
    await grant(server, player, RELOAD);
    await say(player, '/health reload');
    await expect(player).toHaveReceivedMessage(expected, { timeout: 10000 });
}
