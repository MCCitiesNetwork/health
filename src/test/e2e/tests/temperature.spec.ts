// Everything that moves a player's temperature away from the 17 degrees the fixtures start at.
import { sleep, test, type PlayerWrapper } from '@plugwright/runner';
import { changeWorld, editHealthFile, failOnServerErrors, infect, placeholder, reload, waitFor, waitForDiseases, waitForSession, type Server } from '../support/server.js';
import { ask, GROUND, holdVanilla } from '../support/player.js';

failOnServerErrors();

async function waitForTemperature(server: Server, player: PlayerWrapper, expected: number, timeout = 8000): Promise<void> {
    await waitFor(`temperature of ${player.username}, expected ${expected}`,
        async () => Number(await placeholder(server, player, 'temperature')),
        value => Math.abs(value - expected) < 0.05, timeout);
}

/** Puts the player alone in the open by day, in fair weather. */
async function outdoors(server: Server, player: PlayerWrapper, x: number): Promise<void> {
    await waitForSession(server, player);
    await server.execute('minecraft:time set day');
    await server.execute('minecraft:weather clear');
    await player.teleport(x + 0.5, GROUND, 700.5);
    await waitForTemperature(server, player, 17);
}

test('temperature: each worn piece of armour warms', async ({ player, server }) => {
    await outdoors(server, player, 700);
    await server.execute(`minecraft:item replace entity ${player.username} armor.chest with minecraft:leather_chestplate`);
    await waitForTemperature(server, player, 18.3);
    await server.execute(`minecraft:item replace entity ${player.username} armor.legs with minecraft:leather_leggings`);
    await waitForTemperature(server, player, 20.4);
    await player.clearInventory();
    await waitForTemperature(server, player, 17);
});

test('temperature: night and rain cool those without a roof', { timeout: 60000 }, async ({ player, server, cleanup }) => {
    await outdoors(server, player, 720);
    cleanup(async () => {
        await server.execute('minecraft:time set day');
        await server.execute('minecraft:weather clear');
    });
    await server.execute('minecraft:time set midnight');
    await waitForTemperature(server, player, 15.7);
    await server.execute('minecraft:weather rain');
    await waitForTemperature(server, player, 13.6);
    await changeWorld(server, `minecraft:setblock 720 ${GROUND + 4} 700 minecraft:stone`, 'Changed the block');
    await waitForTemperature(server, player, 17);
});

test('temperature: a campfire warms only while it is lit', { timeout: 60000 }, async ({ player, server }) => {
    await outdoors(server, player, 740);
    const campfire = (lit: boolean) =>
        changeWorld(server, `minecraft:setblock 743 ${GROUND} 700 minecraft:campfire[lit=${lit}]`, 'Changed the block');
    await campfire(true);
    await waitForTemperature(server, player, 19.3);
    await campfire(false);
    await waitForTemperature(server, player, 17);
});

test('temperature: lava nearby warms', async ({ player, server }) => {
    await outdoors(server, player, 760);
    await changeWorld(server, `minecraft:setblock 763 ${GROUND} 700 minecraft:lava_cauldron`, 'Changed the block');
    await waitFor('temperature beside lava', async () => Number(await placeholder(server, player, 'temperature')), t => t > 17);
});

test('temperature: a biome has an offset, and staying in one adds more', { timeout: 60000 }, async ({ player, server }) => {
    await outdoors(server, player, 780);
    const become = (biome: string) =>
        changeWorld(server, `minecraft:fillbiome 772 -64 692 788 -52 708 minecraft:${biome}`, 'biome entry/entries set');
    await become('river');
    await waitForTemperature(server, player, 15.8);
    await become('desert');
    await waitForTemperature(server, player, 18);
    await waitForTemperature(server, player, 18.6, 15000);
});

test('temperature: the Nether is hot, and a disabled world stops a disease spreading', { timeout: 60000 }, async ({ player, server, createPlayer, cleanup }) => {
    const near = await createPlayer();
    await waitForSession(server, player, near);
    await server.execute('minecraft:execute in minecraft:the_nether run forceload add 0 0');
    cleanup(async () => { await server.execute('minecraft:execute in minecraft:the_nether run forceload remove all'); });
    await changeWorld(server, 'minecraft:execute in minecraft:the_nether run fill 0 200 0 8 200 8 minecraft:glass', 'Successfully filled');
    for (const [bot, x] of [[player, 2], [near, 5]] as [PlayerWrapper, number][]) {
        await server.execute(`minecraft:execute in minecraft:the_nether run minecraft:tp ${bot.username} ${x}.5 201 2.5`);
    }
    await waitForTemperature(server, player, 21.7);
    await waitForTemperature(server, near, 21.7);
    await infect(server, player, 'plague');
    await sleep(3500);
    await waitForDiseases(server, near);
});

test('temperature: the command names the band, and a reload applies new settings', { timeout: 60000 }, async context => {
    const { player, server } = context;
    await outdoors(server, player, 800);
    await ask(player, '/health temperature', /Your temperature is 17(\.0+)?°C · normal/);
    await holdVanilla(player, 'lava_bucket');
    await waitForTemperature(server, player, 77);
    await ask(player, '/health temperature', /· hot/);
    await player.clearInventory();
    editHealthFile(context, 'configuration.yml', text => text.replace('default: 17.0', 'default: 5.0'));
    await reload(server, player);
    await waitForTemperature(server, player, 5);
    await ask(player, '/health temperature', /· cold/);
});
