/*
 * Decompiled with CFR 0.152.
 *
 * Could not load the following classes:
 *  me.clip.placeholderapi.expansion.PlaceholderExpansion
 *  org.bukkit.entity.Player
 *  org.jetbrains.annotations.NotNull
 *  org.jetbrains.annotations.Nullable
 */
package tr.zeltuv.democracy.papi;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import tr.zeltuv.democracy.command.util.CommandUtil;
import tr.zeltuv.democracy.configuration.Configuration;
import tr.zeltuv.democracy.disease.Disease;
import tr.zeltuv.democracy.disease.Symptom;
import tr.zeltuv.democracy.disease.Vaccine;
import tr.zeltuv.democracy.manager.impl.PlayerManager;
import tr.zeltuv.democracy.player.OnlinePlayer;
import tr.zeltuv.democracy.utils.Utils;

import javax.annotation.Nonnull;
import java.util.Collection;
import java.util.List;

public class DiseasePlaceholder extends PlaceholderExpansion {

    private final PlayerManager playerManager;

    public DiseasePlaceholder(@Nonnull PlayerManager playerManager) {
        this.playerManager = playerManager;
    }

    @NotNull
    public String getIdentifier() {
        return "DemocracyHealth";
    }

    @Override
    public @NotNull List<String> getPlaceholders() {
        return List.of("temp", "temperature", "diseases", "symptoms", "vaccines");
    }

    @NotNull
    public String getAuthor() {
        return "Zeltuv";
    }

    @NotNull
    public String getVersion() {
        return "3.0";
    }

    @Override
    @Nullable
    public String onPlaceholderRequest(Player player, @NotNull String params) {
        if (player == null) {
            return null;
        }
        OnlinePlayer onlinePlayer = this.playerManager.getOnlinePlayer(player);
        if (onlinePlayer == null) {
            return "Loading ...";
        }
        return switch (params.toLowerCase()) {
            case "temp", "temperature" -> Utils.format(onlinePlayer.getTemperature());
            case "diseases" -> {
                Collection<Disease> diseases = onlinePlayer.getDiseases().values();
                if (diseases.isEmpty()) {
                    yield Configuration.CONFIGURATION.getString("placeholder-none", true);
                }
                var diseaseNames = diseases.stream().map(Disease::displayName).toList();
                yield LegacyComponentSerializer.legacySection().serialize(CommandUtil.toCommaSeparated(diseaseNames));
            }
            case "symptoms" -> {
                Collection<Symptom> symptoms = onlinePlayer.flattenActiveSymptoms();
                if (symptoms.isEmpty()) {
                    yield Configuration.CONFIGURATION.getString("placeholder-none", true);
                }
                var symptomNames = symptoms.stream().map(Symptom::name).toList();
                yield LegacyComponentSerializer.legacySection().serialize(CommandUtil.toCommaSeparated(symptomNames));
            }
            case "vaccines" -> {
                Collection<Vaccine> vaccines = onlinePlayer.getVaccines().values();
                if (vaccines.isEmpty()) {
                    yield Configuration.CONFIGURATION.getString("placeholder-none", true);
                }
                var vaccineNames = vaccines.stream().map(Vaccine::name).toList();
                yield LegacyComponentSerializer.legacySection().serialize(CommandUtil.toCommaSeparated(vaccineNames));
            }
            default -> "Unknown placeholder: " + params.toLowerCase();
        };
    }
}

