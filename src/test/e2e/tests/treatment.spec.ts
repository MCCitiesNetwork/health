// Treatment and vaccine items, used by real clicks.
import { test, expect, sleep, waitUntil, type PlayerWrapper } from '@plugwright/runner';
import { grant, infect, placeholder, probe, waitForDiseases, waitForPlaceholder, waitForSession, type Server } from '../support/server.js';
import { ask, count, hold, useOn, useOnSelf, waitForEffect } from '../support/player.js';
import { BLOOD_TEST, BYPASS_REGIONS } from '../support/permissions.js';

const GROUND = -60;

/** Stands a medic and a patient face to face. */
async function pair(server: Server, medic: PlayerWrapper, patient: PlayerWrapper, x: number, z = x): Promise<void> {
    await waitForSession(server, medic);
    await waitForSession(server, patient);
    await medic.teleport(x + 0.5, GROUND, z + 0.5);
    await patient.teleport(x + 2.5, GROUND, z + 0.5);
}

test('treatment: an item cures its user, is used up, and announces it', async ({ player, server }) => {
    await waitForSession(server, player);
    await infect(server, player, 'flu');
    await hold(server, player, 'syrup', 2);
    useOnSelf(player);
    await expect(player).toHaveReceivedMessage('You recover from Flu.');
    await expect(player).toHaveReceivedMessage('You took Syrup');
    await expect(player).toHaveReceivedMessage(`receipt for ${player.username}`);
    await waitForDiseases(server, player);
    await waitUntil(() => count(player, 'paper') === 1, { message: 'the item was not used up' });
    expect(await probe(server, 'cured', player.username)).toBe(`${player.username} syrup`);
});

test('treatment: the wrong item cures nothing and causes a side effect that ends', async ({ player, server }) => {
    await waitForSession(server, player);
    await infect(server, player, 'wound');
    await server.execute(`minecraft:effect give ${player.username} minecraft:regeneration 60 3`);
    await hold(server, player, 'syrup');
    useOnSelf(player);
    await expect(player).toHaveReceivedMessage('Your skin itches.');
    await waitForEffect(server, player, 'weakness');
    await ask(player, '/health sideeffects', 'Rash');
    await waitForDiseases(server, player, 'Wound');
    expect(await probe(server, 'cured', player.username)).toBe('none');
    await waitForEffect(server, player, 'weakness', false);
    await waitForPlaceholder(server, player, 'side-effects', 'nothing');
});

test('treatment: treating another player', async ({ player, server, createPlayer }) => {
    const patient = await createPlayer();
    await pair(server, player, patient, 100);
    await infect(server, patient, 'flu');
    await hold(server, player, 'syrup');
    await useOn(player, patient);
    await expect(player).toHaveReceivedMessage(`You treated ${patient.username} with Syrup`);
    await expect(patient).toHaveReceivedMessage(`${player.username} treated you with Syrup`);
    await waitForDiseases(server, patient);
    expect(await probe(server, 'cured', patient.username)).toBe(`${player.username} syrup`);
});

test('treatment: an item for others only, and one for oneself only', async ({ player, server, createPlayer }) => {
    const patient = await createPlayer();
    await pair(server, player, patient, 110);
    await infect(server, player, 'flu');
    await infect(server, patient, 'flu');
    await hold(server, player, 'injection');
    useOnSelf(player);
    await expect(player).toHaveReceivedMessage('can’t be used on yourself');
    await useOn(player, patient);
    await waitForDiseases(server, patient);
    await infect(server, patient, 'flu');
    await hold(server, player, 'drops');
    await useOn(player, patient);
    await expect(player).toHaveReceivedMessage('can’t be given to another player');
    await waitForDiseases(server, patient, 'Flu');
    expect(count(player, 'paper')).toBe(1);
});

test('treatment: a closed region refuses, unless the medic may bypass it', async ({ player, server, createPlayer }) => {
    const patient = await createPlayer();
    await pair(server, player, patient, 205);
    await infect(server, patient, 'flu');
    await hold(server, player, 'injection');
    await useOn(player, patient);
    await expect(player).toHaveReceivedMessage('You can’t treat anyone here');
    await waitForDiseases(server, patient, 'Flu');
    await grant(server, player, BYPASS_REGIONS);
    await useOn(player, patient);
    await waitForDiseases(server, patient);
});

test('treatment: doses show in a blood test, fade, and too many kill', { timeout: 60000 }, async ({ player, server }) => {
    await waitForSession(server, player);
    await grant(server, player, BLOOD_TEST);
    await ask(player, '/health bloodtest', 'Nothing in the bloodstream');
    await hold(server, player, 'pill', 5);
    useOnSelf(player);
    await expect(player).toHaveReceivedMessage('You took Pill');
    await ask(player, '/health bloodtest', /Pill · 0\.(20|10)/);
    await waitUntil(async () => {
        await ask(player, '/health bloodtest', /blood test/);
        await sleep(500);
        return player.messageBuffer.slice().some(m => m.includes('Nothing in the bloodstream'));
    }, { timeout: 50000, interval: 3000, message: 'the dose never faded' });
    let died = false;
    player.bot.once('death', () => { died = true; });
    for (let dose = 0; dose < 4 && !died; dose++) {
        useOnSelf(player);
        await sleep(400);
    }
    await waitUntil(() => died, { message: 'the overdose did not kill' });
    await expect(player).toHaveReceivedMessage('You overdosed on Pill');
});

test('vaccine: protects its user from the disease until it expires', { timeout: 60000 }, async ({ player, server }) => {
    await waitForSession(server, player);
    await hold(server, player, 'short_jab');
    useOnSelf(player);
    await expect(player).toHaveReceivedMessage('Vaccinated with Short Jab · protected for 3 seconds');
    expect(await infect(server, player, 'flu')).toContain('is immune to');
    expect(await infect(server, player, 'wound')).toContain('Gave Wound');
    await server.execute(`health treat ${player.username}`);
    await waitForPlaceholder(server, player, 'vaccines', 'nothing');
    expect(await infect(server, player, 'flu')).toContain('Gave Flu');
});

test('vaccine: given to another player, and the two one-way vaccines', async ({ player, server, createPlayer }) => {
    const patient = await createPlayer();
    await pair(server, player, patient, 120);
    await hold(server, player, 'nurse_jab');
    useOnSelf(player);
    await expect(player).toHaveReceivedMessage('can’t be used on yourself');
    await useOn(player, patient);
    await expect(player).toHaveReceivedMessage(`Vaccinated ${patient.username} with Nurse Jab · protected for 1 hour`);
    await expect(patient).toHaveReceivedMessage(`${player.username} vaccinated you with Nurse Jab`);
    await hold(server, player, 'private_jab');
    await useOn(player, patient);
    await expect(player).toHaveReceivedMessage('can’t be given to another player');
    expect(await placeholder(server, patient, 'vaccines')).toBe('Nurse Jab');
});
