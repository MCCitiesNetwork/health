package com.minecraftcitiesnetwork.health.database;

import org.apache.ibatis.session.SqlSession;
import org.jetbrains.annotations.NotNull;
import com.minecraftcitiesnetwork.health.database.mapper.BlockPositionMapper;
import com.minecraftcitiesnetwork.health.database.mapper.DiseaseMapper;
import com.minecraftcitiesnetwork.health.database.mapper.PlayerBloodstreamMapper;
import com.minecraftcitiesnetwork.health.database.mapper.PlayerDiseaseMapper;
import com.minecraftcitiesnetwork.health.database.mapper.PlayerTreatmentMapper;
import com.minecraftcitiesnetwork.health.database.mapper.SymptomMapper;
import com.minecraftcitiesnetwork.health.database.mapper.TreatmentMapper;
import com.minecraftcitiesnetwork.health.database.mapper.VaccinationRecordMapper;
import com.minecraftcitiesnetwork.health.database.mapper.VaccineMapper;

import java.io.Closeable;

public interface SqlSessionWrapper extends Closeable {

    @NotNull
    SqlSession session();

    @NotNull
    BlockPositionMapper blockPositionMapper();

    @NotNull
    DiseaseMapper diseaseMapper();

    @NotNull
    SymptomMapper symptomMapper();

    @NotNull
    TreatmentMapper treatmentMapper();

    @NotNull
    VaccineMapper vaccineMapper();

    @NotNull
    VaccinationRecordMapper vaccinationRecordMapper();

    @NotNull
    PlayerDiseaseMapper playerDiseaseMapper();

    @NotNull
    PlayerTreatmentMapper playerTreatmentMapper();

    @NotNull
    PlayerBloodstreamMapper playerBloodstreamMapper();

    @Override
    void close();
}
