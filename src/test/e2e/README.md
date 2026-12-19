# End-to-end tests

Bots join a real Paper server running Health with Nexo, WorldEdit, WorldGuard, LuckPerms,
PlaceholderAPI and EssentialsX, and use it as players do. They run on the MCCitiesNetwork forks of
plugwright and mineflayer, which support Minecraft 26.3.

```
./gradlew plugwrightTest -PacceptMinecraftEula=true -PnexoJar=/path/to/nexo.jar
./gradlew plugwrightTest ... -PtestFiles=treatment          # one spec file
./gradlew plugwrightTest ... -PtestNames="vaccine: protects" # one test
```

- Needs Node.js, and ports 25565 and 25575 free.
- `-PacceptMinecraftEula=true` is your agreement to the [Minecraft EULA](https://aka.ms/MinecraftEULA).
  Nothing sets it for you.
- Nexo is a paid plugin. Its jar is copied from where you say and never committed.
- Not part of `build`, `check` or `test`. `build` only compiles the probe plugin.

## Layout

- `tests/` holds the specs, one file per area.
- `support/` holds the bot and console helpers. Every permission name is in its `permissions.ts`, and all
  SQL in its `database.ts`.
- `fixtures/server/` is copied into the server before each run: a flat world, short intervals, and one
  disease, symptom, treatment or vaccine per behaviour. Nothing is left to chance: every chance is
  0% or 100%.
- `src/e2eProbe` is a test-only plugin. `/probe` on the console reports what no command shows.

A failing test's server log is in `generated/local/run/logs/latest.log`.
