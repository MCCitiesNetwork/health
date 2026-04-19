package tr.zeltuv.democracy.database.mapper;

import org.apache.ibatis.annotations.Param;
import org.jetbrains.annotations.NotNull;
import tr.zeltuv.democracy.database.entity.PlayerDiseaseRow;

import java.util.List;
import java.util.UUID;

public interface PlayerDiseaseMapper {

    @NotNull
    List<PlayerDiseaseRow> selectByPlayer(@Param("playerUuid") @NotNull UUID playerUuid);

    void insert(@NotNull PlayerDiseaseRow row);

    void deleteByPlayer(@Param("playerUuid") @NotNull UUID playerUuid);
}
