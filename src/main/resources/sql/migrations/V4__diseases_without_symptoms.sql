-- A row per symptom left no trace of a disease that gave the player none, so it was gone after a rejoin.
-- The old rows become the symptoms, and PlayerDisease now says which diseases a player has.
ALTER TABLE PlayerDisease RENAME TO PlayerDiseaseSymptom;

CREATE TABLE PlayerDisease (
    playerUuid BLOB NOT NULL,
    diseaseId TEXT NOT NULL,
    PRIMARY KEY (playerUuid, diseaseId),
    FOREIGN KEY (diseaseId) REFERENCES Disease(diseaseId) ON DELETE CASCADE
);

INSERT INTO PlayerDisease (playerUuid, diseaseId)
SELECT DISTINCT playerUuid, diseaseId FROM PlayerDiseaseSymptom;
