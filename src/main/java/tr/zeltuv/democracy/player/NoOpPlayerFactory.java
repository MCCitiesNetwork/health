package tr.zeltuv.democracy.player;

import org.jetbrains.annotations.NotNull;

public class NoOpPlayerFactory implements PlayerFactory {

    @NotNull
    @Override
    public OnlinePlayer createOnlinePlayer(@NotNull PlayerData playerData) {
        throw new UnsupportedOperationException("Not implemented");
    }
}
