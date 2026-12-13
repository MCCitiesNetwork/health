// Console helpers: the probe plugin, LuckPerms, PlaceholderAPI and Health's files.
import { readFileSync, writeFileSync } from 'node:fs';
import { join } from 'node:path';
import { stripVTControlCharacters } from 'node:util';
import { afterEach, expect, poll, waitUntil, type PlayerWrapper, type ServerWrapper, type TestContext } from '@plugwright/runner';
import { RELOAD } from './permissions.js';
import { say } from './player.js';

/** The parts of plugwright's `server` these helpers use. */
export type Server = Pick<ServerWrapper, 'execute' | 'directory' | 'restart' | 'session' | 'startIndex'>;

/** Reads a value until `done` accepts it, and returns it. A timeout reports the last value read. */
export async function waitFor<T>(what: string, read: () => T | Promise<T>, done: (value: T) => boolean, timeout = 8000): Promise<T> {
    let last: T;
    const [value] = await poll(async () => {
        last = await read();
        return done(last) ? [last] : undefined;
    }, { timeout, interval: 250, message: () => `${what}; last was ${JSON.stringify(last)}` });
    return value;
}

/** Whether something becomes true within a time in which it may well not. */
export const happens = (check: () => boolean | Promise<boolean>, timeout: number): Promise<boolean> =>
    waitUntil(check, { timeout }).then(() => true, () => false);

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
    await waitFor(command, async () => plain(await server.execute(command)), reply => reply.includes(done), 10000);
}

/** Whether the player has a permission. */
export const holds = async (server: Server, player: PlayerWrapper, node: string): Promise<boolean> =>
    await probe(server, 'perm', player.username, node) === 'true';

/** Sets a permission through LuckPerms and waits until the online player has that value. */
export async function grant(server: Server, player: PlayerWrapper, node: string, value = true): Promise<void> {
    await server.execute(`lp user ${player.username} permission set ${node} ${value}`);
    await waitFor(`${node} for ${player.username}`, () => holds(server, player, node), held => held === value, 10000);
}

/** A `%health_...%` placeholder's value for a player. */
export async function placeholder(server: Server, player: PlayerWrapper, name: string): Promise<string> {
    return plain(await server.execute(`papi parse ${player.username} %health_${name}%`)).trim();
}

export async function waitForPlaceholder(server: Server, player: PlayerWrapper, name: string, value: string): Promise<void> {
    await waitFor(`%health_${name}% for ${player.username}, expected "${value}"`,
        () => placeholder(server, player, name), text => text === value);
}

export const NOTHING = 'nothing';

export const infect = (server: Server, player: PlayerWrapper, disease: string) =>
    server.execute(`health give disease ${disease} --player ${player.username}`).then(plain);

/** Waits until Health has loaded the player's records. */
export async function waitForSession(server: Server, ...players: PlayerWrapper[]): Promise<void> {
    for (const player of players) {
        await waitFor(`Health session for ${player.username}`,
            () => placeholder(server, player, 'diseases'), text => text !== '...');
    }
}

/** Waits for the player's diseases, as Health names them, in any order. */
export async function waitForDiseases(server: Server, player: PlayerWrapper, ...names: string[]): Promise<void> {
    const sorted = (text: string) => text.split(', ').sort().join();
    const expected = names.length === 0 ? NOTHING : names.join(', ');
    await waitFor(`diseases of ${player.username}, expected "${expected}"`,
        () => placeholder(server, player, 'diseases'), text => sorted(text) === sorted(expected), 10000);
}

/** A file in Health's data folder. */
export function healthFile(server: Server, relative: string): string {
    if (!server.directory) throw new Error('This environment has no server directory');
    return join(server.directory, 'plugins', 'Health', relative);
}

export const readHealthFile = (server: Server, relative: string) => readFileSync(healthFile(server, relative), 'utf8');

export const writeHealthFile = (server: Server, relative: string, text: string) =>
    writeFileSync(healthFile(server, relative), text, 'utf8');

/** Changes one of Health's files for the length of a test. Does not reload. */
export function editHealthFile({ server, player, cleanup }: TestContext, relative: string, change: (text: string) => string): void {
    const original = readHealthFile(server, relative);
    const changed = change(original);
    if (changed === original) throw new Error(`${relative} does not contain what the test changes`);
    cleanup(async () => { writeHealthFile(server, relative, original); await reload(server, player); });
    writeHealthFile(server, relative, changed);
}

/** Runs `/health reload` as a player: RCON closes before the answer comes. */
export async function reload(server: Server, player: PlayerWrapper, expected = 'Reload complete'): Promise<void> {
    await grant(server, player, RELOAD);
    await say(player, '/health reload');
    await expect(player).toHaveReceivedMessage(expected, { timeout: 10000 });
}

/** What the console has printed since the test began, across restarts. */
export const consoleLines = (server: Server): string[] =>
    server.session.consoleLog.slice(server.startIndex).map(line => stripVTControlCharacters(line));

const HEALTH_ERROR = /ERROR\]: \[Health\]|Could not pass event \S+ to Health\b|for Health v\S+ generated an exception/;
let errorsExpected = false;

/** For a test that breaks something on purpose. */
export function expectErrors(): void {
    errorsExpected = true;
}

/** Fails a test during which Health logged an error, which no player would have seen. Every spec file calls it. */
export function failOnServerErrors(): void {
    afterEach(({ server }) => {
        const errors = errorsExpected ? [] : consoleLines(server).filter(line => HEALTH_ERROR.test(line));
        errorsExpected = false;
        expect(errors).toEqual([]);
    });
}
