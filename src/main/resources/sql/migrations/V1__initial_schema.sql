CREATE TABLE IF NOT EXISTS DISEASE (
    disease_id TEXT NOT NULL PRIMARY KEY
);

CREATE TABLE IF NOT EXISTS SYMPTOM (
    symptom_id TEXT NOT NULL PRIMARY KEY
);

CREATE TABLE IF NOT EXISTS TREATMENT (
    treatment_id TEXT NOT NULL PRIMARY KEY
);

CREATE TABLE IF NOT EXISTS VACCINE (
    vaccine_id TEXT NOT NULL PRIMARY KEY
);

CREATE TABLE IF NOT EXISTS VACCINATION_RECORD (
    vaccination_record_id INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,
    player_uuid BLOB NOT NULL,
    vaccine_id TEXT NOT NULL,
    vaccine_expiry_date TEXT NOT NULL,
    UNIQUE (player_uuid, vaccine_id, vaccine_expiry_date),
    FOREIGN KEY (vaccine_id) REFERENCES VACCINE(vaccine_id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS PLAYER_DISEASE_LOOKUP (
    player_uuid BLOB NOT NULL,
    disease_id TEXT NOT NULL,
    symptom_id TEXT NOT NULL,
    PRIMARY KEY (player_uuid, disease_id, symptom_id),
    FOREIGN KEY (disease_id) REFERENCES DISEASE(disease_id) ON DELETE CASCADE,
    FOREIGN KEY (symptom_id) REFERENCES SYMPTOM(symptom_id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS PLAYER_TREATMENT_LOOKUP (
    player_uuid BLOB NOT NULL,
    treatment_id TEXT NOT NULL,
    symptom_id TEXT NOT NULL,
    PRIMARY KEY (player_uuid, treatment_id, symptom_id),
    FOREIGN KEY (treatment_id) REFERENCES TREATMENT(treatment_id) ON DELETE CASCADE,
    FOREIGN KEY (symptom_id) REFERENCES SYMPTOM(symptom_id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS BLOCK_POSITION (
    block_pos_world BLOB NOT NULL,
    block_pos_x INTEGER NOT NULL,
    block_pos_y INTEGER NOT NULL,
    block_pos_z INTEGER NOT NULL,
    PRIMARY KEY (block_pos_world, block_pos_x, block_pos_y, block_pos_z)
);
