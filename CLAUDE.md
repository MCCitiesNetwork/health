# Health

Paper plugin: diseases, symptoms, treatments and vaccines. Java 25, Paper 26.3, SQLite through MyBatis.

## Commands

```
./gradlew build        # tests, Checkstyle and the shaded jar
./gradlew test
./gradlew runServer -PnexoJar=/path/to/nexo.jar
./gradlew plugwrightTest -PacceptMinecraftEula=true -PnexoJar=/path/to/nexo.jar   # bots on a real server
```

The server runs the `-all` jar from `build/libs`. The thin jar is the published Maven artifact.
Nexo is a paid plugin and Health does not enable without it. Never commit its jar.

## Layout

- `DiseasePlugin` wires everything by hand. `HealthPluginLoader` downloads the JDBC driver and MyBatis.
- `DiseasePlugin.loadState` reads every file, at startup and on reload. `manager/impl` holds what uses the result;
  an `IManager` also has tasks to start, stop and reload.
- `database` holds MyBatis mappers: a neutral interface plus a `Sqlite` one carrying the SQL.
- `disease/GameModelLoader` reads the operator's model files into `LoadedModels`.
- `src/test/e2e` holds the end-to-end specs and `src/e2eProbe` their helper plugin; see the README there.
  The EULA flag is the user's to give. These tasks are never wired into `build`.
- Versions are in `gradle/libs.versions.toml`, the project version in `gradle.properties`, shared build
  logic in `buildSrc`.

## Rules that protect player data

- Deleting a model id cascades to every player's rows for it. Only delete ids when
  `LoadedModels.Category.safeToPrune()` allows it.
- All database work runs on `DatabaseExecutor`'s single thread, so a load cannot overtake a save.
- A failed player load creates no session. Never substitute empty `PlayerData`: it would be saved.
- `onDisable` drains that thread before the final save and before closing the database.
- Reload reads everything first and applies it only if every file loaded.
- Whether a vaccine dose took is worked out from the player's UUID, the vaccine id and the expiry to the second
  (`Vaccine.doseTook`), not stored. Changing that, or any of them, decides every live dose again.

## Conventions

- A new migration needs the `V<n>__*.sql` file and an entry in `SqliteSchemaMigrator`. Never edit a
  shipped one.
- Permission names are constants in `Permissions`. Declare every one in `paper-plugin.yml`. A bundle grants its children whatever their default,
  so no `default: op` node may sit under `health.user`.
- `BundledFiles` copies a file to the data folder only when the operator has none, and refreshes the
  shipped copy in `defaults/`. Never write to the operator's own file.
- `examples.yml` shows operators each model format; `ExamplesTest` loads it. Update it with the format.
- Player-facing text belongs in `messages.yml`; `BundledMessagesTest` checks the keys.
- Design documents and plans are in `docs/superpowers`.
