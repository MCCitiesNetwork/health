package com.minecraftcitiesnetwork.health.command;

import com.minecraftcitiesnetwork.health.Permissions;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.incendo.cloud.Command;
import org.incendo.cloud.context.CommandContext;
import org.incendo.cloud.key.CloudKey;
import org.jetbrains.annotations.NotNull;
import com.minecraftcitiesnetwork.health.command.util.PlayerTarget;
import com.minecraftcitiesnetwork.health.command.util.RegistryParser;
import com.minecraftcitiesnetwork.health.localization.MessageContainer;
import com.minecraftcitiesnetwork.health.disease.Disease;
import com.minecraftcitiesnetwork.health.manager.impl.PlayerManager;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import com.minecraftcitiesnetwork.health.utils.registry.GameModelRegistry;


public class GiveDiseaseCommand implements CloudCommand {

    private static final CloudKey<Disease> DISEASE_KEY = CloudKey.of("disease", Disease.class);

    private final GameModelRegistry<Disease> diseaseRegistry;
    private final PlayerTarget target;
    private final MessageContainer messageContainer;

    public GiveDiseaseCommand(
            @NotNull GameModelRegistry<Disease> diseaseRegistry,
            @NotNull PlayerManager playerManager,
            @NotNull MessageContainer messageContainer
    ) {
        this.diseaseRegistry = diseaseRegistry;
        this.target = new PlayerTarget(Permissions.GIVE_DISEASE_OTHERS, playerManager, messageContainer);
        this.messageContainer = messageContainer;
    }

    @Override
    public @NotNull Command.Builder<CommandSourceStack> configure(@NotNull Command.Builder<CommandSourceStack> builder) {
        return builder.literal("give")
                .literal("disease")
                .permission(Permissions.GIVE_DISEASE)
                .required(DISEASE_KEY, RegistryParser.registryParser(Disease.class, this.diseaseRegistry,
                        this.messageContainer))
                .flag(this.target.flag())
                .handler(context -> this.target.resolve(context).ifPresent(player -> give(context, player)));
    }

    private void give(@NotNull CommandContext<CommandSourceStack> context, @NotNull OnlinePlayer onlinePlayer) {
        Disease disease = context.get(DISEASE_KEY);
        String key;
        if (onlinePlayer.addDisease(disease)) {
            key = "admin.give-disease.success";
        } else if (onlinePlayer.isInfected(disease)) {
            key = "admin.give-disease.already-infected";
        } else {
            key = "admin.give-disease.immune";
        }
        context.sender().getSender().sendMessage(this.messageContainer.prefixedTemplate(key,
                Placeholder.component("disease", disease.name()),
                Placeholder.component("target", onlinePlayer.getPlayer().name())));
    }
}
