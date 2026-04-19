package tr.zeltuv.democracy.database.mapper;

import org.apache.ibatis.annotations.Param;
import org.jetbrains.annotations.NotNull;
import tr.zeltuv.democracy.database.entity.PlayerBloodstreamRow;

import java.util.List;
import java.util.UUID;

public interface PlayerBloodstreamMapper {

    @NotNull
    List<PlayerBloodstreamRow> selectByPlayer(@Param("playerUuid") @NotNull UUID playerUuid);

    void insert(@NotNull PlayerBloodstreamRow row);

    void deleteByPlayer(@Param("playerUuid") @NotNull UUID playerUuid);
}
