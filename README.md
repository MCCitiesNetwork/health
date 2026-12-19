# Health

A Paper plugin that adds diseases, symptoms, treatments and vaccines to your server. You define each
one in its own YAML file. Data is stored in SQLite.

- Players catch diseases from biomes, food, damage, mobs, temperature or each other.
- Symptoms run commands, deal damage, apply potion effects, glow, make players vomit or play sounds.
- Treatments and vaccines are Nexo items. Treatments can leave side effects and build up in the bloodstream.
- Players have a body temperature that depends on biome, armour, weather and nearby heat.
- Wash basins let medics clean their hands before treating someone.

## Requirements

| Needed | Version Health is built against |
| --- | --- |
| Java | 25 |
| Paper | 26.3 |
| [Nexo](https://nexomc.com) (paid) | 1.31.0 |
| [WorldEdit](https://enginehub.org/worldedit) | 7.4.6 |
| [WorldGuard](https://enginehub.org/worldguard) | 7.0.21 |

Health does not start without Nexo, WorldEdit and WorldGuard.
[PlaceholderAPI](https://github.com/PlaceholderAPI/PlaceholderAPI) and
[EssentialsX](https://essentialsx.net) are optional. Folia is not supported.

## Install

1. Download `Health-<version>-all.jar` from the [releases page](https://github.com/MCCitiesNetwork/health/releases), or [build it](#build).
2. Put it in your server's `plugins` folder.
3. Start the server. Paper downloads MyBatis and the SQLite driver.
4. Add your diseases, symptoms, treatments and vaccines to the folders of those names in
   `plugins/Health`, then run `/health reload`.

`plugins/Health/defaults/examples.yml` shows every option of each file type. The same file is in the
source at [examples.yml](src/main/resources/examples.yml).

Upgrading from 4.x renames permissions and database tables. Read
[Upgrading from 4.x to 5.0](docs/upgrading-to-5.0.md) first.

## Commands

| Command | What it does | Permission |
| --- | --- | --- |
| `/health`, `/health help` | Lists the commands you can use | none |
| `/health symptoms` | Shows your symptoms | `health.command.symptoms` |
| `/health sideeffects` | Shows your side effects | `health.command.sideeffects` |
| `/health vaccines` | Shows your vaccines | `health.command.vaccines` |
| `/health temperature` | Shows your body temperature | `health.command.temperature` |
| `/health bloodtest` | Shows what is in your bloodstream | `health.command.bloodtest` |
| `/health list diseases` | Lists diseases. Also `symptoms`, `treatments`, `vaccines` | `health.command.list.<type>` |
| `/health info disease <id>` | Describes one. Also `symptom`, `treatment`, `vaccine` | `health.command.list.<type>` |
| `/health treat <player>` | Cures a player. `--disease <id>` picks diseases, `--sideeffects` clears side effects | `health.command.treat` |
| `/health give disease <id>` | Gives a disease | `health.command.give.disease` |
| `/health setbasin` | Makes the cauldron you look at a wash basin | `health.command.setbasin` |
| `/health reload` | Reloads all files | `health.command.reload` |

`symptoms`, `sideeffects`, `vaccines`, `temperature`, `bloodtest` and `give disease` take
`--player <name>` to act on someone else. That needs the same permission with `.others` added, as
does using `treat` on someone else.

By default, everyone can view their own symptoms, side effects, vaccines and temperature, and the
lists. The rest is for operators. `health.user` and `health.admin` bundle these.

| Other permissions | Effect | Default |
| --- | --- | --- |
| `health.bypass` | Immune to all diseases | op |
| `health.bypass.treatment-regions` | Can treat others in regions where that is disabled | op |

## Placeholders

With PlaceholderAPI installed: `%health_temperature%`, `%health_diseases%`, `%health_symptoms%`,
`%health_side-effects%`, `%health_vaccines%` and `%health_team_colour%`.

## For developers

Health fires `TreatmentCuredEvent` after a treatment cures at least one disease. It carries the
treater, the patient and the treatment's id.

## Build

You need JDK 25.

```
./gradlew build
```

This runs the tests and Checkstyle and writes the jars to `build/libs`. Use the `-all` jar on a
server.

To run a test server, pass the path of your own Nexo jar:

```
./gradlew runServer -PnexoJar=/path/to/nexo.jar
```

The end-to-end tests are described in [src/test/e2e/README.md](src/test/e2e/README.md).

## Licence

Health is released under the [MIT licence](LICENSE).
