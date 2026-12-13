// Treatment and vaccine items, used by real clicks.
import { test, expect, sleep, waitUntil, type PlayerWrapper } from '@plugwright/runner';
import { failOnServerErrors, grant, infect, placeholder, probe, waitFor, waitForDiseases, waitForPlaceholder, waitForSession, type Server } from '../support/server.js';
import { ask, count, hits, hold, messages, pair, useOn, useOnSelf, waitForEffect } from '../support/player.js';
import { BLOOD_TEST, BYPASS_REGIONS } from '../support/permissions.js';

failOnServerErrors();

/** Gives a healthy player a side effect that lasts five seconds. */
async function giveRash(server: Server, player: PlayerWrapper): Promise<void> {
    await hold(server, player, 'syrup');
    useOnSelf(player);
    await waitForPlaceholder(server, player, 'side-effects', 'Rash');
}

/** Resolves once the player dies. Call it before what kills them. */
function death(player: PlayerWrapper): { happened: () => boolean } {
    let died = false;
    player.bot.once('death', () => { died = true; });
    return { happened: () => died };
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

test('side effects: one survives a rejoin, then still ends', async ({ player, server }) => {
    await waitForSession(server, player);
    await giveRash(server, player);
    await player.rejoin();
    await waitForSession(server, player);
    expect(await placeholder(server, player, 'side-effects')).toBe('Rash');
    await waitForPlaceholder(server, player, 'side-effects', 'nothing');
    await waitForEffect(server, player, 'weakness', false);
});

test('side effects: a command clears them at once', async ({ player, server }) => {
    await waitForSession(server, player);
    await giveRash(server, player);
    expect(await server.execute(`health treat ${player.username} --sideeffects`)).toContain('Cleared all side effects');
    expect(await placeholder(server, player, 'side-effects')).toBe('nothing');
    await waitForEffect(server, player, 'weakness', false);
});

test('side effects: an unavoidable one comes with the cure, and its damage counts as the medic\'s', async ({ player, server, createPlayer }) => {
    const patient = await createPlayer();
    await pair(server, player, patient, 130);
    await infect(server, patient, 'flu');
    const before = await hits(server, patient);
    await hold(server, player, 'tonic');
    await useOn(player, patient);
    await waitForDiseases(server, patient);
    await waitFor(`hits on ${patient.username}`, () => hits(server, patient), n => n > before);
    expect(await probe(server, 'hurtby', patient.username)).toBe(player.username);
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
        return messages(player).some(m => m.includes('Nothing in the bloodstream'));
    }, { timeout: 50000, interval: 3000, message: 'the dose never faded' });
    const died = death(player);
    for (let dose = 0; dose < 4 && !died.happened(); dose++) {
        useOnSelf(player);
        await sleep(400);
    }
    await waitUntil(died.happened, { message: 'the overdose did not kill' });
    await expect(player).toHaveReceivedMessage('You overdosed on Pill');
    await ask(player, '/health bloodtest', 'Nothing in the bloodstream');
});

test('treatment: overdosing someone else tells both, and counts as the medic\'s kill', async ({ player, server, createPlayer }) => {
    const patient = await createPlayer();
    await pair(server, player, patient, 140);
    await hold(server, player, 'pill', 5);
    const died = death(patient);
    for (let dose = 0; dose < 4 && !died.happened(); dose++) {
        await useOn(player, patient);
        await sleep(400);
    }
    await waitUntil(died.happened, { message: 'the overdose did not kill' });
    await expect(player).toHaveReceivedMessage(`You overdosed ${patient.username} on Pill`);
    await expect(patient).toHaveReceivedMessage(`${player.username} overdosed you on Pill`);
    expect(await probe(server, 'hurtby', patient.username)).toBe(player.username);
});

test('items: holding one shows how to use it', async ({ player, server }) => {
    await waitForSession(server, player);
    const shown: string[] = [];
    // mineflayer has no event for this packet.
    player.bot._client.on('action_bar', (packet: unknown) => { shown.push(JSON.stringify(packet)); });
    for (const [item, hint] of [
        ['syrup', 'right-click a player to treat them'],
        ['drops', 'left-click to treat yourself'],
        ['nurse_jab', 'right-click a player to vaccinate them'],
    ]) {
        await hold(server, player, item);
        const slot = player.bot.quickBarSlot;
        player.bot.setQuickBarSlot((slot + 1) % 9);
        await sleep(200);
        shown.length = 0;
        player.bot.setQuickBarSlot(slot);
        await waitFor(`hint for ${item}`, () => [...shown], lines => lines.some(line => line.includes(hint)));
    }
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

test('vaccine: one that runs out while its owner is away no longer protects', { timeout: 60000 }, async ({ player, server }) => {
    await waitForSession(server, player);
    await hold(server, player, 'short_jab');
    useOnSelf(player);
    await expect(player).toHaveReceivedMessage('Vaccinated with Short Jab');
    await sleep(3000);
    await player.rejoin();
    await waitForSession(server, player);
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
