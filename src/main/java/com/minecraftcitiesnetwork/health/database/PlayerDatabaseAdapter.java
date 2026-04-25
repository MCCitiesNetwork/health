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
import com.minecraftcitiesnetwork.health.disease.Symptom;
import com.minecraftcitiesnetwork.health.disease.Treatment;
import com.minecraftcitiesnetwork.health.disease.Vaccine;
import com.minecraftcitiesnetwork.health.utils.registry.Identifiable;

import javax.annotation.Nonnull;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.stream.Collectors;

public class PlayerDatabaseAdapter {

    private final Database database;

    public PlayerDatabaseAdapter(@Nonnull Database database) {
        this.database = database;
    }

    public void updateDiseases(@Nonnull Collection<Disease> diseases) {
        Set<String> ids = diseases.stream().map(Identifiable::id).collect(Collectors.toUnmodifiableSet());
        try (SqlSessionWrapper wrapper = this.database.openSession();
             SqlSession session = wrapper.session()) {
            DiseaseMapper mapper = wrapper.diseaseMapper();
            syncIds(ids, mapper::selectAllIds, mapper::insert, mapper::deleteById);
            session.commit();
        }
    }

    public void updateSymptoms(@Nonnull Collection<Symptom> symptoms) {
        Set<String> ids = symptoms.stream().map(Identifiable::id).collect(Collectors.toUnmodifiableSet());
        try (SqlSessionWrapper wrapper = this.database.openSession();
             SqlSession session = wrapper.session()) {
            SymptomMapper mapper = wrapper.symptomMapper();
            syncIds(ids, mapper::selectAllIds, mapper::insert, mapper::deleteById);
            session.commit();
        }
    }

    public void updateTreatments(@Nonnull Collection<Treatment> treatments) {
        Set<String> ids = treatments.stream().map(Identifiable::id).collect(Collectors.toUnmodifiableSet());
        try (SqlSessionWrapper wrapper = this.database.openSession();
             SqlSession session = wrapper.session()) {
            TreatmentMapper mapper = wrapper.treatmentMapper();
            syncIds(ids, mapper::selectAllIds, mapper::insert, mapper::deleteById);
            session.commit();
        }
    }

    public void updateVaccines(@Nonnull Collection<Vaccine> vaccines) {
        Set<String> ids = vaccines.stream().map(Identifiable::id).collect(Collectors.toUnmodifiableSet());
        try (SqlSessionWrapper wrapper = this.database.openSession();
             SqlSession session = wrapper.session()) {
            VaccineMapper mapper = wrapper.vaccineMapper();
            syncIds(ids, mapper::selectAllIds, mapper::insert, mapper::deleteById);
            session.commit();
        }
    }

    private static void syncIds(@Nonnull Set<String> desired,
                                @Nonnull Supplier<List<String>> selectAll,
                                @Nonnull Consumer<String> insert,
                                @Nonnull Consumer<String> delete) {
        Set<String> existing = new HashSet<>(selectAll.get());
        if (existing.size() == desired.size() && existing.containsAll(desired)) {
            return;
        }
        for (String id : existing) {
            if (!desired.contains(id)) {
                delete.accept(id);
            }
        }
        for (String id : desired) {
            if (!existing.contains(id)) {
                insert.accept(id);
            }
        }
    }

    @Nonnull
    public PlayerData getPlayerData(@Nonnull UUID playerUuid) {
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

    @Nonnull
    private static PlayerData composePlayerData(@Nonnull UUID playerUuid,
                                                @Nonnull List<PlayerDiseaseRow> diseaseRows,
                                                @Nonnull List<PlayerTreatmentRow> treatmentRows,
                                                @Nonnull List<VaccinationRecordRow> vaccineRows,
                                                @Nonnull List<PlayerBloodstreamRow> bloodstreamRows) {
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

    public void savePlayerData(@Nonnull PlayerData playerData) {
        try (SqlSessionWrapper wrapper = this.database.openSession();
             SqlSession session = wrapper.session()) {
            writePlayer(wrapper, playerData);
            session.commit();
        }
    }

    public void savePlayerData(@Nonnull Collection<PlayerData> players) {
        try (SqlSessionWrapper wrapper = this.database.openSession();
             SqlSession session = wrapper.session()) {
            for (PlayerData playerData : players) {
                writePlayer(wrapper, playerData);
            }
            session.commit();
        }
    }

    private static void writePlayer(@Nonnull SqlSessionWrapper wrapper, @Nonnull PlayerData playerData) {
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
                diseaseMapper.insert(new PlayerDiseaseRow(uuid, holder.modelId(), symptomId));
            }
        }
        for (SymptomHolderData holder : playerData.treatmentData().values()) {
            for (String symptomId : holder.symptoms()) {
                treatmentMapper.insert(new PlayerTreatmentRow(uuid, holder.modelId(), symptomId));
            }
        }
        for (VaccineRecord vaccine : playerData.vaccines().values()) {
            vaccinationMapper.insert(new VaccinationRecordRow(uuid, vaccine.vaccineId(), vaccine.protectionExpiry()));
        }
        for (Map.Entry<String, Integer> entry : playerData.bloodstream().entrySet()) {
            bloodstreamMapper.insert(new PlayerBloodstreamRow(uuid, entry.getKey(), entry.getValue()));
        }
    }

    public void removePlayerData(@Nonnull UUID playerUuid) {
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
