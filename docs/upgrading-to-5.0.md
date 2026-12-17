# Upgrading from 4.x to 5.0

Health 5.0 needs Paper 26.3 and Java 25. It renames its database tables and its permissions.

## Before you start

1. Back up `plugins/Health` and your permission data.
2. Check that WorldEdit, WorldGuard and Nexo are installed. Health does not start without them.
3. If other software reads `database.db`, update its queries from the table below.

## Permissions

Old names are not honoured: a group holding only an old name loses that access. Groups that hold the
bundles `health.user` or `health.admin` need no change. `health.bypass` and
`health.bypass.treatment-regions` keep their names.

| 4.x | 5.0 |
| --- | --- |
| `health.user.symptoms` | `health.command.symptoms` |
| `health.user.symptoms.others` | `health.command.symptoms.others` |
| `health.user.sideeffects` | `health.command.sideeffects` |
| `health.user.sideeffects.others` | `health.command.sideeffects.others` |
| `health.user.temperature` | `health.command.temperature` |
| `health.user.temperature.others` | `health.command.temperature.others` |
| `health.user.vaccines` | `health.command.vaccines` |
| `health.user.vaccines.others` | `health.command.vaccines.others` |
| `health.user.bloodtest` | `health.command.bloodtest` |
| `health.user.bloodtest.others` | `health.command.bloodtest.others` |
| `health.user.list` | `health.command.list` |
| `health.user.list.diseases` | `health.command.list.diseases` |
| `health.user.list.symptoms` | `health.command.list.symptoms` |
| `health.user.list.treatments` | `health.command.list.treatments` |
| `health.user.list.vaccines` | `health.command.list.vaccines` |
| `health.admin.treat` | `health.command.treat` |
| `health.admin.treat.others` | `health.command.treat.others` |
| `health.admin.givedisease` | `health.command.give.disease` |
| `health.admin.givedisease.others` | `health.command.give.disease.others` |
| `health.admin.setbasin` | `health.command.setbasin` |
| `health.admin.reload` | `health.command.reload` |

Two things changed besides the names:

- **Treating another player needs `health.command.treat.others`.** In 4.x `health.admin.treat` was
  enough. Give your medic groups both.
- **Ordinary players no longer hold `bloodtest` or any `.others` permission**, which 4.x before 4.1.3
  gave everyone by mistake. Grant them to the groups that need them.

### With LuckPerms

Run these in the console. Each asks you to confirm with a code. Wildcards such as `health.user.*` are
not matched by them, so check for those by hand.

```
lp bulkupdate all update permission health.command.symptoms "permission == health.user.symptoms"
lp bulkupdate all update permission health.command.symptoms.others "permission == health.user.symptoms.others"
lp bulkupdate all update permission health.command.sideeffects "permission == health.user.sideeffects"
lp bulkupdate all update permission health.command.sideeffects.others "permission == health.user.sideeffects.others"
lp bulkupdate all update permission health.command.temperature "permission == health.user.temperature"
lp bulkupdate all update permission health.command.temperature.others "permission == health.user.temperature.others"
lp bulkupdate all update permission health.command.vaccines "permission == health.user.vaccines"
lp bulkupdate all update permission health.command.vaccines.others "permission == health.user.vaccines.others"
lp bulkupdate all update permission health.command.bloodtest "permission == health.user.bloodtest"
lp bulkupdate all update permission health.command.bloodtest.others "permission == health.user.bloodtest.others"
lp bulkupdate all update permission health.command.list "permission == health.user.list"
lp bulkupdate all update permission health.command.list.diseases "permission == health.user.list.diseases"
lp bulkupdate all update permission health.command.list.symptoms "permission == health.user.list.symptoms"
lp bulkupdate all update permission health.command.list.treatments "permission == health.user.list.treatments"
lp bulkupdate all update permission health.command.list.vaccines "permission == health.user.list.vaccines"
lp bulkupdate all update permission health.command.treat "permission == health.admin.treat"
lp bulkupdate all update permission health.command.treat.others "permission == health.admin.treat.others"
lp bulkupdate all update permission health.command.give.disease "permission == health.admin.givedisease"
lp bulkupdate all update permission health.command.give.disease.others "permission == health.admin.givedisease.others"
lp bulkupdate all update permission health.command.setbasin "permission == health.admin.setbasin"
lp bulkupdate all update permission health.command.reload "permission == health.admin.reload"
```

