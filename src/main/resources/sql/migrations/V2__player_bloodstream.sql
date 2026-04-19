CREATE TABLE IF NOT EXISTS PLAYER_BLOODSTREAM (
    player_uuid BLOB NOT NULL,
    treatment_id TEXT NOT NULL,
    internal_amount INTEGER NOT NULL,
    PRIMARY KEY (player_uuid, treatment_id),
    FOREIGN KEY (treatment_id) REFERENCES TREATMENT(treatment_id) ON DELETE CASCADE
);
