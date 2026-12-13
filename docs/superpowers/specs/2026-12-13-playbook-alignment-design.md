# Health 5.0: playbook alignment

Date: 2026-12-13. Status: approved 2026-12-13.

## Goal

Stop Health losing player data, move it to Paper 26.3, and bring its build, names and code into line
with the Paper plugin playbook, without losing any data already stored on the live server.

## Context

- The live server runs Paper 26.3. Health 4.1.2 is built against Paper 1.21.4 and Java 21.
- Baseline: `./gradlew build` on JDK 21 passes with 102 tests, 0 skipped. Gradle 8.7 does not start
  on JDK 25.
- A trial build of the current sources compiled without changes against Paper
  `26.3.build.277-stable`, Java 25, Gradle 9.9.4, Shadow 9.6.1, WorldEdit 7.4.6, WorldGuard 7.0.21,
  Nexo 1.31.0, PlaceholderAPI 2.12.3 and Configurate 4.2.0. That proves compilation, not runtime
  behaviour.

## Delivery

| Stage | Content | Version |
| --- | --- | --- |
| 1 | Data safety | 4.1.3, releasable alone on the current platform |
| 2 | Platform, build and CI | 5.0.0 |
| 3 | Schema and permission renames | 5.0.0 |
| 4 | Code conventions | 5.0.0 |

Stage 1 comes first so the fixes can reach the server without waiting for the operator-facing
changes. Stages 2 to 4 ship together so that operators face one upgrade. It is a major version
because renamed permissions need operator action.

## Stage 1: data safety

"Read" means the fault was found by reading the code. Each gets a failing test first, which is also
what confirms it.

| # | Fault | Evidence | Fix |
| --- | --- | --- | --- |
| 1 | A model file that fails to parse is skipped, so `PlayerDatabaseAdapter.syncIds` deletes its id and `ON DELETE CASCADE` deletes every player's rows for it | Read | Loading reports whether each category loaded completely. Ids are deleted only for a complete, non-empty category. Inserts always run |
| 2 | After a failed load, `PlayerManager.getOrLoadUser` creates blank data, which a later save writes over the real rows | Read | A failed load creates no session, logs at SEVERE, and completes the future exceptionally. Nothing is saved for that player |
| 3 | `ExecutorUtil.close()` is never called and its `awaitTermination` check is inverted, so the database can close with saves queued | Read | `onDisable` stops the tasks, drains the executor for up to 30 seconds, saves online players, then closes the database |
| 4 | Two database threads allow a join's load to overtake the previous quit's save | Read | One database thread, so work runs in submission order. Wash basin writes use it too, in place of the Bukkit async scheduler |
| 5 | Removing a model while an online player still has it makes the insert break a foreign key, which rolls back the whole periodic save without a log line | Read | One transaction per player. Rows whose model id is no longer stored are skipped with a warning. Every save failure is logged |
| 6 | A bad `configuration.yml` leaves a reload half applied but reported complete. A bad `messages.yml` gives the sender no reply | Read | Parse every file off the main thread, then apply on it. Any failure keeps all old state and sends `reload.failed`. The returned future completes after the apply step |
| 7 | If `onLoad` fails, disabling the plugin there probably does not prevent `onEnable`, which then runs with no database | Read | Migration and database setup move to `onEnable`, which logs, disables and returns on failure |

The executor drains with `shutdown()` rather than the playbook's `shutdownNow()`, because the
queued work is player saves.

## Stage 2: platform, build and CI

- Java 25, Paper 26.3, Gradle 9.9.4, and the dependency versions from the trial build.
- VaultAPI and commons-lang3 are removed. Nothing in the source uses them.
- Versions move to `gradle/libs.versions.toml`, the project version to `gradle.properties`, and
  shared build logic to a `health-conventions` plugin in `buildSrc`.
- Checkstyle and `.editorconfig` come from the playbook. `CLAUDE.md` records the commands and layout.
- The existing check that fails the build on skipped tests stays.
- MockBukkit stays, moving to its 26.3 artifact. This design first removed it on the belief that no
  version supported 26.3; one does. Rewriting its tests would risk coverage for no gain. New tests
  still prefer fakes and plain values.
- `build.yml` runs `./gradlew build` on JDK 25. It currently runs `shadowJar`, so no tests run in CI.
- `deploy.yml` fails when the release tag differs from the version, and runs the full build first.
  The existing secret names and repository URL stay.

### `paper-plugin.yml`

It replaces `plugin.yml`.

| Plugin | Required | Load | Join classpath |
| --- | --- | --- | --- |
| WorldEdit, WorldGuard, Nexo | yes | BEFORE | yes |
| PlaceholderAPI, Essentials | no | BEFORE | yes |

Paper plugins have no `libraries:` block. A `HealthPluginLoader` resolves MyBatis and sqlite-jdbc
through Paper's default Maven Central mirror, and reads their versions from a resource generated
from the catalog. They are not shaded, because sqlite-jdbc's native code is bound to its Java
package names and relocating it risks breaking that.

Cloud stays, because `treat` and `give disease` use flags.

## Stage 3: renames

### Schema

Migration `V3__pascal_case_tables.sql`, registered in the migrator's step list. V1 and V2 are not
edited.

| Today | After |
| --- | --- |
| `DISEASE`, `SYMPTOM`, `TREATMENT`, `VACCINE` | `Disease`, `Symptom`, `Treatment`, `Vaccine` |
| `VACCINATION_RECORD` | `VaccinationRecord` |
| `PLAYER_DISEASE_LOOKUP` | `PlayerDisease` |
| `PLAYER_TREATMENT_LOOKUP` | `PlayerTreatment` |
| `PLAYER_BLOODSTREAM` | `PlayerBloodstream` |
| `BLOCK_POSITION` | `BlockPosition` |
| `schema_version` | `health_schema_version` |

