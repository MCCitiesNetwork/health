import { test, expect, waitUntil, type PlayerWrapper } from '@plugwright/runner';
import { editHealthFile, failOnServerErrors, grant, infect, placeholder, probe, reload, waitFor, waitForDiseases, waitForSession, type Server } from '../support/server.js';
import { ask, count, isBeingHurt, waitForEffect, watchDeath } from '../support/player.js';
import { BYPASS } from '../support/permissions.js';

failOnServerErrors();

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
    expect(await isBeingHurt(server, player)).toBe(true);
    await server.execute(`health treat ${player.username} --disease wound`);
    await waitForDiseases(server, player);
    expect(await isBeingHurt(server, player)).toBe(false);
});

test('symptoms: they pause while a player is AFK in Essentials', { timeout: 60000 }, async ({ player, server }) => {
    await waitForSession(server, player);
    await infect(server, player, 'wound');
    expect(await isBeingHurt(server, player)).toBe(true);
    await server.execute(`essentials:afk ${player.username}`);
    expect(await isBeingHurt(server, player)).toBe(false);
    await server.execute(`essentials:afk ${player.username}`);
    expect(await isBeingHurt(server, player)).toBe(true);
});

test('symptoms: they pause for a sick player who gains health.bypass', { timeout: 60000 }, async ({ player, server }) => {
    await waitForSession(server, player);
    await infect(server, player, 'wound');
    expect(await isBeingHurt(server, player)).toBe(true);
    await grant(server, player, BYPASS);
    expect(await isBeingHurt(server, player)).toBe(false);
    await waitForDiseases(server, player, 'Wound');
});

test('symptoms: a sound plays again and again', async ({ player, server }) => {
    await waitForSession(server, player);
    let heard = 0;
    player.bot.on('soundEffectHeard', name => { if (name.endsWith('block.lava.pop')) heard++; });
    await infect(server, player, 'flu');
    await waitUntil(() => heard >= 2, { timeout: 8000, message: 'the cough was not heard twice' });
});

const waitForGlow = (server: Server, player: PlayerWrapper, glowing: boolean) =>
    waitFor(`glowing of ${player.username}`, () => probe(server, 'glowing', player.username), value => value === String(glowing));

test('symptoms: glowing, its team colour, and its end', async ({ player, server }) => {
    await waitForSession(server, player);
    await infect(server, player, 'shine');
    await waitForGlow(server, player, true);
    expect(await server.execute(`papi parse ${player.username} [%health_team_colour%]`)).toMatch(/[&§]c/);
    await server.execute(`health treat ${player.username}`);
    await waitForGlow(server, player, false);
    expect(await placeholder(server, player, 'team_colour')).toBe('');
});

test('symptoms: a glow removed from its file ends with the reload', { timeout: 60000 }, async context => {
    const { player, server } = context;
    await waitForSession(server, player);
    await infect(server, player, 'shine');
    await waitForGlow(server, player, true);
    editHealthFile(context, 'symptoms/glowing.yml', text => text.replace(/actions:[^]*sounds/, 'actions: []\nsounds'));
    await reload(server, player);
    await waitForGlow(server, player, false);
    await waitForDiseases(server, player, 'Shine');
});

test('symptoms: one that two diseases cause lasts until both are cured', async ({ player, server }) => {
    await waitForSession(server, player);
    await infect(server, player, 'flu');
    await infect(server, player, 'concussion');
    await waitForEffect(server, player, 'slowness');
    await server.execute(`health treat ${player.username} --disease flu`);
    await waitForDiseases(server, player, 'Concussion');
    await waitForEffect(server, player, 'slowness');
    await server.execute(`health treat ${player.username} --disease concussion`);
    await waitForEffect(server, player, 'slowness', false);
});

test('symptoms: commands run with the player\'s name', async ({ player, server }) => {
    await waitForSession(server, player);
    await infect(server, player, 'madness');
    await expect(player).toHaveReceivedMessage(`${player.username} hears voices`);
});

test('symptoms: vomiting drops items nobody can pick up, and they vanish', { timeout: 60000 }, async ({ player, server }) => {
    await waitForSession(server, player);
    await infect(server, player, 'stomach-bug');
    const dropped = async () => Number(await probe(server, 'dropped', player.username, 'soul_sand'));
    await waitFor('dropped items', dropped, n => n >= 3);
    expect(count(player, 'soul_sand')).toBe(0);
    await server.execute(`health treat ${player.username}`);
    await waitFor('dropped items', dropped, n => n === 0, 15000);
});

test('symptoms: dying does not cure, and the effects return', async ({ player, server }) => {
    await waitForSession(server, player);
    await infect(server, player, 'flu');
    await waitForEffect(server, player, 'slowness');
    const death = watchDeath(player);
    await server.execute(`minecraft:kill ${player.username}`);
    await death.died();
    await waitForEffect(server, player, 'slowness');
    expect(await placeholder(server, player, 'diseases')).toBe('Flu');
});
