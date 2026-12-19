-- Tables become PascalCase and columns camelCase. Renames keep every row, and SQLite rewrites the
-- foreign keys that point at a renamed table or column.
--
-- SQLite compares table names without case, so DISEASE cannot become Disease directly.
ALTER TABLE DISEASE RENAME TO disease_v3;
ALTER TABLE disease_v3 RENAME TO Disease;
ALTER TABLE SYMPTOM RENAME TO symptom_v3;
ALTER TABLE symptom_v3 RENAME TO Symptom;
ALTER TABLE TREATMENT RENAME TO treatment_v3;
ALTER TABLE treatment_v3 RENAME TO Treatment;
ALTER TABLE VACCINE RENAME TO vaccine_v3;
ALTER TABLE vaccine_v3 RENAME TO Vaccine;

ALTER TABLE VACCINATION_RECORD RENAME TO VaccinationRecord;
ALTER TABLE PLAYER_DISEASE_LOOKUP RENAME TO PlayerDisease;
ALTER TABLE PLAYER_TREATMENT_LOOKUP RENAME TO PlayerTreatment;
ALTER TABLE PLAYER_BLOODSTREAM RENAME TO PlayerBloodstream;
ALTER TABLE BLOCK_POSITION RENAME TO BlockPosition;

ALTER TABLE Disease RENAME COLUMN disease_id TO diseaseId;
ALTER TABLE Symptom RENAME COLUMN symptom_id TO symptomId;
ALTER TABLE Treatment RENAME COLUMN treatment_id TO treatmentId;
ALTER TABLE Vaccine RENAME COLUMN vaccine_id TO vaccineId;

ALTER TABLE VaccinationRecord RENAME COLUMN vaccination_record_id TO vaccinationRecordId;
ALTER TABLE VaccinationRecord RENAME COLUMN player_uuid TO playerUuid;
ALTER TABLE VaccinationRecord RENAME COLUMN vaccine_id TO vaccineId;
ALTER TABLE VaccinationRecord RENAME COLUMN vaccine_expiry_date TO vaccineExpiryDate;

ALTER TABLE PlayerDisease RENAME COLUMN player_uuid TO playerUuid;
ALTER TABLE PlayerDisease RENAME COLUMN disease_id TO diseaseId;
ALTER TABLE PlayerDisease RENAME COLUMN symptom_id TO symptomId;

ALTER TABLE PlayerTreatment RENAME COLUMN player_uuid TO playerUuid;
ALTER TABLE PlayerTreatment RENAME COLUMN treatment_id TO treatmentId;
ALTER TABLE PlayerTreatment RENAME COLUMN symptom_id TO symptomId;

ALTER TABLE PlayerBloodstream RENAME COLUMN player_uuid TO playerUuid;
ALTER TABLE PlayerBloodstream RENAME COLUMN treatment_id TO treatmentId;
ALTER TABLE PlayerBloodstream RENAME COLUMN internal_amount TO internalAmount;

ALTER TABLE BlockPosition RENAME COLUMN block_pos_world TO blockPosWorld;
ALTER TABLE BlockPosition RENAME COLUMN block_pos_x TO blockPosX;
ALTER TABLE BlockPosition RENAME COLUMN block_pos_y TO blockPosY;
ALTER TABLE BlockPosition RENAME COLUMN block_pos_z TO blockPosZ;
