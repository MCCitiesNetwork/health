package tr.zeltuv.democracy.database.mapper;

import org.apache.ibatis.annotations.Param;
import org.jetbrains.annotations.NotNull;
import tr.zeltuv.democracy.database.entity.VaccinationRecordRow;

import java.util.List;
import java.util.UUID;

public interface VaccinationRecordMapper {

    @NotNull
    List<VaccinationRecordRow> selectByPlayer(@Param("playerUuid") @NotNull UUID playerUuid);

    void insert(@NotNull VaccinationRecordRow row);

    void deleteByPlayer(@Param("playerUuid") @NotNull UUID playerUuid);
}
