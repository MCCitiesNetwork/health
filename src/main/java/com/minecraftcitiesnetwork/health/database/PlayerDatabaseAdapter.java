package com.minecraftcitiesnetwork.health.database;

import com.minecraftcitiesnetwork.health.database.entity.PlayerBloodstreamRow;
import com.minecraftcitiesnetwork.health.database.entity.PlayerDiseaseRow;
import com.minecraftcitiesnetwork.health.database.entity.PlayerDiseaseSymptomRow;
import com.minecraftcitiesnetwork.health.database.entity.PlayerTreatmentRow;
import com.minecraftcitiesnetwork.health.database.entity.VaccinationRecordRow;
import com.minecraftcitiesnetwork.health.database.mapper.ModelIdMapper;
import com.minecraftcitiesnetwork.health.database.mapper.PlayerBloodstreamMapper;
import com.minecraftcitiesnetwork.health.database.mapper.PlayerDiseaseMapper;
import com.minecraftcitiesnetwork.health.database.mapper.PlayerDiseaseSymptomMapper;
import com.minecraftcitiesnetwork.health.database.mapper.PlayerTreatmentMapper;
import com.minecraftcitiesnetwork.health.database.mapper.VaccinationRecordMapper;
import com.minecraftcitiesnetwork.health.disease.LoadedModels;
import com.minecraftcitiesnetwork.health.disease.LoadedModels.Category;
import com.minecraftcitiesnetwork.health.utils.registry.Identifiable;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;

public class PlayerDatabaseAdapter {

    private final Database database;
    private final Logger logger;

    public PlayerDatabaseAdapter(@NotNull Database database, @NotNull Logger logger) {
        this.database = database;
        this.logger = logger;
    }

    /** The model ids the database holds, which player rows must reference. */
    private record StoredIds(@NotNull Set<String> diseases, @NotNull Set<String> symptoms,
                             @NotNull Set<String> treatments, @NotNull Set<String> vaccines) {

        @NotNull
        static StoredIds read(@NotNull SqlSessionWrapper session) {
            return new StoredIds(
                    Set.copyOf(session.diseaseMapper().selectAllIds()),
                    Set.copyOf(session.symptomMapper().selectAllIds()),
                    Set.copyOf(session.treatmentMapper().selectAllIds()),
                    Set.copyOf(session.vaccineMapper().selectAllIds()));
        }
    }

    /** Makes the stored ids match the loaded models, all or nothing. Nothing is deleted from an incomplete category. */
    public void syncModels(@NotNull LoadedModels models) {
        try (SqlSessionWrapper session = this.database.openSession()) {
            syncIds(session.diseaseMapper(), models.diseases());
            syncIds(session.symptomMapper(), models.symptoms());
            syncIds(session.treatmentMapper(), models.treatments());
            syncIds(session.vaccineMapper(), models.vaccines());
            session.commit();
        }
    }

    private static void syncIds(@NotNull ModelIdMapper mapper, @NotNull Category<?> category) {
        Set<String> loaded = category.models().stream().map(Identifiable::id).collect(Collectors.toSet());
        Set<String> stored = Set.copyOf(mapper.selectAllIds());
        if (category.safeToPrune()) {
            stored.stream().filter(id -> !loaded.contains(id)).forEach(mapper::deleteById);
        }
        loaded.stream().filter(id -> !stored.contains(id)).forEach(mapper::insert);
    }

    @NotNull
    public PlayerData getPlayerData(@NotNull UUID playerUuid) {
        try (SqlSessionWrapper session = this.database.openSession()) {
            PlayerData data = new PlayerData(playerUuid);
            session.playerDiseaseMapper().selectByPlayer(playerUuid)
                    .forEach(row -> data.addDiseaseSymptoms(row.diseaseId(), List.of()));
            session.playerDiseaseSymptomMapper().selectByPlayer(playerUuid)
                    .forEach(row -> data.addDiseaseSymptoms(row.diseaseId(), List.of(row.symptomId())));
            session.playerTreatmentMapper().selectByPlayer(playerUuid)
                    .forEach(row -> data.addTreatmentSymptoms(row.treatmentId(), List.of(row.symptomId())));
            session.vaccinationRecordMapper().selectByPlayer(playerUuid)
                    .forEach(row -> data.addVaccine(new VaccineRecord(row.vaccineId(), row.vaccineExpiryDate())));
            session.playerBloodstreamMapper().selectByPlayer(playerUuid)
                    .forEach(row -> data.setBloodstreamLevel(row.treatmentId(), row.internalAmount()));
            return data;
        }
    }

