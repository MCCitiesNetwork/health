package com.minecraftcitiesnetwork.health.database;

import org.jetbrains.annotations.NotNull;
import com.minecraftcitiesnetwork.health.database.mapper.BlockPositionMapper;
import com.minecraftcitiesnetwork.health.database.mapper.ModelIdMapper;
import com.minecraftcitiesnetwork.health.database.mapper.PlayerBloodstreamMapper;
import com.minecraftcitiesnetwork.health.database.mapper.PlayerDiseaseMapper;
import com.minecraftcitiesnetwork.health.database.mapper.PlayerDiseaseSymptomMapper;
import com.minecraftcitiesnetwork.health.database.mapper.PlayerTreatmentMapper;
import com.minecraftcitiesnetwork.health.database.mapper.VaccinationRecordMapper;

import java.io.Closeable;

public interface SqlSessionWrapper extends Closeable {

    @NotNull
    BlockPositionMapper blockPositionMapper();

    @NotNull
    ModelIdMapper diseaseMapper();

    @NotNull
    ModelIdMapper symptomMapper();

    @NotNull
    ModelIdMapper treatmentMapper();

    @NotNull
    ModelIdMapper vaccineMapper();

    @NotNull
    VaccinationRecordMapper vaccinationRecordMapper();

    @NotNull
    PlayerDiseaseMapper playerDiseaseMapper();

    @NotNull
    PlayerDiseaseSymptomMapper playerDiseaseSymptomMapper();

    @NotNull
    PlayerTreatmentMapper playerTreatmentMapper();

    @NotNull
    PlayerBloodstreamMapper playerBloodstreamMapper();

    void commit();

    /** Undoes everything since the last commit and leaves the session usable. */
    void rollback();

    /** Undoes whatever was not committed. */
    @Override
    void close();
}
