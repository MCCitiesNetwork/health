package com.minecraftcitiesnetwork.health.command;

import com.minecraftcitiesnetwork.health.Permissions;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.kyori.adventure.text.Component;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.incendo.cloud.Command;
import org.incendo.cloud.bukkit.parser.PlayerParser;
import org.incendo.cloud.context.CommandContext;
import org.incendo.cloud.parser.flag.CommandFlag;
import com.minecraftcitiesnetwork.health.command.util.CommandUtil;
import com.minecraftcitiesnetwork.health.command.util.PlayerFlagUtil;
import com.minecraftcitiesnetwork.health.disease.Vaccine;
import com.minecraftcitiesnetwork.health.localization.MessageContainer;
import com.minecraftcitiesnetwork.health.manager.impl.PlayerManager;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;

public class VaccinesCommand<C extends CommandSourceStack> implements CloudCommand<C> {

    private static final CommandFlag<Player> FLAG_PLAYER = CommandFlag.builder("player")
            .withAliases("p")
            .withComponent(PlayerParser.playerParser())
            .withPermission(Permissions.VACCINES_OTHERS)
            .build();

    private final MessageContainer messageContainer;
    private final PlayerManager playerManager;

    public VaccinesCommand(@NotNull MessageContainer messageContainer, @NotNull PlayerManager playerManager) {
        this.messageContainer = messageContainer;
        this.playerManager = playerManager;
    }

    @Override
    public Command.Builder<C> configure(Command.Builder<C> builder) {
        return builder.literal("vaccines")
                .permission(Permissions.VACCINES)
                .flag(FLAG_PLAYER)
                .handler(this::handle);
    }

    private void handle(@NotNull CommandContext<C> context) {
        CommandSender sender = context.sender().getSender();
        Player player = PlayerFlagUtil.getOrParsePlayer(context, sender, FLAG_PLAYER, this.messageContainer);
        OnlinePlayer onlinePlayer = this.playerManager.getOnlinePlayer(player);
        if (onlinePlayer == null) {
            CommandUtil.sendSessionNotReady(this.messageContainer, sender);
            return;
        }
        Collection<Vaccine> vaccines = onlinePlayer.getVaccines().values();
        Component header = CommandUtil.playerTargetSectionHeader(this.messageContainer, sender, player,
                "messages.player-vaccines.header");
        Component vaccineList;
        if (vaccines.isEmpty()) {
            vaccineList = this.messageContainer.messageFor("messages.player-vaccines.none");
        } else {
            vaccineList = CommandUtil.buildListMessage(this.messageContainer, CommandUtil::buildVaccineListEntry, vaccines);
        }
        sender.sendMessage(header.appendNewline().append(vaccineList));
    }
}
