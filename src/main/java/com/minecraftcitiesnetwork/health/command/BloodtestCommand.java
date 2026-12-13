package com.minecraftcitiesnetwork.health.command;

import com.minecraftcitiesnetwork.health.Permissions;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.incendo.cloud.Command;
import org.incendo.cloud.bukkit.parser.PlayerParser;
import org.incendo.cloud.context.CommandContext;
import org.incendo.cloud.parser.flag.CommandFlag;
import com.minecraftcitiesnetwork.health.bloodstream.Bloodstream;
import com.minecraftcitiesnetwork.health.command.util.CommandUtil;
import com.minecraftcitiesnetwork.health.command.util.PlayerFlagUtil;
import com.minecraftcitiesnetwork.health.configuration.DiseaseSettings;
import com.minecraftcitiesnetwork.health.configuration.PluginConfiguration;
import com.minecraftcitiesnetwork.health.disease.Treatment;
import com.minecraftcitiesnetwork.health.localization.MessageContainer;
import com.minecraftcitiesnetwork.health.manager.impl.PlayerManager;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import com.minecraftcitiesnetwork.health.utils.registry.GameModelRegistry;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class BloodtestCommand<C extends CommandSourceStack> implements CloudCommand<C> {

    private static final CommandFlag<Player> FLAG_PLAYER = CommandFlag.builder("player")
            .withAliases("p")
            .withComponent(PlayerParser.playerParser())
            .withPermission(Permissions.BLOOD_TEST_OTHERS)
            .build();

    private final MessageContainer messageContainer;
    private final PlayerManager playerManager;
    private final GameModelRegistry<Treatment> treatmentRegistry;
    private final PluginConfiguration pluginConfiguration;

    public BloodtestCommand(
            @NotNull MessageContainer messageContainer,
            @NotNull PlayerManager playerManager,
            @NotNull GameModelRegistry<Treatment> treatmentRegistry,
            @NotNull PluginConfiguration pluginConfiguration
    ) {
        this.messageContainer = messageContainer;
        this.playerManager = playerManager;
        this.treatmentRegistry = treatmentRegistry;
        this.pluginConfiguration = pluginConfiguration;
    }

    @Override
    public Command.Builder<C> configure(Command.Builder<C> builder) {
        return builder.literal("bloodtest")
                .permission(Permissions.BLOOD_TEST)
                .flag(FLAG_PLAYER)
                .handler(this::handle);
    }

    private void handle(@NotNull CommandContext<C> context) {
        CommandSender sender = context.sender().getSender();
        Player target = PlayerFlagUtil.getOrParsePlayer(context, sender, FLAG_PLAYER, this.messageContainer);
        OnlinePlayer onlinePlayer = this.playerManager.getOnlinePlayer(target);
        if (onlinePlayer == null) {
            CommandUtil.sendSessionNotReady(this.messageContainer, sender);
            return;
        }
        Component header = CommandUtil.playerTargetSectionHeader(this.messageContainer, sender, target,
                "messages.player-bloodtest.header");
        Map<String, Integer> bloodstream = onlinePlayer.getPlayerData().bloodstream();
        Component body = bloodstream.isEmpty()
                ? this.messageContainer.messageFor("messages.player-bloodtest.none")
                : buildBody(bloodstream);
        sender.sendMessage(header.appendNewline().append(body));
    }

    @NotNull
    private Component buildBody(@NotNull Map<String, Integer> bloodstream) {
        DiseaseSettings settings = this.pluginConfiguration.root().disease();
        double divisor = settings.bloodTestDisplayDivisor();
        List<Map.Entry<String, Integer>> entries = new ArrayList<>(bloodstream.entrySet());
        entries.sort(Comparator.comparing(Map.Entry::getKey));
        TextComponent.Builder builder = Component.text();
        for (int i = 0; i < entries.size(); i++) {
            Map.Entry<String, Integer> entry = entries.get(i);
            builder.append(buildLine(entry.getKey(), entry.getValue(), divisor));
            if (i < entries.size() - 1) {
                builder.appendNewline();
            }
        }
        return builder.build();
    }

    @NotNull
    private Component buildLine(@NotNull String treatmentId, int internalAmount, double divisor) {
        Optional<Treatment> treatment = this.treatmentRegistry.getFor(treatmentId);
        Component displayName = treatment.map(Treatment::displayName).orElse(Component.text(treatmentId));
        String readout = Bloodstream.formatDisplayValue(Bloodstream.displayValue(internalAmount, divisor));
        return this.messageContainer.template("messages.player-bloodtest.element",
                Placeholder.component("bullet", this.messageContainer.messageFor("messages.bullet")),
                Placeholder.component("name", displayName),
                Placeholder.unparsed("internal", Integer.toString(internalAmount)),
                Placeholder.unparsed("blood", readout));
    }
}
