package com.minecraftcitiesnetwork.health.command;

import com.minecraftcitiesnetwork.health.Permissions;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.incendo.cloud.Command;
import org.incendo.cloud.bukkit.parser.PlayerParser;
import org.incendo.cloud.context.CommandContext;
import org.incendo.cloud.key.CloudKey;
import org.incendo.cloud.parser.flag.CommandFlag;
import com.minecraftcitiesnetwork.health.command.util.CommandUtil;
import com.minecraftcitiesnetwork.health.command.util.RegistryParser;
import com.minecraftcitiesnetwork.health.disease.Disease;
import com.minecraftcitiesnetwork.health.localization.MessageContainer;
import com.minecraftcitiesnetwork.health.manager.impl.PlayerManager;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import com.minecraftcitiesnetwork.health.utils.registry.GameModelRegistry;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class TreatCommand implements CloudCommand {

    private static final CloudKey<Player> KEY_PLAYER = CloudKey.of("player", Player.class);
    private static final CommandFlag<Void> FLAG_SIDE_EFFECTS = CommandFlag.builder("sideeffects")
            .build();

    private final CommandFlag<Disease> diseaseFlag;
    private final PlayerManager playerManager;
    private final MessageContainer messageContainer;

    public TreatCommand(
            @NotNull PlayerManager playerManager,
            @NotNull GameModelRegistry<Disease> diseaseRegistry,
            @NotNull MessageContainer messageContainer
    ) {
        this.playerManager = playerManager;
        this.messageContainer = messageContainer;
        this.diseaseFlag = CommandFlag.<CommandSourceStack>builder("disease")
                .withAliases("d")
                .asRepeatable()
                .withComponent(RegistryParser.registryParser(Disease.class, diseaseRegistry, messageContainer))
                .build();
    }

    @Override
    public Command.Builder<CommandSourceStack> configure(Command.Builder<CommandSourceStack> builder) {
        return builder.literal("treat")
                .permission(Permissions.TREAT)
                .required(KEY_PLAYER, PlayerParser.playerParser())
                .flag(this.diseaseFlag)
                .flag(FLAG_SIDE_EFFECTS)
                .handler(this::handle);
    }

    /** The target decides: {@code treat} covers yourself, anyone else needs {@code treat.others}. */
    static boolean mayTreat(@NotNull CommandSender sender, @NotNull Player target) {
        return sender.equals(target) || sender.hasPermission(Permissions.TREAT_OTHERS);
    }

    private void handle(@NotNull CommandContext<CommandSourceStack> context) {
        Player target = context.get(KEY_PLAYER);
        CommandSender sender = context.sender().getSender();
        if (!mayTreat(sender, target)) {
            sender.sendMessage(this.messageContainer.prefixedMessageFor("command.treat.others-denied"));
            return;
        }
        OnlinePlayer onlinePlayer = this.playerManager.getOnlinePlayer(target);
        if (onlinePlayer == null) {
            CommandUtil.sendSessionNotReady(this.messageContainer, this.playerManager, sender, target);
            return;
        }
        if (context.flags().isPresent(FLAG_SIDE_EFFECTS)) {
            String key = onlinePlayer.flattenActiveSideEffects().isEmpty()
                    ? "player-cured.side-effects-none"
                    : "player-cured.side-effects";
            Component finalMessage = this.messageContainer.prefixedTemplate(key,
                    Placeholder.component("target", onlinePlayer.getPlayer().name()));
            onlinePlayer.removeAllTreatments();
            sender.sendMessage(finalMessage);
            return;
        }
        List<Disease> cured;
        if (context.flags().contains(this.diseaseFlag)) {
            cured = context.flags().getAll(this.diseaseFlag).stream().filter(onlinePlayer::removeDisease).toList();
        } else {
            cured = onlinePlayer.getDiseases();
            onlinePlayer.removeAllDiseases();
        }
        sender.sendMessage(CommandUtil.getCureMessage(this.messageContainer, onlinePlayer,
                cured.stream().map(Disease::name).toList()));
        if (!sender.equals(target)) {
            cured.forEach(disease -> target.sendMessage(disease.data().cureMessage()));
        }
    }
}
