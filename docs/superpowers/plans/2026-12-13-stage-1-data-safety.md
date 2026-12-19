# Stage 1: Data Safety Implementation Plan

**Goal:** stop Health 4.1.x losing or overwriting stored player data, releasable alone as 4.1.3.
**Spec:** `docs/superpowers/specs/2026-12-13-playbook-alignment-design.md`, "Stage 1: data safety"

Run Gradle on JDK 21 in this stage: `export JAVA_HOME=$(/usr/libexec/java_home -v 21)`. Gradle 8.7
does not start on JDK 25. Baseline: 102 tests, 0 skipped, 0 failed.

MockBukkit stays until stage 2, so tests here may use `TestState`. Paths are under
`src/main/java/com/minecraftcitiesnetwork/health/` (tests: `src/test/java/...`).

Each task: write the tests, run them and see the stated failure, implement, run them again, run
`./gradlew build`, commit.

## Task 1: one database thread that drains (faults 3, 4)

**Files:** modify `utils/ExecutorUtil.java`; test `utils/ExecutorUtilTest.java`
**Interfaces:** `boolean close(@Nonnull Duration timeout)`, true when all queued work finished

- [x] `workRunsInSubmissionOrder`: the first job sleeps 200 ms then records "save"; the second records
      "load". Expect `[save, load]`.
- [x] `closeWaitsForQueuedWork`: queue a slow job and a second job, `close(5s)` returns true and both ran.
- [x] `closeInterruptsWorkThatOutlivesTheTimeout`: a job blocks on a latch; `close(100ms)` returns false
      and the job was interrupted.
- [x] `./gradlew test --tests '*ExecutorUtilTest'`, expect FAIL: order is `[load, save]`, and
      `close(Duration)` does not exist.
- [x] Implement: `newSingleThreadExecutor`; `close` calls `shutdown()`, awaits, and calls
      `shutdownNow()` only on timeout. Delete unused `executeData`.

## Task 2: a save cannot fail for everyone (fault 5)

**Files:** modify `database/PlayerDatabaseAdapter.java`; test `database/PlayerDatabaseAdapterTest.java`
**Interfaces:** `PlayerDatabaseAdapter(Database, Logger)`

- [x] `aRowForARemovedModelDoesNotStopOtherPlayersSaving`: store disease `cold`; batch-save one player
      with `cold` and one with unknown `gone`. Expect the first player's `cold` stored, no exception.
- [x] `aPlayerKeepsKnownRowsWhenOneModelIsUnknown`: one player with `cold` and `gone` keeps `cold`.
- [x] Expect FAIL: foreign key constraint exception.
- [x] Implement: read stored ids once per save, skip rows with unknown ids and log a warning, use one
      transaction per player in the batch, log a failure at SEVERE and continue with the next player.

## Task 3: a broken model file deletes nothing (fault 1)

**Files:** create `disease/GameModelLoader.java`, `disease/LoadedModels.java`; modify
`manager/impl/DiseaseManager.java`, `database/PlayerDatabaseAdapter.java`, `DiseasePlugin.java`;
test `disease/GameModelLoaderTest.java`, `database/PlayerDatabaseAdapterTest.java`
**Interfaces:**
- `LoadedModels(Category<Symptom> symptoms, Category<Disease> diseases, Category<Treatment> treatments, Category<Vaccine> vaccines)` with `boolean complete()`
- `LoadedModels.Category<T>(List<T> models, boolean complete)` with `boolean safeToPrune()`: complete and not empty
- `GameModelLoader(Path dataFolder, Logger logger)` with `LoadedModels load() throws IOException`
- `PlayerDatabaseAdapter.updateDiseases(Category<Disease>)`, and the same for the other three
- `DiseaseManager.apply(LoadedModels)`

- [x] `aFileThatDoesNotParseMarksItsCategoryIncomplete`, `validFilesAreStillLoadedBesideABrokenOne`,
      `anEmptyFolderIsNotSafeToPrune`, `aDuplicateIdMarksItsCategoryIncomplete`.
