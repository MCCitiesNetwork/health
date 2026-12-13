// Cauldrons and wash basins.
import { expect, sleep, waitUntil, type PlayerWrapper } from '@plugwright/runner';
import { SET_BASIN } from './permissions.js';
import { GROUND, say } from './player.js';
import { changeWorld, grant, type Server } from './server.js';

/** The block two in front of a player, where `placeCauldron` puts one. */
export const ahead = (player: PlayerWrapper) => player.bot.blockAt(player.bot.entity.position.offset(2, 0, 0));

/** Puts a cauldron two blocks in front of the player, who looks at it. Returns its position. */
export async function placeCauldron(server: Server, player: PlayerWrapper, x: number): Promise<string> {
    await player.teleport(x + 0.5, GROUND, 600.5);
    const position = `${x + 2} ${GROUND} 600`;
    await changeWorld(server, `minecraft:setblock ${position} minecraft:cauldron`, 'Changed the block');
    await waitForCauldron(player);
    await player.bot.lookAt(ahead(player)!.position.offset(0.5, 0.5, 0.5), true);
    await sleep(300);
    return position;
}

export const waitForCauldron = (player: PlayerWrapper) =>
    waitUntil(() => ahead(player)?.name === 'cauldron', { message: 'the bot never saw the cauldron' });

/** Makes the cauldron the player looks at a wash basin. */
export async function registerBasin(server: Server, player: PlayerWrapper): Promise<void> {
    await grant(server, player, SET_BASIN);
    await say(player, '/health setbasin');
    await expect(player).toHaveReceivedMessage('Wash basin registered');
}
