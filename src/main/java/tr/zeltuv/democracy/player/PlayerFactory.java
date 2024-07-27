package tr.zeltuv.democracy.player;

import tr.zeltuv.democracy.database.PlayerData;

import javax.annotation.Nonnull;

public interface PlayerFactory {

    @Nonnull OnlinePlayer createOnlinePlayer(@Nonnull PlayerData playerData);

}
