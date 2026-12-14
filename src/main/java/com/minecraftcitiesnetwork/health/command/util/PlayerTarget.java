package com.minecraftcitiesnetwork.health.command.util;

import com.minecraftcitiesnetwork.health.localization.MessageContainer;
import com.minecraftcitiesnetwork.health.manager.impl.PlayerManager;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.incendo.cloud.bukkit.parser.PlayerParser;
import org.incendo.cloud.context.CommandContext;
import org.incendo.cloud.parser.flag.CommandFlag;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

/** The optional {@code --player} flag of a command that acts on its sender by default. */
public final class PlayerTarget {

    private final CommandFlag<Player> flag;
    private final PlayerManager playerManager;
    private final MessageContainer messageContainer;

    /** @param permission needed to name a player */
    public PlayerTarget(@NotNull String permission, @NotNull PlayerManager playerManager,
                        @NotNull MessageContainer messageContainer) {
        this.flag = CommandFlag.builder("player")
                .withAliases("p")
                .withComponent(PlayerParser.playerParser())
                .withPermission(permission)
                .build();
        this.playerManager = playerManager;
        this.messageContainer = messageContainer;
    }

    @NotNull
    public CommandFlag<Player> flag() {
        return this.flag;
    }

    /** @return empty once the sender has been told why there is nobody to act on */
    @NotNull
    public Optional<OnlinePlayer> resolve(@NotNull CommandContext<? extends CommandSourceStack> context) {
        CommandSender sender = context.sender().getSender();
        Player target = context.flags().get(this.flag);
        if (target == null && sender instanceof Player player) {
            target = player;
        }
        if (target == null) {
            sender.sendMessage(this.messageContainer.prefixedMessageFor("command.specify-player"));
            return Optional.empty();
        }
        OnlinePlayer onlinePlayer = this.playerManager.getOnlinePlayer(target);
        if (onlinePlayer == null) {
            CommandUtil.sendSessionNotReady(this.messageContainer, this.playerManager, sender, target);
        }
        return Optional.ofNullable(onlinePlayer);
    }
}
