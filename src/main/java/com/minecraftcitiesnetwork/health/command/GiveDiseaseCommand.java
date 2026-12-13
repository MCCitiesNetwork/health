package com.minecraftcitiesnetwork.health.command;

import com.minecraftcitiesnetwork.health.Permissions;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.incendo.cloud.Command;
import org.incendo.cloud.bukkit.parser.PlayerParser;
import org.incendo.cloud.context.CommandContext;
import org.incendo.cloud.key.CloudKey;
import org.incendo.cloud.parser.flag.CommandFlag;
import org.jetbrains.annotations.NotNull;
import com.minecraftcitiesnetwork.health.command.util.CommandUtil;
import com.minecraftcitiesnetwork.health.command.util.PlayerFlagUtil;
import com.minecraftcitiesnetwork.health.command.util.RegistryParser;
import com.minecraftcitiesnetwork.health.localization.MessageContainer;
import com.minecraftcitiesnetwork.health.disease.Disease;
import com.minecraftcitiesnetwork.health.manager.impl.PlayerManager;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import com.minecraftcitiesnetwork.health.utils.registry.GameModelRegistry;


public class GiveDiseaseCommand implements CloudCommand<CommandSourceStack> {

    private static final CloudKey<Disease> DISEASE_KEY = CloudKey.of("disease", Disease.class);
    private static final CommandFlag<Player> PLAYER_FLAG = CommandFlag.builder("player")
            .withAliases("p")
            .withComponent(PlayerParser.playerParser())
            .withPermission(Permissions.GIVE_DISEASE_OTHERS)
            .build();

    private final GameModelRegistry<Disease> diseaseRegistry;
    private final PlayerManager playerManager;
    private final MessageContainer messageContainer;

    public GiveDiseaseCommand(
            @NotNull GameModelRegistry<Disease> diseaseRegistry,
            @NotNull PlayerManager playerManager,
            @NotNull MessageContainer messageContainer
    ) {
        this.diseaseRegistry = diseaseRegistry;
        this.playerManager = playerManager;
        this.messageContainer = messageContainer;
    }

    @Override
    public @NotNull Command.Builder<CommandSourceStack> configure(@NotNull Command.Builder<CommandSourceStack> builder) {
        return builder.literal("give")
                .literal("disease")
                .permission(Permissions.GIVE_DISEASE)
                .required(DISEASE_KEY, RegistryParser.registryParser(Disease.class, this.diseaseRegistry))
                .flag(PLAYER_FLAG)
                .handler(this::handle);
    }

    private void handle(CommandContext<CommandSourceStack> context) {
        Disease disease = context.get(DISEASE_KEY);
        CommandSender sender = context.sender().getSender();
        Player player = PlayerFlagUtil.getOrParsePlayer(context, sender, PLAYER_FLAG, this.messageContainer);
        OnlinePlayer onlinePlayer = this.playerManager.getOnlinePlayer(player);
        if (onlinePlayer == null) {
            CommandUtil.sendSessionNotReady(this.messageContainer, sender);
            return;
        }
        if (!onlinePlayer.addDisease(disease)) {
            String reasonKey = onlinePlayer.isInfected(disease)
                    ? "admin.give-disease.already-infected"
                    : "admin.give-disease.immune";
            sender.sendMessage(this.messageContainer.prefixedTemplate(reasonKey,
                    Placeholder.component("disease", disease.displayName()),
                    Placeholder.component("target", player.name())));
            return;
        }
        sender.sendMessage(this.messageContainer.prefixedTemplate("admin.give-disease.success",
                Placeholder.component("disease", disease.displayName()),
                Placeholder.component("target", player.name())));
    }
}
