package com.minecraftcitiesnetwork.health.papi;

import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import com.minecraftcitiesnetwork.health.configuration.PluginConfiguration;
import com.minecraftcitiesnetwork.health.disease.Disease;
import com.minecraftcitiesnetwork.health.disease.Symptom;
import com.minecraftcitiesnetwork.health.disease.Vaccine;
import com.minecraftcitiesnetwork.health.disease.model.action.GlowAction;
import com.minecraftcitiesnetwork.health.localization.MessageContainer;
import com.minecraftcitiesnetwork.health.manager.impl.PlayerManager;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import com.minecraftcitiesnetwork.health.utils.Utils;

import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.logging.Logger;

public class DiseasePlaceholder extends PlaceholderExpansion {

    private final PlayerManager playerManager;
    private final MessageContainer messageContainer;
    private final PluginConfiguration pluginConfiguration;
    private final Logger logger;
    /** Names already logged; placeholders are re-evaluated continuously, so warn once each. */
    private final Set<String> warnedUnknownPlaceholders = ConcurrentHashMap.newKeySet();

    public DiseasePlaceholder(@NotNull PlayerManager playerManager,
                              @NotNull MessageContainer messageContainer,
                              @NotNull PluginConfiguration pluginConfiguration,
                              @NotNull Logger logger) {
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
        return List.of("temp", "temperature", "diseases", "symptoms", "side-effects", "vaccines", "team_colour");
    }

    @NotNull
    public String getAuthor() {
        return "md5sha256, Technofied, zeltuv";
    }

    @NotNull
    public String getVersion() {
        return "1.0";
    }

    /** Without this, {@code /papi reload} drops the expansion until the server restarts. */
    @Override
    public boolean persist() {
        return true;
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
                    // A component needs some text for its colour to be written out.
                    .map(colour -> LegacyComponentSerializer.legacyAmpersand().serialize(Component.text(" ", colour)).trim())
                    .orElse("");
            case "diseases" -> names(onlinePlayer.getDiseases().values(), Disease::name);
            case "symptoms" -> names(onlinePlayer.flattenActiveSymptoms(), Symptom::name);
            case "side-effects" -> names(onlinePlayer.flattenActiveSideEffects(), Symptom::name);
            case "vaccines" -> names(onlinePlayer.getVaccines().values(), Vaccine::name);
            default -> unknownPlaceholder(normalizedParams);
        };
    }

    @NotNull
    private <T> String names(@NotNull Collection<T> models, @NotNull Function<T, Component> name) {
        if (models.isEmpty()) {
            return this.pluginConfiguration.coloredPlaceholderNone();
        }
        return PlainTextComponentSerializer.plainText()
                .serialize(Utils.commaSeparated(models.stream().map(name).toList()));
    }

    /** Renders {@code placeholder.unknown} and logs {@code params} once. */
    @NotNull
    private String unknownPlaceholder(@NotNull String params) {
        if (this.warnedUnknownPlaceholders.add(params)) {
            this.logger.warning(() -> "Unknown placeholder requested: %health_" + params + "%");
        }
        return this.messageContainer.plaintextTemplate("placeholder.unknown",
                Placeholder.unparsed("params", params));
    }

    private static boolean isTeamColourPlaceholder(String params) {
        return params.equals("team_colour") || params.equals("health_team_colour");
    }
}
