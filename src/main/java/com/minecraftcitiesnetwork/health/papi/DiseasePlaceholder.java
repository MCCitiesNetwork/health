package com.minecraftcitiesnetwork.health.papi;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import com.minecraftcitiesnetwork.health.command.util.CommandUtil;
import com.minecraftcitiesnetwork.health.configuration.PluginConfiguration;
import com.minecraftcitiesnetwork.health.disease.Disease;
import com.minecraftcitiesnetwork.health.disease.Symptom;
import com.minecraftcitiesnetwork.health.disease.Vaccine;
import com.minecraftcitiesnetwork.health.disease.model.action.GlowAction;
import com.minecraftcitiesnetwork.health.localization.MessageContainer;
import com.minecraftcitiesnetwork.health.manager.impl.PlayerManager;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import com.minecraftcitiesnetwork.health.utils.Utils;

import javax.annotation.Nonnull;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Logger;

public class DiseasePlaceholder extends PlaceholderExpansion {

    private static final Map<NamedTextColor, String> LEGACY_COLOUR_CODES = Map.ofEntries(
            Map.entry(NamedTextColor.BLACK, "&0"),
            Map.entry(NamedTextColor.DARK_BLUE, "&1"),
            Map.entry(NamedTextColor.DARK_GREEN, "&2"),
            Map.entry(NamedTextColor.DARK_AQUA, "&3"),
            Map.entry(NamedTextColor.DARK_RED, "&4"),
            Map.entry(NamedTextColor.DARK_PURPLE, "&5"),
            Map.entry(NamedTextColor.GOLD, "&6"),
            Map.entry(NamedTextColor.GRAY, "&7"),
            Map.entry(NamedTextColor.DARK_GRAY, "&8"),
            Map.entry(NamedTextColor.BLUE, "&9"),
            Map.entry(NamedTextColor.GREEN, "&a"),
            Map.entry(NamedTextColor.AQUA, "&b"),
            Map.entry(NamedTextColor.RED, "&c"),
            Map.entry(NamedTextColor.LIGHT_PURPLE, "&d"),
            Map.entry(NamedTextColor.YELLOW, "&e"),
            Map.entry(NamedTextColor.WHITE, "&f")
    );

    private final PlayerManager playerManager;
    private final MessageContainer messageContainer;
    private final PluginConfiguration pluginConfiguration;
    private final Logger logger;
    /** Names already logged; placeholders are re-evaluated continuously, so warn once each. */
    private final Set<String> warnedUnknownPlaceholders = ConcurrentHashMap.newKeySet();

    public DiseasePlaceholder(@Nonnull PlayerManager playerManager,
                              @Nonnull MessageContainer messageContainer,
                              @Nonnull PluginConfiguration pluginConfiguration,
                              @Nonnull Logger logger) {
        this.playerManager = playerManager;
        this.messageContainer = messageContainer;
        this.pluginConfiguration = pluginConfiguration;
        this.logger = logger;
    }

    @NotNull
    public String getIdentifier() {
        return "health";
    }

    @Override
    public @NotNull List<String> getPlaceholders() {
        return List.of("temp", "temperature", "diseases", "symptoms", "vaccines", "team_colour");
    }

    @NotNull
    public String getAuthor() {
        return "md5sha256, Technofied, zeltuv";
    }

    @NotNull
    public String getVersion() {
        return "1.0";
    }

    @Override
    @Nullable
    public String onPlaceholderRequest(Player player, @NotNull String params) {
        if (player == null) {
            return null;
        }
        String normalizedParams = params.toLowerCase();
        OnlinePlayer onlinePlayer = this.playerManager.getOnlinePlayer(player);
        if (onlinePlayer == null) {
            if (isTeamColourPlaceholder(normalizedParams)) {
                return "";
            }
            return this.messageContainer.plaintextMessageFor("placeholder.loading");
        }
        return switch (normalizedParams) {
            case "temp", "temperature" -> Utils.format(onlinePlayer.getTemperature());
            case "team_colour", "health_team_colour" -> GlowAction.activeColour(onlinePlayer)
                    .map(DiseasePlaceholder::toLegacyColourCode)
                    .orElse("");
            case "diseases" -> {
                Collection<Disease> diseases = onlinePlayer.getDiseases().values();
                if (diseases.isEmpty()) {
                    yield this.pluginConfiguration.coloredPlaceholderNone();
                }
                var diseaseNames = diseases.stream().map(Disease::displayName).toList();
                yield PlainTextComponentSerializer.plainText().serialize(CommandUtil.toCommaSeparated(diseaseNames));
            }
            case "symptoms" -> {
                Collection<Symptom> symptoms = onlinePlayer.flattenActiveSymptoms();
                if (symptoms.isEmpty()) {
                    yield this.pluginConfiguration.coloredPlaceholderNone();
                }
                var symptomNames = symptoms.stream().map(Symptom::name).toList();
                yield PlainTextComponentSerializer.plainText().serialize(CommandUtil.toCommaSeparated(symptomNames));
            }
            case "side-effects" -> {
                Collection<Symptom> symptoms = onlinePlayer.flattenActiveSideEffects();
                if (symptoms.isEmpty()) {
                    yield this.pluginConfiguration.coloredPlaceholderNone();
                }
                var symptomNames = symptoms.stream().map(Symptom::name).toList();
                yield PlainTextComponentSerializer.plainText().serialize(CommandUtil.toCommaSeparated(symptomNames));
            }
            case "vaccines" -> {
                Collection<Vaccine> vaccines = onlinePlayer.getVaccines().values();
                if (vaccines.isEmpty()) {
                    yield this.pluginConfiguration.coloredPlaceholderNone();
                }
                var vaccineNames = vaccines.stream().map(Vaccine::name).toList();
                yield PlainTextComponentSerializer.plainText().serialize(CommandUtil.toCommaSeparated(vaccineNames));
            }
            default -> unknownPlaceholder(normalizedParams);
        };
    }

    /** Renders {@code placeholder.unknown} and logs {@code params} once. */
    @Nonnull
    private String unknownPlaceholder(@Nonnull String params) {
        if (this.warnedUnknownPlaceholders.add(params)) {
            this.logger.warning(() -> "Unknown placeholder requested: %health_" + params + "%");
        }
        return this.messageContainer.plaintextTemplate("placeholder.unknown",
                Placeholder.unparsed("params", params));
    }

    private static boolean isTeamColourPlaceholder(String params) {
        return params.equals("team_colour") || params.equals("health_team_colour");
    }

    @Nonnull
    private static String toLegacyColourCode(@Nonnull NamedTextColor colour) {
        String legacyCode = LEGACY_COLOUR_CODES.get(colour);
        return legacyCode == null ? "" : legacyCode;
    }
}

