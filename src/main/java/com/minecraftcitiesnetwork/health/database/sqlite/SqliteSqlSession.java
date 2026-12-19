package com.minecraftcitiesnetwork.health.database.sqlite;

import org.apache.ibatis.session.SqlSession;
import org.jetbrains.annotations.NotNull;
import com.minecraftcitiesnetwork.health.database.SqlSessionWrapper;
import com.minecraftcitiesnetwork.health.database.mapper.BlockPositionMapper;
import com.minecraftcitiesnetwork.health.database.mapper.ModelIdMapper;
import com.minecraftcitiesnetwork.health.database.mapper.PlayerBloodstreamMapper;
import com.minecraftcitiesnetwork.health.database.mapper.PlayerDiseaseMapper;
import com.minecraftcitiesnetwork.health.database.mapper.PlayerDiseaseSymptomMapper;
import com.minecraftcitiesnetwork.health.database.mapper.PlayerTreatmentMapper;
import com.minecraftcitiesnetwork.health.database.mapper.VaccinationRecordMapper;
import com.minecraftcitiesnetwork.health.database.sqlite.mapper.SqliteBlockPositionMapper;
import com.minecraftcitiesnetwork.health.database.sqlite.mapper.SqliteDiseaseMapper;
import com.minecraftcitiesnetwork.health.database.sqlite.mapper.SqlitePlayerBloodstreamMapper;
import com.minecraftcitiesnetwork.health.database.sqlite.mapper.SqlitePlayerDiseaseMapper;
import com.minecraftcitiesnetwork.health.database.sqlite.mapper.SqlitePlayerDiseaseSymptomMapper;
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
    public @NotNull ModelIdMapper diseaseMapper() {
        return this.session.getMapper(SqliteDiseaseMapper.class);
    }

    @Override
    public @NotNull ModelIdMapper symptomMapper() {
        return this.session.getMapper(SqliteSymptomMapper.class);
    }

    @Override
    public @NotNull ModelIdMapper treatmentMapper() {
        return this.session.getMapper(SqliteTreatmentMapper.class);
    }

    @Override
    public @NotNull ModelIdMapper vaccineMapper() {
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
    public @NotNull PlayerDiseaseSymptomMapper playerDiseaseSymptomMapper() {
        return this.session.getMapper(SqlitePlayerDiseaseSymptomMapper.class);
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
    public void commit() {
        this.session.commit();
    }

    @Override
    public void rollback() {
        // Forced: MyBatis otherwise skips it when no statement it ran marked the session as changed.
        this.session.rollback(true);
    }

    @Override
    public void close() {
        this.session.close();
    }
}
