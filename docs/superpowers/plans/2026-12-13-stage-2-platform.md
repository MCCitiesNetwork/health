# Stage 2: Platform, Build and CI Implementation Plan

**Goal:** build Health for Paper 26.3 and Java 25 as a Paper plugin, with CI that runs the tests.
**Spec:** `docs/superpowers/specs/2026-12-13-playbook-alignment-design.md`, "Stage 2"

## Task 1: build

**Files:** `gradle/libs.versions.toml`, `gradle.properties`, `buildSrc/`, `build.gradle.kts`,
`config/checkstyle/checkstyle.xml`, `.editorconfig`, the Gradle wrapper

- [ ] Gradle 9.9.4; every version in the catalog; project version `5.0.0-SNAPSHOT` in `gradle.properties`.
- [ ] `health-conventions`: Java 25, UTF-8, JUnit, Checkstyle, and the check that fails on skipped tests.
- [ ] Paper 26.3 and current dependencies. MockBukkit moves to `mockbukkit-v26.3`. VaultAPI and
      commons-lang3 go.
- [ ] Run `./gradlew build`, expect Checkstyle to FAIL on the two `printStackTrace` calls in
      `DevDummyDataYaml`. Log them instead. Expect PASS with no fewer than 127 tests.

## Task 2: `paper-plugin.yml`

**Files:** create `paper-plugin.yml`, `paper-libraries.txt`, `HealthPluginLoader.java`; delete
`plugin.yml`; test `PluginDescriptorTest.java`, `PluginPermissionsTest.java`

- [ ] `theDescriptorNamesRealClassesAndHasItsVersionExpanded`, `everyLibraryLineIsACompleteCoordinate`.
- [ ] Expect FAIL: the descriptor is missing.
- [ ] Implement. Permissions are declared flat, with bundles naming their children, because Paper's
      descriptor is not guaranteed to register nested ones.

## Task 3: CI

**Files:** `.github/workflows/build.yml`, `.github/workflows/deploy.yml`

- [ ] JDK 25; `./gradlew build`; deploy fails on a tag that differs from the version and builds first.

## Task 4: `CLAUDE.md`

## Task 5: server check on Paper 26.3

- [ ] Clean start, libraries resolved, every hook linked, commands registered, permissions registered,
      a 4.1.3 database opened unchanged, a failed and a good reload, a clean stop.
