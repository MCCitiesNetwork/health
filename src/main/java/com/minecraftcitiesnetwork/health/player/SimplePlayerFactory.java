package com.minecraftcitiesnetwork.health.player;

import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;
import com.minecraftcitiesnetwork.health.database.PlayerData;
import com.minecraftcitiesnetwork.health.localization.MessageContainer;
import com.minecraftcitiesnetwork.health.manager.impl.DiseaseManager;
import com.minecraftcitiesnetwork.health.manager.impl.PlayerManager;

import java.util.Objects;
import java.util.UUID;

public class SimplePlayerFactory implements PlayerFactory {

    private final Plugin plugin;
    private final DiseaseManager diseaseManager;
    private final PlayerManager playerManager;
    private final MessageContainer messageContainer;


    public SimplePlayerFactory(
            @NotNull Plugin plugin,
            @NotNull DiseaseManager diseaseManager,
            @NotNull PlayerManager playerManager,
            @NotNull MessageContainer messageContainer) {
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
        return onlinePlayer;
    }
}
