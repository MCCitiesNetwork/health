package com.minecraftcitiesnetwork.health.command.util;

import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.JoinConfiguration;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import com.minecraftcitiesnetwork.health.disease.Disease;
import com.minecraftcitiesnetwork.health.disease.Symptom;
import com.minecraftcitiesnetwork.health.disease.Treatment;
import com.minecraftcitiesnetwork.health.disease.Vaccine;
import com.minecraftcitiesnetwork.health.disease.model.DiseaseModelData;
import com.minecraftcitiesnetwork.health.localization.DurationFormatter;
import com.minecraftcitiesnetwork.health.localization.MessageContainer;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import org.jetbrains.annotations.NotNull;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.NumberFormat;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class CommandUtil {

    private static final NumberFormat TEMPERATURE_FORMAT = new DecimalFormat("##.#");

    /**
     * Up to two decimal places, so values under 1% do not render as {@code "0%"}. Pinned to
     * {@link Locale#ROOT} rather than the JVM default so output does not vary by server.
     */
    private static final NumberFormat PERCENT_FORMAT =
            new DecimalFormat("#,##0.##'%'", DecimalFormatSymbols.getInstance(Locale.ROOT));

    private static final NumberFormat INTEGER_FORMAT = NumberFormat.getIntegerInstance(Locale.ROOT);

    private CommandUtil() {

    }

    @NotNull
    static TagResolver bulletTag(@NotNull MessageContainer messageContainer) {
        return Placeholder.component("bullet", messageContainer.messageFor("messages.bullet"));
    }

    /**
     * {@code Your} when the sender is the target, otherwise the target's name in the possessive.
     * Both forms come from {@code messages.subject-self} and {@code messages.subject-other}.
     */
    @NotNull
    public static Component possessiveSubject(@NotNull MessageContainer messageContainer,
                                              @NotNull CommandSender sender,
                                              @NotNull Player target) {
        if (sender instanceof Player senderPlayer && senderPlayer.getUniqueId().equals(target.getUniqueId())) {
            return messageContainer.messageFor("messages.subject-self");
        }
        return messageContainer.template("messages.subject-other",
                Placeholder.component("player", target.name()));
    }

    /** Section header for a readout about a player, with the prefix prepended. */
    @NotNull
    public static Component playerTargetSectionHeader(@NotNull MessageContainer messageContainer,
                                                      @NotNull CommandSender sender,
                                                      @NotNull Player target,
                                                      @NotNull String headerKey) {
        return messageContainer.prefixedTemplate(headerKey,
                bulletTag(messageContainer),
                Placeholder.component("subject", possessiveSubject(messageContainer, sender, target)));
    }

    /** Section title for a {@code /health list}, with the prefix prepended. */
    @NotNull
    public static Component sectionWithPrefix(@NotNull MessageContainer messageContainer,
                                              @NotNull String headerKey) {
        return messageContainer.prefixedTemplate(headerKey, bulletTag(messageContainer));
    }

    /** When {@code PlayerManager.getOnlinePlayer} is null (session not registered yet). Bad/ offline targets fail in Cloud's {@code PlayerParser} first. */
    public static void sendSessionNotReady(@NotNull MessageContainer messageContainer, @NotNull Audience audience) {
        audience.sendMessage(messageContainer.prefixedMessageFor("errors.session-not-ready"));
    }

    public static String doReplacements(String s, Map<String, String> placeholders) {
        String ret = s;
        for (Map.Entry<String, String> entry : placeholders.entrySet()) {
            ret = ret.replace(entry.getKey(), entry.getValue());
        }
        return ret;
    }

    @NotNull
    static Component buildTreatmentDetailBody(@NotNull MessageContainer messageContainer,
                                                      @NotNull Treatment treatment) {
        Set<Disease> curedDiseases = treatment.curedDiseases();
        Component curedDiseasesMsg = curedDiseases.isEmpty()
                ? messageContainer.messageFor("messages.treatment-cures-none")
                : toCommaSeparated(curedDiseases.stream().map(Disease::displayName).toList());
        return messageContainer.template("messages.treatment-info",
                bulletTag(messageContainer),
                Placeholder.component("cured_disease", curedDiseasesMsg));
    }

    @NotNull
    static Component buildDiseaseDetailBody(@NotNull MessageContainer messageContainer,
                                                    @NotNull Disease disease) {
        DiseaseModelData data = disease.data();
        Component description = data.description();
        boolean contagious = disease.isContagious();
        Component contagiousText = messageContainer.messageFor(
                contagious ? "messages.boolean-yes" : "messages.boolean-no");
        // A non-contagious disease has no transmission data, so radius and spread chance are both 0.
        Component transmissionRadius = contagious
                ? messageContainer.template("messages.disease-info-radius",
                        Placeholder.unparsed("blocks", INTEGER_FORMAT.format(disease.getTransmissionRadius())))
                : messageContainer.messageFor("messages.not-applicable");
        Component transmissionChance = contagious
                ? messageContainer.template("messages.disease-info-chance",
                        Placeholder.unparsed("chance", formatPercent(disease.getTransmissionChance())))
                : messageContainer.messageFor("messages.not-applicable");
        Component symptoms = buildDiseaseSymptomsInline(messageContainer, disease.symptoms());
        Component infectionMethod = buildInfectionMethodListMessage(messageContainer, disease);
        return messageContainer.template("messages.disease-info",
                bulletTag(messageContainer),
                Placeholder.component("description", description),
                Placeholder.component("symptoms", symptoms),
                Placeholder.component("disease_contagious", contagiousText),
                Placeholder.unparsed("infection_chance", formatPercent(disease.getInfectionChance())),
                Placeholder.component("transmission_chance", transmissionChance),
                Placeholder.component("transmission_radius", transmissionRadius),
                Placeholder.component("infection_method", infectionMethod));
    }

    @NotNull
    static Component buildSymptomDetailBody(@NotNull MessageContainer messageContainer,
                                                    @NotNull Symptom symptom) {
        Component symptomMessage = symptom.data().symptomMessage();
        return messageContainer.template("messages.symptom-info",
                bulletTag(messageContainer),
                Placeholder.component("message", symptomMessage));
    }

    @NotNull
    static Component buildVaccineDetailBody(@NotNull MessageContainer messageContainer,
                                                    @NotNull Vaccine vaccine) {
        var diseaseNames = vaccine.protectedDiseases().stream().map(Disease::displayName).toList();
        String protectionLength = DurationFormatter.format(messageContainer, vaccine.data().protectionLength());
        Component protectedDiseases = diseaseNames.isEmpty()
                ? messageContainer.messageFor("messages.not-applicable")
                : toCommaSeparated(diseaseNames);
        return messageContainer.template("messages.vaccine-info",
                bulletTag(messageContainer),
                Placeholder.unparsed("protection_length", protectionLength),
                Placeholder.component("protected_diseases", protectedDiseases),
                Placeholder.unparsed("protection_rate", formatPercent(vaccine.data().protectionRatePercent())));
    }

    @NotNull
    public static String formatTemperature(double temp) {
        return TEMPERATURE_FORMAT.format(temp);
    }

    /** Formats a 0–100 percentage for display, keeping up to two decimals. See {@link #PERCENT_FORMAT}. */
    @NotNull
    public static String formatPercent(double percent) {
        return PERCENT_FORMAT.format(percent);
    }

    @NotNull
    public static Component getCureMessage(@NotNull MessageContainer messageContainer,
                                           @NotNull OnlinePlayer onlinePlayer,
                                           @NotNull Collection<Component> cured) {
        Component playerName = onlinePlayer.getPlayer().name();
        if (cured.isEmpty()) {
            return messageContainer.prefixedTemplate("player-cured.none",
                    Placeholder.component("target", playerName));
        }
        Component diseases = CommandUtil.toCommaSeparated(cured);
        return messageContainer.prefixedTemplate("player-cured.success",
                Placeholder.component("target", playerName),
                Placeholder.component("disease", diseases));
    }

    /**
     * Adds a tooltip naming the id and {@code details}, and a click that runs
     * {@code /health info <infoLiteral> <id>}.
     *
     * <p>The tooltip is a {@link HoverEvent} rather than a {@code <hover:show_text:…>} tag, which the first
     * {@code >} inside a rich tooltip would cut short.
     */
    @NotNull
    static Component withInfoTooltip(@NotNull MessageContainer messageContainer, @NotNull Component visible,
                                     @NotNull String infoLiteral, @NotNull String id, @NotNull Component details) {
        Component tooltip = messageContainer.messageFor("messages.bullet")
                .appendSpace()
                .append(messageContainer.template("messages.id-tooltip", Placeholder.unparsed("id", id)))
                .appendNewline()
                .append(details);
        return visible.hoverEvent(HoverEvent.showText(tooltip))
                .clickEvent(ClickEvent.runCommand("/health info " + infoLiteral + " " + id));
    }

    @NotNull
    public static <T> Component buildListMessage(@NotNull MessageContainer messageContainer,
                                                 @NotNull MessageProvider<T> messageProvider,
                                                 @NotNull Collection<T> elements) {
        return Component.join(JoinConfiguration.newlines(), elements.stream()
                .map(element -> messageProvider.buildMessage(messageContainer, element))
                .toList());
    }

    @NotNull
    public static Component toCommaSeparated(@NotNull Collection<? extends Component> components) {
        return Component.join(JoinConfiguration.commas(true), components);
    }

    @NotNull
    public static Component buildPlayerSymptomsMessage(@NotNull MessageContainer messageContainer,
                                                       @NotNull Symptom symptom) {
        Component visible = messageContainer.template("messages.player-symptoms.element",
                bulletTag(messageContainer),
                Placeholder.component("name", symptom.name()),
                Placeholder.component("message", symptom.data().symptomMessage()));
        return ModelView.SYMPTOM.withDetails(messageContainer, visible, symptom);
    }

    @NotNull
    private static Component buildDiseaseSymptomsInline(@NotNull MessageContainer messageContainer,
                                                        @NotNull List<Symptom> symptoms) {
        if (symptoms.isEmpty()) {
            return messageContainer.messageFor("messages.disease-info-symptoms-none");
        }
        return Component.join(JoinConfiguration.separator(Component.text(", ", NamedTextColor.DARK_GRAY)),
                symptoms.stream().map(symptom -> ModelView.SYMPTOM.withDetails(messageContainer,
                        messageContainer.template("messages.disease-symptom-hover-name",
                                Placeholder.component("name", symptom.name())), symptom)).toList());
    }

    @NotNull
    private static Component buildInfectionMethodListMessage(@NotNull MessageContainer messageContainer,
                                                             @NotNull Disease disease) {
        if (disease.infectionCriteria().isEmpty()) {
            return messageContainer.messageFor("messages.not-applicable");
        }
        return buildListMessage(messageContainer, (messages, criteria) ->
                messages.template("messages.infection-method-list.element",
                        Placeholder.component("message", criteria.buildInfectionMessage(messages))),
                disease.infectionCriteria());
    }
}
