package tr.zeltuv.democracy.database;

import org.apache.ibatis.session.SqlSession;
import org.jetbrains.annotations.NotNull;
import tr.zeltuv.democracy.database.mapper.BlockPositionMapper;
import tr.zeltuv.democracy.database.mapper.DiseaseMapper;
import tr.zeltuv.democracy.database.mapper.PlayerBloodstreamMapper;
import tr.zeltuv.democracy.database.mapper.PlayerDiseaseMapper;
import tr.zeltuv.democracy.database.mapper.PlayerTreatmentMapper;
import tr.zeltuv.democracy.database.mapper.SymptomMapper;
import tr.zeltuv.democracy.database.mapper.TreatmentMapper;
import tr.zeltuv.democracy.database.mapper.VaccinationRecordMapper;
import tr.zeltuv.democracy.database.mapper.VaccineMapper;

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
