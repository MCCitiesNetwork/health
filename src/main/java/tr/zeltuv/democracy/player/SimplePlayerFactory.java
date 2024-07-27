package tr.zeltuv.democracy.player;

import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;
import tr.zeltuv.democracy.database.PlayerData;
import tr.zeltuv.democracy.disease.infection.DamageInfectionCriteria;
import tr.zeltuv.democracy.localization.MessageContainer;
import tr.zeltuv.democracy.manager.impl.DiseaseManager;
import tr.zeltuv.democracy.manager.impl.PlayerManager;
import tr.zeltuv.democracy.utils.DamageCache;
import tr.zeltuv.democracy.utils.store.KeyValueStore;

import javax.annotation.Nonnull;
import java.util.Objects;
import java.util.UUID;

public class SimplePlayerFactory implements PlayerFactory {

    private final Plugin plugin;
    private final DiseaseManager diseaseManager;
    private final PlayerManager playerManager;
    private final MessageContainer messageContainer;


    public SimplePlayerFactory(
            @Nonnull Plugin plugin,
            @Nonnull DiseaseManager diseaseManager,
            @Nonnull PlayerManager playerManager,
            @Nonnull MessageContainer messageContainer) {
        this.plugin = Objects.requireNonNull(plugin);
        this.diseaseManager = Objects.requireNonNull(diseaseManager);
        this.playerManager = Objects.requireNonNull(playerManager);
        this.messageContainer = Objects.requireNonNull(messageContainer);
    }

    @NotNull
    @Override
    public OnlinePlayer createOnlinePlayer(@NotNull PlayerData playerData) {
        UUID playerUuid = playerData.uuid();
        Player player = this.plugin.getServer().getPlayer(playerUuid);
        if (player == null) {
            throw new IllegalArgumentException("Player is not online: " + playerUuid);
        }
        OnlinePlayer onlinePlayer = new OnlinePlayer(
                this.plugin,
                this.diseaseManager,
                this.playerManager,
                this.messageContainer,
                player,
                playerData
        );
        initPlayer(onlinePlayer);
        return onlinePlayer;
    }

    private void initPlayer(@Nonnull OnlinePlayer onlinePlayer) {
        KeyValueStore keyValueStore = onlinePlayer.keyValueStore();
        // Initialize damage cache on join
        keyValueStore.value(DamageInfectionCriteria.KEY_DAMAGE_CACHE, new DamageCache());
    }
}
