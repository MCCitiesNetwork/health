import { test, expect, waitUntil } from '@plugwright/runner';
import { infect, placeholder, probe, waitForDiseases, waitForSession } from '../support/server.js';
import { ask, waitForEffect } from '../support/player.js';

test('symptoms: an infected player is told, and gets the potion effect until treated', async ({ player, server }) => {
    await waitForSession(server, player);
    await infect(server, player, 'flu');
    await expect(player).toHaveReceivedMessage('You caught Flu.');
    await expect(player).toHaveReceivedMessage('You start coughing.');
    await waitForEffect(server, player, 'slowness');
    await ask(player, '/health symptoms', 'Cough');
    await server.execute(`health treat ${player.username}`);
    await expect(player).toHaveReceivedMessage('You recover from Flu.');
    await waitForEffect(server, player, 'slowness', false);
    await waitForDiseases(server, player);
    await ask(player, '/health symptoms', 'No active symptoms');
});

test('symptoms: damage repeats until the cure', async ({ player, server }) => {
    await waitForSession(server, player);
    await infect(server, player, 'wound');
    const health = async () => Number(await probe(server, 'health', player.username));
    await waitUntil(async () => (await health()) <= 16, { timeout: 8000, message: 'the bleeding never hurt twice' });
    await server.execute(`health treat ${player.username} --disease wound`);
    await waitForDiseases(server, player);
    const after = await health();
    await new Promise(resolve => setTimeout(resolve, 2500));
    expect(await health()).toBeGreaterThanOrEqual(after);
});

test('symptoms: glowing, its team colour, and its end', async ({ player, server }) => {
    await waitForSession(server, player);
    await infect(server, player, 'shine');
    await waitUntil(async () => (await probe(server, 'glowing', player.username)) === 'true', { message: 'never glowed' });
    expect(await server.execute(`papi parse ${player.username} [%health_team_colour%]`)).toMatch(/[&§]c/);
    await server.execute(`health treat ${player.username}`);
    await waitUntil(async () => (await probe(server, 'glowing', player.username)) === 'false', { message: 'still glowing' });
});

test('symptoms: commands run with the player\'s name', async ({ player, server }) => {
    await waitForSession(server, player);
    await infect(server, player, 'madness');
    await expect(player).toHaveReceivedMessage(`${player.username} hears voices`);
});

test('symptoms: vomiting drops items nobody can pick up', async ({ player, server }) => {
    await waitForSession(server, player);
    await infect(server, player, 'stomach-bug');
    await waitUntil(async () => Number(await probe(server, 'dropped', player.username, 'soul_sand')) >= 3, {
        timeout: 8000, message: 'nothing was dropped',
    });
    expect(player.bot.inventory.items().filter(i => i.name === 'soul_sand')).toHaveLength(0);
});

test('symptoms: dying does not cure, and the effects return', async ({ player, server }) => {
    await waitForSession(server, player);
    await infect(server, player, 'flu');
    await waitForEffect(server, player, 'slowness');
    await server.execute(`minecraft:kill ${player.username}`);
    await waitForEffect(server, player, 'slowness');
    expect(await placeholder(server, player, 'diseases')).toBe('Flu');
});
