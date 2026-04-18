package tr.zeltuv.democracy.command;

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
import org.jetbrains.annotations.NotNull;
import tr.zeltuv.democracy.command.util.CommandUtil;
import tr.zeltuv.democracy.command.util.PlayerFlagUtil;
import tr.zeltuv.democracy.command.util.RegistryParser;
import tr.zeltuv.democracy.localization.MessageContainer;
import tr.zeltuv.democracy.disease.Disease;
import tr.zeltuv.democracy.manager.impl.PlayerManager;
import tr.zeltuv.democracy.player.OnlinePlayer;
import tr.zeltuv.democracy.utils.registry.GameModelRegistry;

import javax.annotation.Nonnull;

public class GiveDiseaseCommand implements CloudCommand<CommandSourceStack> {

    private static final CloudKey<Disease> DISEASE_KEY = CloudKey.of("disease", Disease.class);
    private static final CommandFlag<Player> PLAYER_FLAG = CommandFlag.builder("player")
            .withAliases("p")
            .withComponent(PlayerParser.playerParser())
            .withPermission("democracyhealth.admin.givedisease.others")
            .build();

    private final GameModelRegistry<Disease> diseaseRegistry;
    private final PlayerManager playerManager;
    private final MessageContainer messageContainer;

    public GiveDiseaseCommand(
            @Nonnull GameModelRegistry<Disease> diseaseRegistry,
            @Nonnull PlayerManager playerManager,
            @Nonnull MessageContainer messageContainer
    ) {
        this.diseaseRegistry = diseaseRegistry;
        this.playerManager = playerManager;
        this.messageContainer = messageContainer;
    }

    @Override
    public @NotNull Command.Builder<CommandSourceStack> configure(@NotNull Command.Builder<CommandSourceStack> builder) {
        return builder.literal("give")
                .literal("disease")
                .permission("democracyhealth.admin.givedisease")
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
        onlinePlayer.addDisease(disease);
        sender.sendMessage(this.messageContainer.prefixedTemplate("admin.give-disease.success",
                Placeholder.component("disease", disease.displayName()),
                Placeholder.component("target", Component.text(player.getName()))));
    }
}
