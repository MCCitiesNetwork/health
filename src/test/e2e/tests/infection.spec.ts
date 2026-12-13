// Every way to catch a disease, and what stops it.
import { test, expect, sleep, waitUntil, type PlayerWrapper, type TestContext } from '@plugwright/runner';
import { changeWorld, failOnServerErrors, grant, infect, waitForDiseases, waitForSession, type Server } from '../support/server.js';
import { GROUND, hold, holdVanilla, messages, pair, waitForEffect } from '../support/player.js';
import { BYPASS } from '../support/permissions.js';

failOnServerErrors();

/** Repeats an event until it infects: Health looks at what happened once a second. */
async function until(server: Server, player: PlayerWrapper, disease: string, event: () => Promise<unknown>): Promise<void> {
    for (let attempt = 0; attempt < 8; attempt++) {
        await event();
        const caught = await waitUntil(() => messages(player).some(m => m.includes(`You caught ${disease}.`)), { timeout: 1500 })
            .then(() => true, () => false);
        if (caught) {
            await waitForDiseases(server, player, disease);
            return;
        }
        await server.execute(`minecraft:effect give ${player.username} minecraft:instant_health 1 5`);
    }
    throw new Error(`${player.username} never caught ${disease}`);
}

async function eat(server: Server, player: PlayerWrapper): Promise<void> {
    await server.execute(`minecraft:effect give ${player.username} minecraft:hunger 2 255 true`);
    await waitUntil(() => player.bot.food < 20, { timeout: 8000, message: 'the bot never got hungry' });
    await player.bot.consume();
}

test('infection: eating a listed food', { timeout: 60000 }, async ({ player, server }) => {
    await waitForSession(server, player);
    await holdVanilla(player, 'rotten_flesh', 16);
    await until(server, player, 'Food Poisoning', () => eat(server, player));
});

test('infection: eating a listed Nexo item, but not the plain item it looks like', { timeout: 60000 }, async ({ player, server }) => {
    await waitForSession(server, player);
    await holdVanilla(player, 'apple', 2);
    await eat(server, player);
    await sleep(2500);
    await waitForDiseases(server, player);
    await hold(server, player, 'pancake', 8, 'apple');
    await until(server, player, 'Food Poisoning', () => eat(server, player));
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

/** Summons a mob that cannot move beside the player, until the test ends. */
async function summon({ player, server, cleanup }: TestContext, mob: string, distance: number): Promise<void> {
    cleanup(async () => { await server.execute('minecraft:kill @e[tag=e2e]'); });
    await server.execute(`minecraft:execute at ${player.username} run summon minecraft:${mob} ~${distance} ~ ~ {NoAI:1b,Tags:["e2e"]}`);
}

test('infection: being hurt enough by a listed mob', { timeout: 60000 }, async context => {
    const { player, server } = context;
    await waitForSession(server, player);
    await player.teleport(430.5, GROUND, 430.5);
    await summon(context, 'wolf', 3);
    const bite = (damage: number) =>
        server.execute(`minecraft:damage ${player.username} ${damage} minecraft:mob_attack by @e[tag=e2e,limit=1]`);
    await bite(1);
    await sleep(2500);
    await waitForDiseases(server, player);
    await until(server, player, 'Rabies', () => bite(3));
});

test('infection: being near a listed mob, not one further off', async context => {
    const { player, server } = context;
    await waitForSession(server, player);
    await player.teleport(460.5, GROUND, 460.5);
    await summon(context, 'silverfish', 9);
    await sleep(2500);
    await waitForDiseases(server, player);
    await summon(context, 'silverfish', 3);
    await waitForDiseases(server, player, 'Rat Fever');
});

test('infection: body temperature', async ({ player, server }) => {
    await waitForSession(server, player);
    await holdVanilla(player, 'lava_bucket');
    await waitForDiseases(server, player, 'Heatstroke');
});

test('infection: a contagious disease reaches the player beside the sick one, not one further off', async ({ player, server, createPlayer }) => {
    const near = await createPlayer();
    const far = await createPlayer();
    await waitForSession(server, far);
    await pair(server, player, near, 500);
    await far.teleport(520.5, GROUND, 500.5);
    await infect(server, player, 'plague');
    await waitForDiseases(server, near, 'Plague');
    await sleep(2500);
    await waitForDiseases(server, far);
});

test('infection: a contagious disease does not spread in a disabled region', async ({ player, server, createPlayer }) => {
    const near = await createPlayer();
    await pair(server, player, near, 245);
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
    await waitForEffect(server, player, 'slowness');
});
