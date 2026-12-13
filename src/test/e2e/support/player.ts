// Bot helpers.
import { expect, sleep, waitUntil, type PlayerWrapper } from '@plugwright/runner';
import { probe, type Server } from './server.js';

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
export async function hold(server: Server, player: PlayerWrapper, item: string, amount = 1): Promise<void> {
    await server.execute(`minecraft:clear ${player.username}`);
    const reply = await server.execute(`nexo give e2e_${item} ${amount} ${player.username}`);
    await holdSlot(player, 'paper', amount, reply);
}

/** Gives the player a vanilla item and holds it. */
export async function holdVanilla(server: Server, player: PlayerWrapper, item: string, amount = 1): Promise<void> {
    await server.execute(`minecraft:clear ${player.username}`);
    const reply = await server.execute(`minecraft:give ${player.username} ${item} ${amount}`);
    await holdSlot(player, item, amount, reply);
}

async function holdSlot(player: PlayerWrapper, item: string, amount: number, reply: string): Promise<void> {
    await waitUntil(() => count(player, item) === amount, {
        message: `${player.username} never got ${item}; the server said ${JSON.stringify(reply)}`,
    });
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
    const seen = () => player.bot.players[target.username]?.entity;
    await waitUntil(() => seen() !== undefined && seen() !== null, {
        message: `${player.username} cannot see ${target.username}`,
    });
    await player.bot.lookAt(seen()!.position.offset(0, 1.2, 0), true);
    player.clearMessages();
    target.clearMessages();
    player.bot.useOn(seen()!);
}

/** The names of the potion effects the server has on the player. */
export async function effects(server: Server, player: PlayerWrapper): Promise<string[]> {
    return (await probe(server, 'effects', player.username)).replace(/[[\]]/g, '').split(',').filter(Boolean);
}

export async function waitForEffect(server: Server, player: PlayerWrapper, effect: string, present = true, timeout = 8000): Promise<void> {
    await waitUntil(async () => (await effects(server, player)).includes(effect) === present, {
        timeout, message: `${player.username} ${present ? 'never got' : 'kept'} ${effect}`,
    });
}