    public void savePlayerData(@NotNull PlayerData playerData) {
        try (SqlSessionWrapper session = this.database.openSession()) {
            writePlayer(session, StoredIds.read(session), playerData);
            session.commit();
        }
    }

    /** Commits each player separately, so one failure is logged and costs nobody else their save. */
    public void savePlayerData(@NotNull Collection<PlayerData> players) {
        try (SqlSessionWrapper session = this.database.openSession()) {
            StoredIds stored = StoredIds.read(session);
            for (PlayerData playerData : players) {
                try {
                    writePlayer(session, stored, playerData);
                    session.commit();
                } catch (RuntimeException ex) {
                    session.rollback();
                    this.logger.log(Level.SEVERE, "Failed to save player data for " + playerData.uuid(), ex);
                }
            }
        }
    }

    private void writePlayer(@NotNull SqlSessionWrapper session, @NotNull StoredIds stored,
                             @NotNull PlayerData playerData) {
        UUID uuid = playerData.uuid();
        PlayerDiseaseMapper diseaseMapper = session.playerDiseaseMapper();
        PlayerDiseaseSymptomMapper diseaseSymptomMapper = session.playerDiseaseSymptomMapper();
        PlayerTreatmentMapper treatmentMapper = session.playerTreatmentMapper();
        VaccinationRecordMapper vaccinationMapper = session.vaccinationRecordMapper();
        PlayerBloodstreamMapper bloodstreamMapper = session.playerBloodstreamMapper();

        diseaseMapper.deleteByPlayer(uuid);
        diseaseSymptomMapper.deleteByPlayer(uuid);
        treatmentMapper.deleteByPlayer(uuid);
        vaccinationMapper.deleteByPlayer(uuid);
        bloodstreamMapper.deleteByPlayer(uuid);

        for (Map.Entry<String, Set<String>> disease : playerData.diseaseData().entrySet()) {
            if (!isStored(stored.diseases(), "disease", disease.getKey(), uuid)) {
                continue;
            }
            diseaseMapper.insert(new PlayerDiseaseRow(uuid, disease.getKey()));
            for (String symptomId : disease.getValue()) {
                if (isStored(stored.symptoms(), "symptom", symptomId, uuid)) {
                    diseaseSymptomMapper.insert(new PlayerDiseaseSymptomRow(uuid, disease.getKey(), symptomId));
                }
            }
        }
        for (Map.Entry<String, Set<String>> treatment : playerData.treatmentData().entrySet()) {
            for (String symptomId : treatment.getValue()) {
                if (isStored(stored.treatments(), "treatment", treatment.getKey(), uuid)
                        && isStored(stored.symptoms(), "symptom", symptomId, uuid)) {
                    treatmentMapper.insert(new PlayerTreatmentRow(uuid, treatment.getKey(), symptomId));
                }
            }
        }
        for (VaccineRecord vaccine : playerData.vaccines().values()) {
            if (isStored(stored.vaccines(), "vaccine", vaccine.vaccineId(), uuid)) {
                vaccinationMapper.insert(
                        new VaccinationRecordRow(uuid, vaccine.vaccineId(), vaccine.protectionExpiry()));
            }
        }
        for (Map.Entry<String, Integer> entry : playerData.bloodstream().entrySet()) {
            if (isStored(stored.treatments(), "treatment", entry.getKey(), uuid)) {
                bloodstreamMapper.insert(new PlayerBloodstreamRow(uuid, entry.getKey(), entry.getValue()));
            }
        }
    }

    // A model can be removed by a reload while an online player still has it. Inserting its row would
    // break a foreign key and lose the player's whole save, so only that row is left out.
    private boolean isStored(@NotNull Set<String> ids, @NotNull String kind, @NotNull String id,
                             @NotNull UUID player) {
        if (ids.contains(id)) {
            return true;
        }
        this.logger.warning(() -> "Not saving " + kind + " '" + id + "' for player " + player
                + ": it is no longer a known " + kind + ".");
        return false;
    }
}
