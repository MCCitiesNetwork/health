package tr.zeltuv.democracy.database.sqlite;

import org.apache.ibatis.session.SqlSession;
import org.jetbrains.annotations.NotNull;
import tr.zeltuv.democracy.database.SqlSessionWrapper;
import tr.zeltuv.democracy.database.mapper.BlockPositionMapper;
import tr.zeltuv.democracy.database.mapper.DiseaseMapper;
import tr.zeltuv.democracy.database.mapper.PlayerBloodstreamMapper;
import tr.zeltuv.democracy.database.mapper.PlayerDiseaseMapper;
import tr.zeltuv.democracy.database.mapper.PlayerTreatmentMapper;
import tr.zeltuv.democracy.database.mapper.SymptomMapper;
import tr.zeltuv.democracy.database.mapper.TreatmentMapper;
import tr.zeltuv.democracy.database.mapper.VaccinationRecordMapper;
import tr.zeltuv.democracy.database.mapper.VaccineMapper;
import tr.zeltuv.democracy.database.sqlite.mapper.SqliteBlockPositionMapper;
import tr.zeltuv.democracy.database.sqlite.mapper.SqliteDiseaseMapper;
import tr.zeltuv.democracy.database.sqlite.mapper.SqlitePlayerBloodstreamMapper;
import tr.zeltuv.democracy.database.sqlite.mapper.SqlitePlayerDiseaseMapper;
import tr.zeltuv.democracy.database.sqlite.mapper.SqlitePlayerTreatmentMapper;
import tr.zeltuv.democracy.database.sqlite.mapper.SqliteSymptomMapper;
import tr.zeltuv.democracy.database.sqlite.mapper.SqliteTreatmentMapper;
import tr.zeltuv.democracy.database.sqlite.mapper.SqliteVaccinationRecordMapper;
import tr.zeltuv.democracy.database.sqlite.mapper.SqliteVaccineMapper;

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
