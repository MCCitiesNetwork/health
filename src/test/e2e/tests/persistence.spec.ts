// What must survive a quit, a reload, a broken file and a restart.
import { test, expect, sleep } from '@plugwright/runner';
import { infect, placeholder, readHealthFile, reload, waitForDiseases, waitForPlaceholder, waitForSession, writeHealthFile } from '../support/server.js';
import { ask, hold, useOnSelf, waitForEffect } from '../support/player.js';
import { saved, waitForSaved } from '../support/database.js';

test('persistence: quitting saves, and rejoining restores the disease and its effect', async ({ player, server }) => {
    await waitForSession(server, player);
    await infect(server, player, 'flu');
    await player.rejoin();
    await waitForSession(server, player);
    await waitForDiseases(server, player, 'Flu');
    await waitForEffect(server, player, 'slowness');
    expect(saved(server, player.username).diseases).toEqual(['flu']);
});

test('persistence: ten quick rejoins lose nothing', { timeout: 90000 }, async ({ player, server }) => {
    await waitForSession(server, player);
    await infect(server, player, 'flu');
    await hold(server, player, 'jab');
    useOnSelf(player);
    await expect(player).toHaveReceivedMessage('Vaccinated with Jab');
    for (let i = 0; i < 10; i++) {
        await player.rejoin();
    }
    await waitForSession(server, player);
    await waitForDiseases(server, player, 'Flu');
    await waitForPlaceholder(server, player, 'vaccines', 'Jab');
});

test('persistence: a cure is saved too', async ({ player, server }) => {
    await waitForSession(server, player);
    await infect(server, player, 'flu');
    await player.rejoin();
    await waitForSession(server, player);
    await server.execute(`health treat ${player.username}`);
    await player.rejoin();
    await waitForSession(server, player);
    await waitForDiseases(server, player);
    await waitForSaved(server, player, s => s.diseases.length === 0);
});

test('persistence: a restart with a sick player online keeps everything', { timeout: 180000, requires: { restart: true } }, async ({ player, server }) => {
    await waitForSession(server, player);
    await infect(server, player, 'flu');
    await infect(server, player, 'shine');
    await hold(server, player, 'nurse_jab');
    await hold(server, player, 'jab');
    useOnSelf(player);
    await expect(player).toHaveReceivedMessage('Vaccinated with Jab');
    await hold(server, player, 'pill');
    useOnSelf(player);
    await expect(player).toHaveReceivedMessage('You took Pill');
    const name = player.username;
    await server.restart({
        whileStopped: async () => {
            const rows = saved(server, name);
            expect(rows.diseases).toEqual(['flu', 'shine']);
            expect(rows.vaccines).toEqual(['jab']);
            expect(Object.keys(rows.bloodstream)).toEqual(['pill']);
        },
    });
    await player.rejoin();
    await waitForSession(server, player);
    await waitForDiseases(server, player, 'Flu', 'Shine');
    expect(await placeholder(server, player, 'vaccines')).toBe('Jab');
});

test('reload: a good reload keeps an online player\'s disease and effect', async ({ player, server }) => {
    await waitForSession(server, player);
    await infect(server, player, 'flu');
    await reload(server, player);
    await waitForDiseases(server, player, 'Flu');
    await waitForEffect(server, player, 'slowness');
});

test('reload: a broken disease file changes nothing and loses nobody\'s data', { timeout: 60000 }, async ({ player, server, cleanup }) => {
    await waitForSession(server, player);
    await infect(server, player, 'flu');
    const original = readHealthFile(server, 'diseases/flu.yml');
    cleanup(async () => { writeHealthFile(server, 'diseases/flu.yml', original); await reload(server, player); });
    writeHealthFile(server, 'diseases/flu.yml', 'id: flu\nname: [unclosed');
    await reload(server, player, 'Reload failed');
    await waitForDiseases(server, player, 'Flu');
    await player.rejoin();
    await waitForSession(server, player);
    await waitForDiseases(server, player, 'Flu');
});

test('reload: a broken disease file at startup keeps the saved rows', { timeout: 240000, requires: { restart: true } }, async ({ player, server }) => {
    await waitForSession(server, player);
    await infect(server, player, 'flu');
    const name = player.username;
    const original = readHealthFile(server, 'diseases/flu.yml');
    await server.restart({ whileStopped: async () => writeHealthFile(server, 'diseases/flu.yml', 'id: flu\nname: [unclosed') });
    await sleep(1000);
    expect(saved(server, name).diseases).toEqual(['flu']);
    await server.restart({ whileStopped: async () => writeHealthFile(server, 'diseases/flu.yml', original) });
    await player.rejoin();
    await waitForSession(server, player);
    await waitForDiseases(server, player, 'Flu');
});

test('reload: an edited file takes effect', async ({ player, server, cleanup }) => {
    await waitForSession(server, player);
    const original = readHealthFile(server, 'diseases/flu.yml');
    cleanup(async () => { writeHealthFile(server, 'diseases/flu.yml', original); await reload(server, player); });
    writeHealthFile(server, 'diseases/flu.yml', original.replace('Flu description', 'Edited description'));
    await reload(server, player);
    await ask(player, '/health info disease flu', 'Edited description');
});
