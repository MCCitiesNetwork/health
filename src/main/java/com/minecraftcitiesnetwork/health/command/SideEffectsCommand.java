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
import com.minecraftcitiesnetwork.health.disease.Symptom;
import com.minecraftcitiesnetwork.health.localization.MessageContainer;
import com.minecraftcitiesnetwork.health.manager.impl.PlayerManager;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;

public class SideEffectsCommand<C extends CommandSourceStack> implements CloudCommand<C> {

    private static final CommandFlag<Player> FLAG_PLAYER = CommandFlag.builder("player")
            .withAliases("p")
            .withComponent(PlayerParser.playerParser())
            .withPermission(Permissions.SIDE_EFFECTS_OTHERS)
            .build();

    private final MessageContainer messageContainer;
    private final PlayerManager playerManager;

    public SideEffectsCommand(@NotNull MessageContainer messageContainer, @NotNull PlayerManager playerManager) {
        this.playerManager = playerManager;
        this.messageContainer = messageContainer;
    }

    @Override
    public Command.Builder<C> configure(Command.Builder<C> builder) {
        return builder.literal("sideeffects")
                .permission(Permissions.SIDE_EFFECTS)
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
        Collection<Symptom> symptoms = onlinePlayer.flattenActiveSideEffects();
        Component symptomsHeader = CommandUtil.playerTargetSectionHeader(this.messageContainer, sender, player,
                "messages.player-side-effects.header");
        Component symptomsList;
        if (symptoms.isEmpty()) {
            symptomsList = this.messageContainer.messageFor("messages.player-side-effects.none");
        } else {
            symptomsList = CommandUtil.buildListMessage(this.messageContainer,
                    CommandUtil::buildPlayerSymptomsMessage,
                    symptoms);
        }
        sender.sendMessage(symptomsHeader.appendNewline().append(symptomsList));
    }
}
