// Who may run what. Each refusal is checked against the same command allowed.
import { test, expect } from '@plugwright/runner';
import { failOnServerErrors, grant, holds, infect, placeholder, waitForDiseases, waitForSession } from '../support/server.js';
import { ask, messages } from '../support/player.js';
import * as P from '../support/permissions.js';

const REFUSED = /permission|Unknown command|Unknown or incomplete|Incorrect argument|Invalid syntax/i;

failOnServerErrors();

const STAFF_COMMANDS = [P.TREAT, P.TREAT_OTHERS, P.GIVE, P.GIVE_OTHERS, P.SET_BASIN, P.RELOAD, P.BLOOD_TEST,
    ...['symptoms', 'sideeffects', 'temperature', 'vaccines', 'bloodtest'].map(P.viewOthers)];
const BYPASSES = [P.BYPASS, P.BYPASS_REGIONS];

test('permissions: a player starts with the self-service commands only', async ({ player, server }) => {
    await waitForSession(server, player);
    for (const command of ['symptoms', 'sideeffects', 'temperature', 'vaccines', 'list']) {
        expect(`${command}=${await holds(server, player, P.view(command))}`).toBe(`${command}=true`);
    }
    for (const node of [...STAFF_COMMANDS, ...BYPASSES]) {
        expect(`${node}=${await holds(server, player, node)}`).toBe(`${node}=false`);
    }
});

test('permissions: health.admin gives every staff command and no immunity', async ({ player, server }) => {
    await waitForSession(server, player);
    await grant(server, player, P.ADMIN);
    for (const node of STAFF_COMMANDS) {
        expect(`${node}=${await holds(server, player, node)}`).toBe(`${node}=true`);
    }
    for (const node of BYPASSES) {
        expect(`${node}=${await holds(server, player, node)}`).toBe(`${node}=false`);
    }
    await ask(player, '/health help', '/health reload');
});

test('commands: an ordinary player reads their own health', async ({ player, server }) => {
    await waitForSession(server, player);
    await ask(player, '/health symptoms', 'No active symptoms');
    await ask(player, '/health sideeffects', 'No active side effects');
    await ask(player, '/health vaccines', 'No active vaccines');
    await ask(player, '/health temperature', /temperature is -?\d/);
    await ask(player, '/health info disease flu', 'Flu description');
    await ask(player, '/health info vaccine jab', '1 hour');
    await ask(player, '/health info treatment syrup', 'Flu');
    await ask(player, '/health info symptom cough', 'You start coughing.');
    await ask(player, '/health info disease flu --simple', 'Flu');
    expect(messages(player).some(m => m.includes('Flu description'))).toBe(false);
    await ask(player, '/health help', '/health symptoms');
    expect(messages(player).some(m => m.includes('/health reload'))).toBe(false);
});

test('commands: model ids are suggested', async ({ player, server }) => {
    await waitForSession(server, player);
    const matches = await player.bot.tabComplete('/health info disease f') as unknown as { match: string }[];
    expect(matches.map(m => m.match).sort()).toEqual(['flu', 'food-poisoning']);
});

for (const [name, node, command, reply] of [
    ['treat', P.TREAT, (n: string) => `/health treat ${n}`, 'has no matching diseases to cure'],
    ['give disease', P.GIVE, () => '/health give disease shine', 'Gave Shine'],
    ['bloodtest', P.BLOOD_TEST, () => '/health bloodtest', 'Nothing in the bloodstream'],
    ['setbasin', P.SET_BASIN, () => '/health setbasin', /aren’t looking at a block|isn’t a cauldron/],
    ['reload', P.RELOAD, () => '/health reload', 'Reload complete'],
] as [string, string, (n: string) => string, string | RegExp][]) {
    test(`commands: ${name} needs its permission`, async ({ player, server }) => {
        await waitForSession(server, player);
        await ask(player, command(player.username), REFUSED);
        await grant(server, player, node);
        await ask(player, command(player.username), reply);
    });
}

for (const command of ['symptoms', 'sideeffects', 'temperature', 'vaccines', 'bloodtest']) {
    test(`commands: ${command} of another player needs .others`, async ({ player, server, createPlayer }) => {
        const other = await createPlayer();
        await waitForSession(server, player, other);
        await grant(server, player, P.view(command));
        await ask(player, `/health ${command} --player ${other.username}`, REFUSED);
        await grant(server, player, P.viewOthers(command));
        await ask(player, `/health ${command} --player ${other.username}`, `${other.username}’s`);
    });
}

test('commands: give disease to another player needs .others', async ({ player, server, createPlayer }) => {
    const other = await createPlayer();
    await waitForSession(server, player, other);
    await grant(server, player, P.GIVE);
    await ask(player, `/health give disease flu --player ${other.username}`, REFUSED);
    await waitForDiseases(server, other);
    await grant(server, player, P.GIVE_OTHERS);
    await ask(player, `/health give disease flu --player ${other.username}`, `Gave Flu to ${other.username}`);
    await waitForDiseases(server, other, 'Flu');
});

test('commands: treating another player needs .others', async ({ player, server, createPlayer }) => {
    const other = await createPlayer();
    await waitForSession(server, player, other);
    await infect(server, player, 'flu');
    await infect(server, other, 'flu');
    await grant(server, player, P.TREAT);
    await ask(player, `/health treat ${other.username}`, 'You can only treat yourself');
    await waitForDiseases(server, other, 'Flu');
    await ask(player, `/health treat ${player.username} --disease flu`, 'Cured');
    await grant(server, player, P.TREAT_OTHERS);
    await ask(player, `/health treat ${other.username}`, 'Cured');
    await waitForDiseases(server, other);
});

test('commands: treat cures one disease or all of them, and clears side effects', async ({ player, server }) => {
    await waitForSession(server, player);
    await infect(server, player, 'flu');
    await infect(server, player, 'shine');
    expect(await server.execute(`health treat ${player.username} --disease flu`)).toContain('Cured');
    await waitForDiseases(server, player, 'Shine');
    await server.execute(`health treat ${player.username}`);
    await waitForDiseases(server, player);
    expect(await server.execute(`health treat ${player.username} --sideeffects`)).toContain('no side effects');
});

test('commands: the console must name a player', async ({ server }) => {
    expect(await server.execute('health symptoms')).toContain('name a player');
});

test('placeholders: temperature is a number and an unknown one says so', async ({ player, server }) => {
    await waitForSession(server, player);
    expect(await placeholder(server, player, 'temperature')).toMatch(/^-?\d+(\.\d+)?$/);
    expect(await placeholder(server, player, 'nosuch')).toBe('Invalid Placeholder');
});