## Database

The first start copies `database.db` to `database-pre-v4.db`, then renames the tables and splits
one in two. No data is lost. If the copy cannot be written, nothing is changed and Health disables itself.

| 4.x | 5.0 |
| --- | --- |
| `DISEASE`, `SYMPTOM`, `TREATMENT`, `VACCINE` | `Disease`, `Symptom`, `Treatment`, `Vaccine` |
| `VACCINATION_RECORD` | `VaccinationRecord` |
| `PLAYER_DISEASE_LOOKUP` | `PlayerDiseaseSymptom`, and `PlayerDisease` with one row per disease a player has |
| `PLAYER_TREATMENT_LOOKUP` | `PlayerTreatment` |
| `PLAYER_BLOODSTREAM` | `PlayerBloodstream` |
| `BLOCK_POSITION` | `BlockPosition` |
| `schema_version` | `health_schema_version` |

Columns change from `snake_case` to `camelCase`, for example `player_uuid` to `playerUuid`.

## Files

- Each start writes the shipped `configuration.yml`, `messages.yml` and `examples.yml` to
  `plugins/Health/defaults`. Compare them with your own files to see what a version added. Changes made
  in `defaults` are overwritten.
- If your `configuration.yml` or `messages.yml` lacks a key, the log names it at startup and the shipped
  value is used.
  Health does not edit your file.
- `dummy-data.yml` is no longer written and `dummy-input.yml` is no longer read. You can delete both.
  `defaults/examples.yml` shows how to write each kind of disease, symptom, treatment and vaccine.
- A chance or infection rate outside 0 to 100 is now refused when the file loads, and the log names the
  file. In 4.x it loaded, and caused errors once a player met the disease or took the treatment.
- A `protection-rate-percent` outside 0 to 100, a negative `radius` and a `TEMPERATURE` criterion without a
  `temperature` are refused too. In 4.x a negative radius counted as positive, and a missing temperature as 0.
- The log names any model file that mentions a symptom or disease that does not exist. The file still loads,
  without the unknown one, as in 4.x.

## Fixes players will notice

- Diseases with a `MOB_DAMAGE` criterion now infect. In 4.x the check looked at the player who was hurt
  instead of the mob, so listing a mob had no effect. Review their `infection-chance-percent` first.
- **Hand washing works the right way round.** With `general-infection-disease-id` set, a treatment infects the
  patient when whoever gave it has **not** washed recently. In 4.x it infected them when they had. This includes
  players who treat themselves. A wash still counts after a `/health reload` or a relog.
- **Vaccines protect at their `protection-rate-percent`.** In 4.x every vaccine stopped every infection,
  whatever its rate. Now that share of doses takes: a dose that takes protects fully until it expires, and one
  that does not take protects not at all. It is decided once per dose, so relogging or a restart does not change
  it, and a new dose is decided again. Doses players already hold from 4.x are decided the same way, so below
  `100` some vaccinated players lose their protection on upgrade. Set the rate to `100` to keep full protection.
- **A `MISDIAGNOSIS` side effect happens only when nothing was cured, and then by its `chance-percent`.** In 4.x
  it was certain when nothing was cured, and the chance applied to patients who were cured.
- Instant harm that counts as dealt by the medic does 6 damage at level I, as in vanilla, instead of 3.
- An overdose also kills a player who was hurt in the last half second. In 4.x they could survive it.
- A symptom with several causes lasts until the last one ends. A repeated dose extends a side effect.
- A disease that gave the player no symptoms is kept when they leave. In 4.x it was gone when they came back.
- Lasting side effects come back after a death, for the time they have left.
- When several symptoms make a player glow, the highest `priority` decides the colour, and removing a glow from
  its file ends it on reload.
- For `ENTITY_PROXIMITY`, each mob infects within its own distance. In 4.x the largest one applied to all.
- Lava heat keeps its decimals, so `2.4` is no longer `2`.
- A wash basin works from every side. In 4.x clicks on its top, south and east faces did nothing.

## Going back to 4.x

4.x cannot read a 5.0 database. Stop the server, delete `database.db`, `database.db-wal` and
`database.db-shm`, rename `database-pre-v4.db` to `database.db`, and install the 4.x jar. Anything that
happened to players since the upgrade is lost.
