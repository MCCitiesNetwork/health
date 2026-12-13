import { test, expect, sleep, waitUntil, type PlayerWrapper } from '@plugwright/runner';
import { changeWorld, failOnServerErrors, grant, reload, waitFor, waitForSession, type Server } from '../support/server.js';
import { GROUND, messages, say } from '../support/player.js';
import { basins } from '../support/database.js';
import { SET_BASIN } from '../support/permissions.js';

failOnServerErrors();

/** The block two in front of a player, where `cauldron` puts one. */
const ahead = (player: PlayerWrapper) => player.bot.blockAt(player.bot.entity.position.offset(2, 0, 0));

/** Puts a cauldron two blocks in front of the player and looks at it. Returns its position. */
async function cauldron(server: Server, player: PlayerWrapper, x: number): Promise<string> {
    await player.teleport(x + 0.5, GROUND, 600.5);
    const position = `${x + 2} ${GROUND} 600`;
    await changeWorld(server, `minecraft:setblock ${position} minecraft:cauldron`, 'Changed the block');
    await waitForCauldron(player);
    await player.bot.lookAt(ahead(player)!.position.offset(0.5, 0.5, 0.5), true);
    await sleep(300);
    return position;
}

const waitForCauldron = (player: PlayerWrapper) =>
    waitUntil(() => ahead(player)?.name === 'cauldron', { message: 'the bot never saw the cauldron' });

async function wash(player: PlayerWrapper): Promise<void> {
    player.clearMessages();
    await player.bot.activateBlock(ahead(player)!);
}

test('basin: registering, washing, surviving a reload, and removal by breaking it', { timeout: 60000 }, async ({ player, server }) => {
    await waitForSession(server, player);
    await grant(server, player, SET_BASIN);
    const position = await cauldron(server, player, 600);
    await wash(player);
    await sleep(1000);
    expect(messages(player).some(m => m.includes('washed'))).toBe(false);

    await say(player, '/health setbasin');
    await expect(player).toHaveReceivedMessage('Wash basin registered');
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
    await grant(server, player, SET_BASIN);
    await cauldron(server, player, 630);
    await say(player, '/health setbasin');
    await expect(player).toHaveReceivedMessage('Wash basin registered');
    await server.restart();
    await player.rejoin();
    await waitForSession(server, player);
    await waitForCauldron(player);
    await wash(player);
    await expect(player).toHaveReceivedMessage('Hands washed');
});