Columns become camelCase in the same migration (`player_uuid` to `playerUuid`), as the playbook
pairs the two and every affected query changes anyway.

- SQLite compares table names without case, so `DISEASE` to `Disease` is rejected. Those four tables
  are renamed through a temporary name.
- A trial on SQLite 3.49.1 confirmed that these renames keep rows, rewrite foreign keys and leave
  cascades working.
- The version table cannot be renamed by V3, because the migrator reads it before choosing steps. The
  migrator renames it first, in a transaction, only when the old table exists and the new one does not.
- Before migrating an existing database below V3, the migrator writes a copy to
  `database-pre-v3.db` with `VACUUM INTO`, which is safe with WAL. If the copy fails, the migration
  does not start and the plugin disables. An existing copy is never overwritten: the new one is numbered,
  because an old copy may predate later play.

### Permissions

| Today | After |
| --- | --- |
| `health.admin.treat`, `.others` | `health.command.treat`, `.others` |
| `health.admin.givedisease`, `.others` | `health.command.give.disease`, `.others` |
| `health.admin.setbasin` | `health.command.setbasin` |
| `health.admin.reload` | `health.command.reload` |
| `health.user.<x>`, `.others`, for symptoms, sideeffects, temperature, bloodtest, vaccines | `health.command.<x>`, `.others` |
| `health.user.list`, `.diseases`, `.symptoms`, `.treatments`, `.vaccines` | `health.command.list`, and the same suffixes |

`health.bypass` and `health.bypass.treatment-regions` keep their names: they are not command
permissions. `health.user` and `health.admin` stay as bundles, so groups granted a bundle need no edit.

Two behaviour changes come with the rename:

1. **Ordinary players lose access they were never meant to have.** `health.user` defaults to everyone
   and grants all its children, including those marked `default: op`. A probe against the real
   `plugin.yml` confirmed that non-op players hold `bloodtest`, `bloodtest.others` and
   `vaccines.others`; the registered children show the same for `symptoms.others`,
   `sideeffects.others` and `temperature.others`. In 5.0 `health.user` holds only the self-service
   nodes, and `bloodtest` and every `.others` node move to `health.admin`. Medic groups that rely on
   the old behaviour need explicit grants.
2. **Treating someone else needs `.others`.** Today `health.command.treat`'s predecessor is enough to
   cure anyone, because `.others` only guards the `--disease` flag. In 5.0 the target decides: another
   player needs `.others`, yourself does not. `--disease` no longer needs it.

Old nodes are not honoured as aliases, since that would keep both names alive indefinitely. On the start
that migrates the database the plugin logs one notice pointing to the upgrade guide, `docs/upgrading-to-5.0.md`, which holds this
table and the LuckPerms commands to apply it.

## Stage 4: code conventions

- All 15 `printStackTrace` calls become `logger.log(Level, message, exception)`.
- `javax.annotation` nullability becomes JetBrains annotations throughout.
- Executors are passed as `Executor` parameters. `DatabaseExecutor`, one thread,
  replaces `ExecutorUtil` and its static scheduler call.
- A missing configuration key logs one warning per file. A reference copy of each bundled file is
  written to `defaults/`.
- Permission strings live in `Permissions` as constants.
- The dummy data written and re-read on every start (`DummyData`, `DevDummyDataYaml`) is replaced by a
  hand-written `examples.yml`, copied to `defaults/` and loaded by a test.
- A test checks that `paper-plugin.yml` declares every permission the code uses, and that no `op`
  node sits under `health.user`.

### Playbook rules set aside

| Rule | Why |
| --- | --- |
| No MockBukkit | See stage 2 |
| The shaded jar takes the plain name | The published Maven artifact is the thin jar, and renaming it would break whoever compiles against it |
| Durations as whole seconds | `"30s"` is tested, easier to read, and in operators' files |
| plugin-infrastructure's `MessageContainer` and `SchemaMigrator` | Health's own message container also handles pre-4.1 files; the migrator needs the version-table rename and backup |
| A `MessageKeys` class | `BundledMessagesTest` already checks every key the source uses |
| Accessors without `get` | Large diff, no change in behaviour. New code follows the rule |
| Packages by feature | Same reason, and it would move `TreatmentCuredEvent`'s neighbours for no gain |

`TreatmentCuredEvent` keeps its package and signature.

## Error handling

Startup failures log at SEVERE with the exception and disable the plugin. Background failures are
always logged with their cause. Players never see exception text. Reload is all or nothing.

## Testing

- Every stage 1 fault has a test that fails before its fix.
- The V3 test builds a V2 database from the shipped scripts, fills every table, migrates, and checks
  row contents, foreign keys, cascades, the version table and the backup. A second run changes nothing.
- Manual, on a 26.3 server with the real plugins: clean start, each hook (WorldGuard regions, Nexo
  items, PlaceholderAPI, Essentials AFK), every command as op and non-op, a failed and a good reload,
  quit and rejoin, and a stop with players online. Automated tests cannot cover these.
- Before release, run 5.0 against a copy of the live `database.db`.

## Known limitations

- **No downgrade.** Going back to 4.x means restoring `database-pre-v3.db` and losing later changes.
- A player whose data fails to load has no Health session until they rejoin. That is deliberate: no
  session is better than overwriting their data.
- Deleting a model file on purpose still deletes players' rows for it, as today.
- Deleting every file in a category leaves its old ids stored, because that cannot be told apart from
  a missing folder.
- Folia is not supported.
