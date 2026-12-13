// Every way to catch a disease, and what stops it.
import { test, expect, sleep, waitUntil, type PlayerWrapper } from '@plugwright/runner';
import { changeWorld, grant, infect, probe, waitForDiseases, waitForSession, type Server } from '../support/server.js';
import { holdVanilla } from '../support/player.js';
import { BYPASS } from '../support/permissions.js';

const GROUND = -60;

/** Repeats an event until it infects: Health looks at what happened once a second. */
async function until(server: Server, player: PlayerWrapper, disease: string, event: () => Promise<unknown>): Promise<void> {
    for (let attempt = 0; attempt < 8; attempt++) {
        await event();
        try {
            await waitUntil(() => player.messageBuffer.slice().some(m => m.includes(`You caught ${disease}.`)), { timeout: 1500, message: 'x' });
            await waitForDiseases(server, player, disease);
            return;
        } catch {
            await server.execute(`minecraft:effect give ${player.username} minecraft:instant_health 1 5`);
        }
    }
    throw new Error(`${player.username} never caught ${disease}`);
}

test('infection: eating a listed food', { timeout: 60000 }, async ({ player, server }) => {
    await waitForSession(server, player);
    await holdVanilla(server, player, 'rotten_flesh', 16);
    await until(server, player, 'Food Poisoning', async () => {
        await server.execute(`minecraft:effect give ${player.username} minecraft:hunger 2 255 true`);
        await waitUntil(() => player.bot.food < 20, { timeout: 8000, message: 'the bot never got hungry' });
        await player.bot.consume();
    });
});

test('infection: standing in a listed biome', async ({ player, server }) => {
    await waitForSession(server, player);
    await player.teleport(400.5, GROUND, 400.5);
    await waitForDiseases(server, player);
    await changeWorld(server, 'minecraft:fillbiome 392 -64 392 408 -52 408 minecraft:jungle', 'biome entry/entries set');
    await waitForDiseases(server, player, 'Jungle Fever');
});

test('infection: enough damage of a listed kind, and not less', { timeout: 60000 }, async ({ player, server }) => {
    await waitForSession(server, player);
    for (let i = 0; i < 4; i++) {
        await server.execute(`minecraft:damage ${player.username} 1 minecraft:fall`);
        await sleep(1100);
    }
    await waitForDiseases(server, player);
    await until(server, player, 'Concussion', () => server.execute(`minecraft:damage ${player.username} 4 minecraft:fall`));
});

test('infection: being hurt by a listed mob', { timeout: 60000 }, async ({ player, server, cleanup }) => {
    await waitForSession(server, player);
    await player.teleport(430.5, GROUND, 430.5);
    cleanup(async () => { await server.execute('minecraft:kill @e[tag=e2e]'); });
    await server.execute(`minecraft:execute at ${player.username} run summon minecraft:wolf ~3 ~ ~ {NoAI:1b,Tags:["e2e"]}`);
    await until(server, player, 'Rabies', () =>
        server.execute(`minecraft:damage ${player.username} 3 minecraft:mob_attack by @e[tag=e2e,limit=1]`));
});

test('infection: being near a listed mob', async ({ player, server, cleanup }) => {
    await waitForSession(server, player);
    await player.teleport(460.5, GROUND, 460.5);
    cleanup(async () => { await server.execute('minecraft:kill @e[tag=e2e]'); });
    await server.execute(`minecraft:execute at ${player.username} run summon minecraft:silverfish ~3 ~ ~ {NoAI:1b,Tags:["e2e"]}`);
    await waitForDiseases(server, player, 'Rat Fever');
});

test('infection: body temperature', async ({ player, server }) => {
    await waitForSession(server, player);
    await holdVanilla(server, player, 'lava_bucket');
    await waitForDiseases(server, player, 'Heatstroke');
});

test('infection: a contagious disease reaches the player beside the sick one, not one further off', async ({ player, server, createPlayer }) => {
    const near = await createPlayer();
    const far = await createPlayer();
    for (const p of [player, near, far]) await waitForSession(server, p);
    await player.teleport(500.5, GROUND, 500.5);
    await near.teleport(503.5, GROUND, 500.5);
    await far.teleport(520.5, GROUND, 500.5);
    await infect(server, player, 'plague');
    await waitForDiseases(server, near, 'Plague');
    await sleep(2500);
    await waitForDiseases(server, far);
});

test('infection: a contagious disease does not spread in a disabled region', async ({ player, server, createPlayer }) => {
    const near = await createPlayer();
    for (const p of [player, near]) await waitForSession(server, p);
    await player.teleport(245.5, GROUND, 245.5);
    await near.teleport(247.5, GROUND, 245.5);
    await infect(server, player, 'plague');
    await sleep(3500);
    await waitForDiseases(server, near);
});

test('infection: health.bypass makes a player immune', async ({ player, server }) => {
    await waitForSession(server, player);
    await grant(server, player, BYPASS);
    expect(await infect(server, player, 'flu')).toContain('is immune to');
    await waitForDiseases(server, player);
});

test('infection: the same disease is not given twice', async ({ player, server }) => {
    await waitForSession(server, player);
    expect(await infect(server, player, 'flu')).toContain('Gave Flu');
    expect(await infect(server, player, 'flu')).toContain('already has');
    expect(await probe(server, 'effects', player.username)).toContain('slowness');
});
