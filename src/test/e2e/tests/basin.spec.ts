import { test, expect, sleep, type PlayerWrapper } from '@plugwright/runner';
import { failOnServerErrors, grant, reload, waitFor, waitForSession } from '../support/server.js';
import { GROUND, messages, say, rejoin } from '../support/player.js';
import { basins } from '../support/database.js';
import { ahead, placeCauldron, registerBasin, waitForCauldron } from '../support/basin.js';
import { SET_BASIN } from '../support/permissions.js';

failOnServerErrors();

async function wash(player: PlayerWrapper): Promise<void> {
    player.clearMessages();
    await player.bot.activateBlock(ahead(player)!);
}

test('basin: registering, washing, surviving a reload, and removal by breaking it', { timeout: 60000 }, async ({ player, server }) => {
    await waitForSession(server, player);
    const position = await placeCauldron(server, player, 600);
    await wash(player);
    await sleep(1000);
    expect(messages(player).some(m => m.includes('washed'))).toBe(false);

    await registerBasin(server, player);
    await waitFor('saved basins', () => basins(server), saved => saved.includes(position));
    await wash(player);
    await expect(player).toHaveReceivedMessage('safe to treat others for 5 seconds');

    await reload(server, player);
    await wash(player);
    await expect(player).toHaveReceivedMessage('Hands washed');

    await player.setGameMode('creative');
    await player.bot.dig(ahead(player)!, true);
    await waitFor('saved basins', () => basins(server), saved => !saved.includes(position));
});

test('basin: only a cauldron can be one', async ({ player, server }) => {
    await waitForSession(server, player);
    await grant(server, player, SET_BASIN);
    await player.teleport(650.5, GROUND, 600.5);
    await player.bot.look(0, -Math.PI / 2, true);
    await sleep(300);
    await say(player, '/health setbasin');
    await expect(player).toHaveReceivedMessage('That block isn’t a cauldron');
});

test('basin: a basin survives a restart', { timeout: 180000, requires: { restart: true } }, async ({ player, server }) => {
    await waitForSession(server, player);
    await placeCauldron(server, player, 630);
    await registerBasin(server, player);
    await server.restart();
    await rejoin(server, player);
    await waitForCauldron(player);
    await wash(player);
    await expect(player).toHaveReceivedMessage('Hands washed');
});
