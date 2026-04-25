package com.minecraftcitiesnetwork.health.papi;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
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
import com.minecraftcitiesnetwork.health.localization.MessageContainer;
import com.minecraftcitiesnetwork.health.manager.impl.PlayerManager;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import com.minecraftcitiesnetwork.health.utils.Utils;

import javax.annotation.Nonnull;
import java.util.Collection;
import java.util.List;

public class DiseasePlaceholder extends PlaceholderExpansion {

    private final PlayerManager playerManager;
    private final MessageContainer messageContainer;
    private final PluginConfiguration pluginConfiguration;

    public DiseasePlaceholder(@Nonnull PlayerManager playerManager,
                              @Nonnull MessageContainer messageContainer,
                              @Nonnull PluginConfiguration pluginConfiguration) {
        this.playerManager = playerManager;
        this.messageContainer = messageContainer;
        this.pluginConfiguration = pluginConfiguration;
    }

    @NotNull
    public String getIdentifier() {
        return "health";
    }

    @Override
    public @NotNull List<String> getPlaceholders() {
        return List.of("temp", "temperature", "diseases", "symptoms", "vaccines");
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
        OnlinePlayer onlinePlayer = this.playerManager.getOnlinePlayer(player);
        if (onlinePlayer == null) {
            return PlainTextComponentSerializer.plainText()
                    .serialize(this.messageContainer.messageFor("placeholder.loading"));
        }
        return switch (params.toLowerCase()) {
            case "temp", "temperature" -> Utils.format(onlinePlayer.getTemperature());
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
            default -> PlainTextComponentSerializer.plainText()
                    .serialize(this.messageContainer.template("placeholder.unknown",
                            Placeholder.unparsed("params", params.toLowerCase())));
        };
    }
}

