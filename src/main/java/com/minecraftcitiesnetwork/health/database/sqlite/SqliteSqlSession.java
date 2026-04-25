package com.minecraftcitiesnetwork.health.database.sqlite;

import org.apache.ibatis.session.SqlSession;
import org.jetbrains.annotations.NotNull;
import com.minecraftcitiesnetwork.health.database.SqlSessionWrapper;
import com.minecraftcitiesnetwork.health.database.mapper.BlockPositionMapper;
import com.minecraftcitiesnetwork.health.database.mapper.DiseaseMapper;
import com.minecraftcitiesnetwork.health.database.mapper.PlayerBloodstreamMapper;
import com.minecraftcitiesnetwork.health.database.mapper.PlayerDiseaseMapper;
import com.minecraftcitiesnetwork.health.database.mapper.PlayerTreatmentMapper;
import com.minecraftcitiesnetwork.health.database.mapper.SymptomMapper;
import com.minecraftcitiesnetwork.health.database.mapper.TreatmentMapper;
import com.minecraftcitiesnetwork.health.database.mapper.VaccinationRecordMapper;
import com.minecraftcitiesnetwork.health.database.mapper.VaccineMapper;
import com.minecraftcitiesnetwork.health.database.sqlite.mapper.SqliteBlockPositionMapper;
import com.minecraftcitiesnetwork.health.database.sqlite.mapper.SqliteDiseaseMapper;
import com.minecraftcitiesnetwork.health.database.sqlite.mapper.SqlitePlayerBloodstreamMapper;
import com.minecraftcitiesnetwork.health.database.sqlite.mapper.SqlitePlayerDiseaseMapper;
import com.minecraftcitiesnetwork.health.database.sqlite.mapper.SqlitePlayerTreatmentMapper;
import com.minecraftcitiesnetwork.health.database.sqlite.mapper.SqliteSymptomMapper;
import com.minecraftcitiesnetwork.health.database.sqlite.mapper.SqliteTreatmentMapper;
import com.minecraftcitiesnetwork.health.database.sqlite.mapper.SqliteVaccinationRecordMapper;
import com.minecraftcitiesnetwork.health.database.sqlite.mapper.SqliteVaccineMapper;

public record SqliteSqlSession(@NotNull SqlSession session) implements SqlSessionWrapper {

    @Override
    public @NotNull BlockPositionMapper blockPositionMapper() {
        return this.session.getMapper(SqliteBlockPositionMapper.class);
    }

    @Override
    public @NotNull DiseaseMapper diseaseMapper() {
        return this.session.getMapper(SqliteDiseaseMapper.class);
    }

    @Override
    public @NotNull SymptomMapper symptomMapper() {
        return this.session.getMapper(SqliteSymptomMapper.class);
    }

    @Override
    public @NotNull TreatmentMapper treatmentMapper() {
        return this.session.getMapper(SqliteTreatmentMapper.class);
    }

    @Override
    public @NotNull VaccineMapper vaccineMapper() {
        return this.session.getMapper(SqliteVaccineMapper.class);
    }

    @Override
    public @NotNull VaccinationRecordMapper vaccinationRecordMapper() {
        return this.session.getMapper(SqliteVaccinationRecordMapper.class);
    }

    @Override
    public @NotNull PlayerDiseaseMapper playerDiseaseMapper() {
        return this.session.getMapper(SqlitePlayerDiseaseMapper.class);
    }

    @Override
    public @NotNull PlayerTreatmentMapper playerTreatmentMapper() {
        return this.session.getMapper(SqlitePlayerTreatmentMapper.class);
    }

    @Override
    public @NotNull PlayerBloodstreamMapper playerBloodstreamMapper() {
        return this.session.getMapper(SqlitePlayerBloodstreamMapper.class);
    }

    @Override
    public void close() {
        this.session.close();
    }
}
