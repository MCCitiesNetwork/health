package com.minecraftcitiesnetwork.health.database;

import org.apache.ibatis.session.SqlSession;
import com.minecraftcitiesnetwork.health.database.entity.PlayerBloodstreamRow;
import com.minecraftcitiesnetwork.health.database.entity.PlayerDiseaseRow;
import com.minecraftcitiesnetwork.health.database.entity.PlayerTreatmentRow;
import com.minecraftcitiesnetwork.health.database.entity.VaccinationRecordRow;
import com.minecraftcitiesnetwork.health.database.mapper.DiseaseMapper;
import com.minecraftcitiesnetwork.health.database.mapper.PlayerBloodstreamMapper;
import com.minecraftcitiesnetwork.health.database.mapper.PlayerDiseaseMapper;
import com.minecraftcitiesnetwork.health.database.mapper.PlayerTreatmentMapper;
import com.minecraftcitiesnetwork.health.database.mapper.SymptomMapper;
import com.minecraftcitiesnetwork.health.database.mapper.TreatmentMapper;
import com.minecraftcitiesnetwork.health.database.mapper.VaccinationRecordMapper;
import com.minecraftcitiesnetwork.health.database.mapper.VaccineMapper;
import com.minecraftcitiesnetwork.health.disease.Disease;
import com.minecraftcitiesnetwork.health.disease.LoadedModels.Category;
import com.minecraftcitiesnetwork.health.disease.Symptom;
import com.minecraftcitiesnetwork.health.disease.Treatment;
import com.minecraftcitiesnetwork.health.disease.Vaccine;
import com.minecraftcitiesnetwork.health.utils.registry.Identifiable;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Supplier;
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
        static StoredIds read(@NotNull SqlSessionWrapper wrapper) {
            return new StoredIds(
                    Set.copyOf(wrapper.diseaseMapper().selectAllIds()),
                    Set.copyOf(wrapper.symptomMapper().selectAllIds()),
                    Set.copyOf(wrapper.treatmentMapper().selectAllIds()),
                    Set.copyOf(wrapper.vaccineMapper().selectAllIds()));
        }
    }

    public void updateDiseases(@NotNull Category<Disease> diseases) {
        Set<String> ids = diseases.models().stream().map(Identifiable::id).collect(Collectors.toUnmodifiableSet());
        try (SqlSessionWrapper wrapper = this.database.openSession();
             SqlSession session = wrapper.session()) {
            DiseaseMapper mapper = wrapper.diseaseMapper();
            syncIds(ids, diseases.safeToPrune(),
                    mapper::selectAllIds, mapper::insert, mapper::deleteById);
            session.commit();
        }
    }

    public void updateSymptoms(@NotNull Category<Symptom> symptoms) {
        Set<String> ids = symptoms.models().stream().map(Identifiable::id).collect(Collectors.toUnmodifiableSet());
        try (SqlSessionWrapper wrapper = this.database.openSession();
             SqlSession session = wrapper.session()) {
            SymptomMapper mapper = wrapper.symptomMapper();
            syncIds(ids, symptoms.safeToPrune(),
                    mapper::selectAllIds, mapper::insert, mapper::deleteById);
            session.commit();
        }
    }

    public void updateTreatments(@NotNull Category<Treatment> treatments) {
        Set<String> ids = treatments.models().stream().map(Identifiable::id).collect(Collectors.toUnmodifiableSet());
        try (SqlSessionWrapper wrapper = this.database.openSession();
             SqlSession session = wrapper.session()) {
            TreatmentMapper mapper = wrapper.treatmentMapper();
            syncIds(ids, treatments.safeToPrune(),
                    mapper::selectAllIds, mapper::insert, mapper::deleteById);
            session.commit();
        }
    }

    public void updateVaccines(@NotNull Category<Vaccine> vaccines) {
        Set<String> ids = vaccines.models().stream().map(Identifiable::id).collect(Collectors.toUnmodifiableSet());
        try (SqlSessionWrapper wrapper = this.database.openSession();
             SqlSession session = wrapper.session()) {
            VaccineMapper mapper = wrapper.vaccineMapper();
            syncIds(ids, vaccines.safeToPrune(),
                    mapper::selectAllIds, mapper::insert, mapper::deleteById);
            session.commit();
        }
    }

    private static void syncIds(@NotNull Set<String> desired,
                                boolean prune,
                                @NotNull Supplier<List<String>> selectAll,
                                @NotNull Consumer<String> insert,
                                @NotNull Consumer<String> delete) {
        Set<String> existing = new HashSet<>(selectAll.get());
        if (existing.size() == desired.size() && existing.containsAll(desired)) {
            return;
        }
        for (String id : existing) {
            if (prune && !desired.contains(id)) {
                delete.accept(id);
            }
        }
        for (String id : desired) {
            if (!existing.contains(id)) {
                insert.accept(id);
            }
        }
    }

    @NotNull
    public PlayerData getPlayerData(@NotNull UUID playerUuid) {
        try (SqlSessionWrapper wrapper = this.database.openSession();
             SqlSession session = wrapper.session()) {
            List<PlayerDiseaseRow> diseaseRows = wrapper.playerDiseaseMapper().selectByPlayer(playerUuid);
            List<PlayerTreatmentRow> treatmentRows = wrapper.playerTreatmentMapper().selectByPlayer(playerUuid);
            List<VaccinationRecordRow> vaccineRows = wrapper.vaccinationRecordMapper().selectByPlayer(playerUuid);
            List<PlayerBloodstreamRow> bloodstreamRows = wrapper.playerBloodstreamMapper().selectByPlayer(playerUuid);
            session.commit();
            return composePlayerData(playerUuid, diseaseRows, treatmentRows, vaccineRows, bloodstreamRows);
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
        try (SqlSessionWrapper wrapper = this.database.openSession();
             SqlSession session = wrapper.session()) {
            writePlayer(wrapper, StoredIds.read(wrapper), playerData);
            session.commit();
        }
    }

    /** Saves each player in their own transaction, so one failure is logged and costs nobody else their save. */
    public void savePlayerData(@NotNull Collection<PlayerData> players) {
        for (PlayerData playerData : players) {
            try {
                savePlayerData(playerData);
            } catch (RuntimeException ex) {
                this.logger.log(Level.SEVERE, "Failed to save player data for " + playerData.uuid(), ex);
            }
        }
    }

    private void writePlayer(@NotNull SqlSessionWrapper wrapper, @NotNull StoredIds stored,
                             @NotNull PlayerData playerData) {
        UUID uuid = playerData.uuid();
        PlayerDiseaseMapper diseaseMapper = wrapper.playerDiseaseMapper();
        PlayerTreatmentMapper treatmentMapper = wrapper.playerTreatmentMapper();
        VaccinationRecordMapper vaccinationMapper = wrapper.vaccinationRecordMapper();
        PlayerBloodstreamMapper bloodstreamMapper = wrapper.playerBloodstreamMapper();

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

    public void removePlayerData(@NotNull UUID playerUuid) {
        try (SqlSessionWrapper wrapper = this.database.openSession();
             SqlSession session = wrapper.session()) {
            wrapper.playerDiseaseMapper().deleteByPlayer(playerUuid);
            wrapper.playerTreatmentMapper().deleteByPlayer(playerUuid);
            wrapper.vaccinationRecordMapper().deleteByPlayer(playerUuid);
            wrapper.playerBloodstreamMapper().deleteByPlayer(playerUuid);
            session.commit();
        }
    }
}
