import { test, expect } from '@plugwright/runner';
import { failOnServerErrors, placeholder, plain, waitForSession } from '../support/server.js';
import { query } from '../support/database.js';
import { ask } from '../support/player.js';

failOnServerErrors();

test('startup: Health and the plugins it uses are enabled', async ({ server }) => {
    const reply = plain(await server.execute('plugins'));
    for (const plugin of ['Health', 'Nexo', 'WorldEdit', 'WorldGuard', 'PlaceholderAPI', 'Essentials']) {
        expect(reply).toContain(plugin);
    }
});

test('startup: every model file is loaded', async ({ player, server }) => {
    await waitForSession(server, player);
    await ask(player, '/health list treatments', 'Syrup');
    await ask(player, '/health list symptoms', 'Cough');
    await ask(player, '/health list vaccines', 'Nurse Jab');
    await ask(player, '/health list diseases', 'Stomach Bug');
});

test('startup: a new player is healthy', async ({ player, server }) => {
    await waitForSession(server, player);
    for (const name of ['diseases', 'symptoms', 'side-effects', 'vaccines']) {
        expect(await placeholder(server, player, name)).toBe('nothing');
    }
});

test('startup: the database is sound', async ({ server }) => {
    expect(query(server, 'PRAGMA integrity_check')[0].integrity_check).toBe('ok');
    expect(query(server, 'PRAGMA foreign_key_check')).toHaveLength(0);
});
