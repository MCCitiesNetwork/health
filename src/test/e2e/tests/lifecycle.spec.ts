// Starting in the states a real server can be in: upgraded from 4.x, freshly installed, without the
// optional plugins, and with a broken configuration. Each test restarts the server at least once.
import { existsSync, readdirSync, renameSync, rmSync } from 'node:fs';
import { join } from 'node:path';
import { test, expect, sleep } from '@plugwright/runner';
import { changeWorld, consoleLines, expectErrors, failOnServerErrors, grant, healthFile, infect, readHealthFile, waitFor, waitForDiseases, waitForPlaceholder, waitForSession, writeHealthFile, type Server } from '../support/server.js';
import { ask, GROUND, hold, isBeingHurt, say, useOnSelf } from '../support/player.js';
import { basins, downgradeTo4, query, saved } from '../support/database.js';
import { SET_BASIN } from '../support/permissions.js';

failOnServerErrors();

const RESTARTS = { timeout: 240000, requires: { restart: true } };

const healthWarnings = (server: Server) => consoleLines(server).filter(line => /WARN\]: \[Health\]/.test(line));

test('upgrade: a 4.x database keeps every row, and the old file is kept beside it', RESTARTS, async ({ player, server }) => {
    await waitForSession(server, player);
    await grant(server, player, SET_BASIN);
    await infect(server, player, 'flu');
    await infect(server, player, 'shine');
    await hold(server, player, 'private_jab');
    useOnSelf(player);
    await expect(player).toHaveReceivedMessage('Vaccinated with Private Jab');
    await hold(server, player, 'pill');
    useOnSelf(player);
    await expect(player).toHaveReceivedMessage('You took Pill');
    await player.teleport(900.5, GROUND, 900.5);
    await changeWorld(server, `minecraft:setblock 902 ${GROUND} 900 minecraft:cauldron`, 'Changed the block');
    await sleep(500);
    await player.bot.lookAt(player.bot.entity.position.offset(2, 0.5, 0), true);
    await sleep(300);
    await say(player, '/health setbasin');
    await expect(player).toHaveReceivedMessage('Wash basin registered');

    const name = player.username;
    let before: unknown;
    await server.restart({
        whileStopped: async () => {
            before = [saved(server, name), basins(server)];
            downgradeTo4(server);
        },
    });
    expect([saved(server, name), basins(server)]).toEqual(before);
    expect(saved(server, name).diseases).toEqual(['flu', 'shine']);
    expect(saved(server, name).vaccines).toEqual(['private-jab']);
    expect(Object.keys(saved(server, name).bloodstream)).toEqual(['pill']);
    expect(basins(server)).toContain(`902 ${GROUND} 900`);
    expect(query(server, 'PRAGMA integrity_check')[0].integrity_check).toBe('ok');
    expect(query(server, 'PRAGMA foreign_key_check')).toHaveLength(0);
    expect(existsSync(healthFile(server, 'database-pre-v3.db'))).toBe(true);
    expect(healthWarnings(server).some(line => line.includes('Upgraded from Health 4.x'))).toBe(true);

    await player.rejoin();
    await waitForSession(server, player);
    await waitForDiseases(server, player, 'Flu', 'Shine');
    await waitForPlaceholder(server, player, 'vaccines', 'Private Jab');
});

test('install: Health starts with no files of its own, and writes its defaults', RESTARTS, async ({ server }) => {
    const health = healthFile(server, '');
    const aside = join(server.directory!, 'health-aside');
    await server.restart({ whileStopped: async () => renameSync(health, aside) });
    try {
        for (const file of ['configuration.yml', 'messages.yml', 'database.db', 'defaults/configuration.yml', 'defaults/messages.yml', 'defaults/examples.yml']) {
            expect(`${file}=${existsSync(healthFile(server, file))}`).toBe(`${file}=true`);
        }
        expect(await server.execute('health list diseases')).toContain('Diseases');
        // Nothing else: a warning here would greet every new operator.
        expect(healthWarnings(server).filter(line => !line.includes('the folder did not exist'))).toEqual([]);
    } finally {
        await server.restart({
            whileStopped: async () => {
                rmSync(health, { recursive: true });
                renameSync(aside, health);
            },
        });
    }
});

test('install: Health works without Essentials and PlaceholderAPI', RESTARTS, async ({ player, server }) => {
    const plugins = join(server.directory!, 'plugins');
    const optional = readdirSync(plugins).filter(file => /^(EssentialsX|PlaceholderAPI).*\.jar$/.test(file));
    expect(optional).toHaveLength(2);
    await server.restart({ whileStopped: async () => optional.forEach(file => renameSync(join(plugins, file), join(plugins, `${file}.off`))) });
    try {
        await player.rejoin();
        // The usual helpers read placeholders, so this repeats the command until the session has loaded.
        await waitFor('infecting', () => infect(server, player, 'wound'), reply => reply.includes('Gave Wound'));
        expect(await isBeingHurt(server, player)).toBe(true);
        await ask(player, '/health symptoms', 'Bleeding');
    } finally {
        await server.restart({ whileStopped: async () => optional.forEach(file => renameSync(join(plugins, `${file}.off`), join(plugins, file))) });
    }
});

test('startup: a broken configuration disables Health and leaves the database alone', RESTARTS, async ({ player, server }) => {
    expectErrors();
    await waitForSession(server, player);
    await infect(server, player, 'flu');
    const name = player.username;
    const original = readHealthFile(server, 'configuration.yml');
    await server.restart({ whileStopped: async () => writeHealthFile(server, 'configuration.yml', 'scope: [unclosed') });
    try {
        expect(consoleLines(server).some(line => line.includes('Health could not start; disabling.'))).toBe(true);
        expect(saved(server, name).diseases).toEqual(['flu']);
    } finally {
        await server.restart({ whileStopped: async () => writeHealthFile(server, 'configuration.yml', original) });
    }
    await player.rejoin();
    await waitForSession(server, player);
    await waitForDiseases(server, player, 'Flu');
});
