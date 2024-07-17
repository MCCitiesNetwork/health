package tr.zeltuv.democracy.player;

import javax.annotation.Nonnull;

public interface PlayerFactory {

    @Nonnull OnlinePlayer createOnlinePlayer(@Nonnull PlayerData playerData);

}