- [x] `anIncompleteCategoryKeepsStoredRows`: a player has `cold`; sync an incomplete category without
      it; the row survives. `aCompleteCategoryRemovesADeletedModel`: the same with a complete one; it goes.
- [x] Expect FAIL: types missing; then, with the old `syncIds`, the row is deleted.
- [x] Implement. The loader builds models in staged registries and touches no live state.

## Task 4: a failed load never becomes a blank save (fault 2)

**Files:** modify `manager/impl/PlayerManager.java`; test `manager/impl/PlayerManagerTest.java`

- [x] `aFailedLoadCreatesNoSession`: close the database, call `getOrLoadUser`, tick the scheduler.
      Expect the future completed exceptionally and `getOnlinePlayer(player)` null.
- [x] `aSuccessfulLoadCreatesASession`: guards the normal path.
- [x] Expect FAIL: a blank session exists.
- [x] Implement with the failure logged at SEVERE. Delete `getOrCreateOnlinePlayer`: it is unused and
      creates blank data the same way. Log failures of the periodic save and `removePlayer`.

## Task 5: wash basin writes share the database thread (faults 3, 4)

**Files:** modify `basin/WashBasinController.java`, `manager/impl/WashBasinManager.java`,
`DiseasePlugin.java`, `TestState.java`; test `basin/WashBasinControllerTest.java`
**Interfaces:** `WashBasinController(Plugin, ExecutorUtil, BlockDatabaseAdapter)`

- [x] `aPlacedBasinIsStoredBeforeTheExecutorCloses`: add a position, close the executor, expect it stored.
- [x] `aFailedReloadKeepsTheKnownBasins`: add a position, close the database, reload, tick; the basin
      is still known.
- [x] Expect FAIL: constructor missing; then positions cleared.
- [x] Implement. A failed query keeps every known position.

## Task 6: reload is all or nothing (fault 6)

**Files:** create `ReloadPipeline.java`; modify `DiseasePlugin.java`, `PluginState.java`,
`configuration/PluginConfiguration.java`, `manager/impl/ConfigurationManager.java`,
`manager/impl/DiseaseManager.java`, `command/ReloadCommand.java`; test `ReloadPipelineTest.java`
**Interfaces:**
- `ReloadPipeline<S>(Callable<S> loader, Consumer<S> applier, Executor io, Executor main, Logger logger)` with `CompletableFuture<Void> run()`
- `PluginConfiguration.read()` returns a `PluginRootConfig`; `apply(PluginRootConfig)` swaps it

- [x] `aFailedLoadAppliesNothing`, `theFutureCompletesOnlyAfterApplying`, `aFailedApplyFailsTheFuture`,
      `aSecondReloadJoinsTheOneInProgress`, `aReloadCanRunAgainAfterAFailure`.
- [x] Expect FAIL: class missing.
- [x] Implement. Loading fails when any model file is broken, so the old models stay. `ReloadCommand`
      replies `reload.complete` or `reload.failed` from the future's outcome, on the main thread.

## Task 7: lifecycle (faults 3, 7)

**Files:** modify `DiseasePlugin.java`, `manager/impl/PlayerManager.java`

JUnit cannot reach this: the plugin class needs a server. Implement directly, verify by hand.

- [x] Move messages, migration and database setup into `onEnable`. On failure log at SEVERE with the
      exception, disable the plugin and return.
- [x] `onDisable`: `close(30s)` the executor, unload each manager with its failure logged so one cannot
      stop the rest, then close the database. The final player save runs after the queue drains, so an
      older queued save cannot overwrite it.
- [x] On Paper 26.3 build 277 with Nexo 1.31-dev, WorldEdit 7.4.6 and WorldGuard 7.0.21: clean start;
      a broken disease and vaccine file at startup and on reload, which kept the stored rows (4.1.2
      deleted them in the same test); reload after repair; a junk `database.db`, which gave one error
      and a disabled plugin.
- [ ] Still to do by hand, with a real client: stop the server with an infected player online, and quit
      and rejoin quickly; their data must survive both.

## Task 8: version

- [x] Set `version = "4.1.3"` in `build.gradle.kts`. Run `./gradlew clean build`. Commit.
