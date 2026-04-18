package tr.zeltuv.democracy.papi;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import tr.zeltuv.democracy.command.util.CommandUtil;
import tr.zeltuv.democracy.configuration.PluginConfiguration;
import tr.zeltuv.democracy.disease.Disease;
import tr.zeltuv.democracy.disease.Symptom;
import tr.zeltuv.democracy.disease.Vaccine;
import tr.zeltuv.democracy.localization.MessageContainer;
import tr.zeltuv.democracy.manager.impl.PlayerManager;
import tr.zeltuv.democracy.player.OnlinePlayer;
import tr.zeltuv.democracy.utils.Utils;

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
        return "DemocracyHealth";
    }

    @Override
    public @NotNull List<String> getPlaceholders() {
        return List.of("temp", "temperature", "diseases", "symptoms", "vaccines");
    }

    @NotNull
    public String getAuthor() {
        return "md5sha256";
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
                    yield this.pluginConfiguration.getString("placeholders.none", true);
                }
                var diseaseNames = diseases.stream().map(Disease::displayName).toList();
                yield PlainTextComponentSerializer.plainText().serialize(CommandUtil.toCommaSeparated(diseaseNames));
            }
            case "symptoms" -> {
                Collection<Symptom> symptoms = onlinePlayer.flattenActiveSymptoms();
                if (symptoms.isEmpty()) {
                    yield this.pluginConfiguration.getString("placeholders.none", true);
                }
                var symptomNames = symptoms.stream().map(Symptom::name).toList();
                yield PlainTextComponentSerializer.plainText().serialize(CommandUtil.toCommaSeparated(symptomNames));
            }
            case "side-effects" -> {
                Collection<Symptom> symptoms = onlinePlayer.flattenActiveSideEffects();
                if (symptoms.isEmpty()) {
                    yield this.pluginConfiguration.getString("placeholders.none", true);
                }
                var symptomNames = symptoms.stream().map(Symptom::name).toList();
                yield PlainTextComponentSerializer.plainText().serialize(CommandUtil.toCommaSeparated(symptomNames));
            }
            case "vaccines" -> {
                Collection<Vaccine> vaccines = onlinePlayer.getVaccines().values();
                if (vaccines.isEmpty()) {
                    yield this.pluginConfiguration.getString("placeholders.none", true);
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

