package com.minecraftcitiesnetwork.health.database;

import com.minecraftcitiesnetwork.health.database.entity.PlayerBloodstreamRow;
import com.minecraftcitiesnetwork.health.database.entity.PlayerDiseaseRow;
import com.minecraftcitiesnetwork.health.database.entity.PlayerTreatmentRow;
import com.minecraftcitiesnetwork.health.database.entity.VaccinationRecordRow;
import com.minecraftcitiesnetwork.health.database.mapper.ModelIdMapper;
import com.minecraftcitiesnetwork.health.database.mapper.PlayerBloodstreamMapper;
import com.minecraftcitiesnetwork.health.database.mapper.PlayerDiseaseMapper;
import com.minecraftcitiesnetwork.health.database.mapper.PlayerTreatmentMapper;
import com.minecraftcitiesnetwork.health.database.mapper.VaccinationRecordMapper;
import com.minecraftcitiesnetwork.health.disease.LoadedModels;
import com.minecraftcitiesnetwork.health.disease.LoadedModels.Category;
import com.minecraftcitiesnetwork.health.utils.registry.Identifiable;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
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
            return composePlayerData(playerUuid,
                    session.playerDiseaseMapper().selectByPlayer(playerUuid),
                    session.playerTreatmentMapper().selectByPlayer(playerUuid),
                    session.vaccinationRecordMapper().selectByPlayer(playerUuid),
                    session.playerBloodstreamMapper().selectByPlayer(playerUuid));
        }
    }

    @NotNull
    private static PlayerData composePlayerData(@NotNull UUID playerUuid,
                                                @NotNull List<PlayerDiseaseRow> diseaseRows,
                                                @NotNull List<PlayerTreatmentRow> treatmentRows,
                                                @NotNull List<VaccinationRecordRow> vaccineRows,
                                                @NotNull List<PlayerBloodstreamRow> bloodstreamRows) {
        Map<String, SymptomHolderData> diseases = new HashMap<>();
        for (PlayerDiseaseRow row : diseaseRows) {
            diseases.computeIfAbsent(row.diseaseId(), SymptomHolderData::new).addSymptom(row.symptomId());
        }
        Map<String, SymptomHolderData> treatments = new HashMap<>();
        for (PlayerTreatmentRow row : treatmentRows) {
            treatments.computeIfAbsent(row.treatmentId(), SymptomHolderData::new).addSymptom(row.symptomId());
        }
        Set<VaccineRecord> vaccines = new HashSet<>(vaccineRows.size());
        for (VaccinationRecordRow row : vaccineRows) {
            vaccines.add(new VaccineRecord(row.vaccineId(), row.vaccineExpiryDate()));
        }
        Map<String, Integer> bloodstream = HashMap.newHashMap(bloodstreamRows.size());
        for (PlayerBloodstreamRow row : bloodstreamRows) {
            if (row.internalAmount() > 0) {
                bloodstream.put(row.treatmentId(), row.internalAmount());
            }
        }
        return new PlayerData(playerUuid, diseases.values(), treatments.values(), vaccines, bloodstream);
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
        PlayerTreatmentMapper treatmentMapper = session.playerTreatmentMapper();
        VaccinationRecordMapper vaccinationMapper = session.vaccinationRecordMapper();
        PlayerBloodstreamMapper bloodstreamMapper = session.playerBloodstreamMapper();

        diseaseMapper.deleteByPlayer(uuid);
        treatmentMapper.deleteByPlayer(uuid);
        vaccinationMapper.deleteByPlayer(uuid);
        bloodstreamMapper.deleteByPlayer(uuid);

        for (SymptomHolderData holder : playerData.diseaseData().values()) {
            for (String symptomId : holder.symptoms()) {
                if (isStored(stored.diseases(), "disease", holder.modelId(), uuid)
                        && isStored(stored.symptoms(), "symptom", symptomId, uuid)) {
                    diseaseMapper.insert(new PlayerDiseaseRow(uuid, holder.modelId(), symptomId));
                }
            }
        }
        for (SymptomHolderData holder : playerData.treatmentData().values()) {
            for (String symptomId : holder.symptoms()) {
                if (isStored(stored.treatments(), "treatment", holder.modelId(), uuid)
                        && isStored(stored.symptoms(), "symptom", symptomId, uuid)) {
                    treatmentMapper.insert(new PlayerTreatmentRow(uuid, holder.modelId(), symptomId));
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
