// Bot helpers.
import { expect, poll, sleep, type PlayerWrapper } from '@plugwright/runner';
import { probe, waitFor, waitForSession, type Server } from './server.js';

/** Where a player's feet are in the flat test world. */
export const GROUND = -60;

// Vanilla kicks a non-op for spam when a counter that gains 20 per chat line or command and
// loses 20 a second passes 200. Commands are paced to stay well under it.
const spam = new WeakMap<PlayerWrapper, { level: number; at: number }>();

// A command sent the moment a bot spawns can reach the server before the bot's client settings,
// and the server refuses it. A bot's first command is resent until the server stops saying so.
const ready = new WeakSet<object>();
const REFUSED = 'Chat disabled in client options';

/** Clears the player's message buffer, then sends a chat line or command, so a following
 *  `toHaveReceivedMessage` only sees what came after it. */
export async function say(player: PlayerWrapper, line: string): Promise<void> {
    const now = Date.now();
    const entry = spam.get(player) ?? { level: 0, at: now };
    let level = Math.max(0, entry.level - (now - entry.at) / 50);
    if (level + 20 > 140) {
        const wait = (level + 20 - 140) * 50;
        await sleep(wait);
        level = Math.max(0, level - wait / 50);
    }
    spam.set(player, { level: level + 20, at: Date.now() });
    player.clearMessages();
    player.chat(line);
    for (let attempt = 0; !ready.has(player.bot) && attempt < 10; attempt++) {
        await sleep(300);
        if (!messages(player).some(m => m.includes(REFUSED))) {
            ready.add(player.bot);
            return;
        }
        player.clearMessages();
        player.chat(line);
    }
}

/** Everything the player has been sent since the buffer was last cleared. */
export function messages(player: PlayerWrapper): string[] {
    return player.messageBuffer.slice();
}

/** Sends a command and waits for a reply containing `reply`. */
export async function ask(player: PlayerWrapper, command: string, reply: string | RegExp): Promise<void> {
    await say(player, command);
    await expect(player).toHaveReceivedMessage(reply);
}

/** Gives the player a Nexo item and holds it. */
export async function hold(server: Server, player: PlayerWrapper, item: string, amount = 1, material = 'paper'): Promise<void> {
    await player.clearInventory();
    const reply = await server.execute(`nexo give e2e_${item} ${amount} ${player.username}`);
    await waitFor(`${item} for ${player.username}, after ${JSON.stringify(reply)}`, () => count(player, material), n => n === amount);
    await equip(player, material);
}

/** Gives the player a vanilla item and holds it. */
export async function holdVanilla(player: PlayerWrapper, item: string, amount = 1): Promise<void> {
    await player.clearInventory();
    await player.giveItem(item, amount);
    await equip(player, item);
}

async function equip(player: PlayerWrapper, item: string): Promise<void> {
    await player.bot.equip(player.bot.inventory.items().find(i => i.name === item)!, 'hand');
    await sleep(200);
}

export function count(player: PlayerWrapper, item: string): number {
    return player.bot.inventory.items().filter(i => i.name === item).reduce((sum, i) => sum + i.count, 0);
}

/** Left-clicks the air with the held item: uses it on oneself. */
export function useOnSelf(player: PlayerWrapper): void {
    player.clearMessages();
    player.bot.swingArm('right');
}

/** Right-clicks another player with the held item. */
export async function useOn(player: PlayerWrapper, target: PlayerWrapper): Promise<void> {
    const entity = await poll(() => player.bot.players[target.username]?.entity ?? undefined, {
        message: `${player.username} cannot see ${target.username}`,
    });
    await player.bot.lookAt(entity.position.offset(0, 1.2, 0), true);
    player.clearMessages();
    target.clearMessages();
    player.bot.useOn(entity);
}

/** Stands two players face to face, two blocks apart, once Health has loaded both. */
export async function pair(server: Server, first: PlayerWrapper, second: PlayerWrapper, x: number): Promise<void> {
    await waitForSession(server, first, second);
    await first.teleport(x + 0.5, GROUND, x + 0.5);
    await second.teleport(x + 2.5, GROUND, x + 0.5);
}

/** The names of the potion effects the server has on the player. */
export async function effects(server: Server, player: PlayerWrapper): Promise<string[]> {
    // The probe brackets the list, as an empty reply would be lost.
    return (await probe(server, 'effects', player.username)).slice(1, -1).split(',').filter(Boolean);
}

export async function waitForEffect(server: Server, player: PlayerWrapper, effect: string, present = true): Promise<void> {
    await waitFor(`${effect} ${present ? 'on' : 'gone from'} ${player.username}`,
        () => effects(server, player), names => names.includes(effect) === present);
}

export const hits = async (server: Server, player: PlayerWrapper): Promise<number> =>
    Number(await probe(server, 'hits', player.username));

/** Whether a once-a-second damage symptom is hurting the player, who is healed first. */
export async function isBeingHurt(server: Server, player: PlayerWrapper): Promise<boolean> {
    await server.execute(`minecraft:effect give ${player.username} minecraft:instant_health 1 5`);
    await sleep(1200);
    const before = await hits(server, player);
    await sleep(2500);
    return await hits(server, player) > before;
}
