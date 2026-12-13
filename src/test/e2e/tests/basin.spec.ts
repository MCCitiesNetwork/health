import { test, expect, sleep, waitUntil, type PlayerWrapper } from '@plugwright/runner';
import { changeWorld, grant, reload, waitForSession, type Server } from '../support/server.js';
import { messages, say } from '../support/player.js';
import { basins } from '../support/database.js';
import { SET_BASIN } from '../support/permissions.js';

const GROUND = -60;

/** Puts a cauldron two blocks in front of the player and looks at it. */
async function cauldron(server: Server, player: PlayerWrapper, x: number): Promise<string> {
    await player.teleport(x + 0.5, GROUND, 600.5);
    await changeWorld(server, `minecraft:setblock ${x + 2} ${GROUND} 600 minecraft:cauldron`, 'Changed the block');
    const at = () => player.bot.blockAt(player.bot.entity.position.offset(2, 0, 0));
    await waitUntil(() => at()?.name === 'cauldron', { message: 'the bot never saw the cauldron' });
    await player.bot.lookAt(at()!.position.offset(0.5, 0.5, 0.5), true);
    await sleep(300);
    return `${x + 2} ${GROUND} 600`;
}

async function wash(player: PlayerWrapper): Promise<void> {
    player.clearMessages();
    await player.bot.activateBlock(player.bot.blockAt(player.bot.entity.position.offset(2, 0, 0))!);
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
    await waitUntil(() => basins(server).includes(position), { message: 'the basin was not saved' });
    await wash(player);
    await expect(player).toHaveReceivedMessage('safe to treat others for 5 seconds');

    await reload(server, player);
    await wash(player);
    await expect(player).toHaveReceivedMessage('Hands washed');

    await player.setGameMode('creative');
    await player.bot.dig(player.bot.blockAt(player.bot.entity.position.offset(2, 0, 0))!, true);
    await waitUntil(() => !basins(server).includes(position), { message: 'the broken basin is still saved' });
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
    await waitUntil(() => player.bot.blockAt(player.bot.entity.position.offset(2, 0, 0))?.name === 'cauldron', { message: 'no cauldron' });
    await wash(player);
    await expect(player).toHaveReceivedMessage('Hands washed');
});
