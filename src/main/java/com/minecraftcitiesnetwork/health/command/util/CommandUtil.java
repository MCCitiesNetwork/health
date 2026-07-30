package com.minecraftcitiesnetwork.health.command.util;

import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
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
import com.minecraftcitiesnetwork.health.disease.infection.InfectionCriteria;
import com.minecraftcitiesnetwork.health.disease.model.DiseaseModelData;
import com.minecraftcitiesnetwork.health.localization.DurationFormatter;
import com.minecraftcitiesnetwork.health.localization.MessageContainer;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;

import javax.annotation.Nonnull;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.NumberFormat;
import java.util.Collection;
import java.util.Iterator;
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

    /**
     * List row: visible line from MiniMessage ({@code <name>} etc.); tooltip via {@link HoverEvent} so rich tooltips
     * (gradients, nested tags) are not embedded inside {@code <hover:show_text:…>}, which would break parsing — the
     * first {@code >} in a serialized tooltip would truncate {@code show_text}.
     * Click runs {@code /health info <infoLiteral> <id>} (same as {@link com.minecraftcitiesnetwork.health.command.InfoGameModelCommand}).
     */
    @Nonnull
    private static Component listRowWithHoverTooltip(@Nonnull MessageContainer messageContainer,
                                                     @Nonnull String rowTemplateKey,
                                                     @Nonnull String id,
                                                     @Nonnull Component detailBody,
                                                     @Nonnull Component namePart,
                                                     @Nonnull String infoLiteral) {
        Component tooltip = hoverWithIdAndDetail(messageContainer, id, detailBody);
        Component visible = messageContainer.template(rowTemplateKey,
                bulletTag(messageContainer),
                Placeholder.component("name", namePart));
        return visible.hoverEvent(HoverEvent.showText(tooltip))
                .clickEvent(runHealthInfoCommand(infoLiteral, id));
    }

    @Nonnull
    private static ClickEvent runHealthInfoCommand(@Nonnull String infoLiteral, @Nonnull String id) {
        return ClickEvent.runCommand("/health info " + infoLiteral + " " + id);
    }

    @Nonnull
    private static TagResolver bulletTag(@Nonnull MessageContainer messageContainer) {
        return Placeholder.component("bullet", messageContainer.messageFor("messages.bullet"));
    }

    /**
     * {@code Your} when the sender is the target, otherwise the target's name in the possessive.
     * Both forms come from {@code messages.subject-self} and {@code messages.subject-other}.
     */
    @Nonnull
    public static Component possessiveSubject(@Nonnull MessageContainer messageContainer,
                                              @Nonnull CommandSender sender,
                                              @Nonnull Player target) {
        if (sender instanceof Player senderPlayer && senderPlayer.getUniqueId().equals(target.getUniqueId())) {
            return messageContainer.messageFor("messages.subject-self");
        }
        return messageContainer.template("messages.subject-other",
                Placeholder.component("player", target.name()));
    }

    /** Section header for a readout about a player, with the prefix prepended. */
    @Nonnull
    public static Component playerTargetSectionHeader(@Nonnull MessageContainer messageContainer,
                                                      @Nonnull CommandSender sender,
                                                      @Nonnull Player target,
                                                      @Nonnull String headerKey) {
        return messageContainer.prefixedTemplate(headerKey,
                bulletTag(messageContainer),
                Placeholder.component("subject", possessiveSubject(messageContainer, sender, target)));
    }

    /** Section title for a {@code /health list}, with the prefix prepended. */
    @Nonnull
    public static Component sectionWithPrefix(@Nonnull MessageContainer messageContainer,
                                              @Nonnull String headerKey) {
        return messageContainer.prefixedTemplate(headerKey, bulletTag(messageContainer));
    }

    /** Title line for {@code /health info}, with the prefix prepended. */
    @Nonnull
    public static Component infoTitleWithPrefix(@Nonnull MessageContainer messageContainer,
                                                @Nonnull String headerKey,
                                                @Nonnull Component name) {
        return messageContainer.prefixedTemplate(headerKey, Placeholder.component("name", name));
    }

    /** Hover tooltip: {@code messages.bullet} + {@code messages.id-tooltip}, then newline + detail body. */
    @Nonnull
    private static Component hoverWithIdAndDetail(@Nonnull MessageContainer messageContainer,
                                                  @Nonnull String id,
                                                  @Nonnull Component detailBody) {
        Component idLine = messageContainer.messageFor("messages.bullet")
                .append(Component.space())
                .append(messageContainer.template("messages.id-tooltip",
                        Placeholder.unparsed("id", id)));
        return idLine.appendNewline().append(detailBody);
    }

    /** When {@code PlayerManager.getOnlinePlayer} is null (session not registered yet). Bad/ offline targets fail in Cloud's {@code PlayerParser} first. */
    public static void sendSessionNotReady(@Nonnull MessageContainer messageContainer, @Nonnull Audience audience) {
        audience.sendMessage(messageContainer.prefixedMessageFor("errors.session-not-ready"));
    }

    public static String doReplacements(String s, Map<String, String> placeholders) {
        String ret = s;
        for (Map.Entry<String, String> entry : placeholders.entrySet()) {
            ret = ret.replace(entry.getKey(), entry.getValue());
        }
        return ret;
    }

    @Nonnull
    public static CommandSender getExecutor(@Nonnull CommandSourceStack sourceStack) {
        if (sourceStack.getExecutor() != null) {
            return sourceStack.getExecutor();
        }
        return sourceStack.getSender();
    }

    @Nonnull
    public static <T> Component buildListMessage(@Nonnull MessageContainer messageContainer,
                                                 @Nonnull MessageProvider<T> messageProvider,
                                                 @Nonnull Collection<T> elements) {
        TextComponent.Builder builder = Component.text();
        var iterator = elements.iterator();
        while (iterator.hasNext()) {
            T element = iterator.next();
            Component message = messageProvider.buildMessage(messageContainer, element);
            builder.append(message);
            if (iterator.hasNext()) {
                builder.appendNewline();
            }
        }
        return builder.build();
    }

    @Nonnull
    private static Component buildTreatmentDetailBody(@Nonnull MessageContainer messageContainer,
                                                      @Nonnull Treatment treatment) {
        Set<Disease> curedDiseases = treatment.curedDiseases();
        Component curedDiseasesMsg = curedDiseases.isEmpty()
                ? messageContainer.messageFor("messages.treatment-cures-none")
                : toCommaSeparated(curedDiseases.stream().map(Disease::displayName).toList());
        return messageContainer.template("messages.treatment-info",
                bulletTag(messageContainer),
                Placeholder.component("cured_disease", curedDiseasesMsg));
    }

    @Nonnull
    public static Component buildDetailedTreatmentMessage(@Nonnull MessageContainer messageContainer,
                                                          @Nonnull Treatment treatment) {
        Component title = infoTitleWithPrefix(messageContainer, "messages.treatment-info-header", treatment.displayName());
        return title.appendNewline().append(buildTreatmentDetailBody(messageContainer, treatment));
    }

    @Nonnull
    public static Component buildTreatmentMessage(@Nonnull MessageContainer messageContainer,
                                                  @Nonnull Treatment treatment) {
        return messageContainer.template("messages.treatment-list.row",
                bulletTag(messageContainer),
                Placeholder.component("name", treatment.displayName()));
    }

    @Nonnull
    public static Component buildTreatmentListEntry(@Nonnull MessageContainer messageContainer,
                                                    @Nonnull Treatment treatment) {
        return listRowWithHoverTooltip(messageContainer, "messages.treatment-list.row", treatment.id(),
                buildTreatmentDetailBody(messageContainer, treatment), treatment.displayName(), "treatment");
    }

    @Nonnull
    private static Component buildDiseaseDetailBody(@Nonnull MessageContainer messageContainer,
                                                    @Nonnull Disease disease) {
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

    @Nonnull
    public static Component buildDetailedDiseaseMessage(@Nonnull MessageContainer messageContainer,
                                                        @Nonnull Disease disease) {
        Component displayName = disease.data().name();
        Component title = infoTitleWithPrefix(messageContainer, "messages.disease-info-header", displayName);
        return title.appendNewline().append(buildDiseaseDetailBody(messageContainer, disease));
    }

    @Nonnull
    public static Component buildDiseaseMessage(@Nonnull MessageContainer messageContainer, @Nonnull Disease disease) {
        return messageContainer.template("messages.disease-list.row",
                bulletTag(messageContainer),
                Placeholder.component("name", disease.displayName()));
    }

    @Nonnull
    public static Component buildDiseaseListEntry(@Nonnull MessageContainer messageContainer, @Nonnull Disease disease) {
        return listRowWithHoverTooltip(messageContainer, "messages.disease-list.row", disease.data().id(),
                buildDiseaseDetailBody(messageContainer, disease), disease.displayName(), "disease");
    }

    @Nonnull
    private static Component buildDiseaseSymptomsInline(@Nonnull MessageContainer messageContainer,
                                                      @Nonnull List<Symptom> symptoms) {
        if (symptoms.isEmpty()) {
            return messageContainer.messageFor("messages.disease-info-symptoms-none");
        }
        TextComponent.Builder builder = Component.text();
        Component comma = Component.text(", ").color(NamedTextColor.DARK_GRAY);
        for (int i = 0; i < symptoms.size(); i++) {
            Symptom symptom = symptoms.get(i);
            Component tooltip = hoverWithIdAndDetail(messageContainer, symptom.id(),
                    buildSymptomDetailBody(messageContainer, symptom));
            Component visible = messageContainer.template("messages.disease-symptom-hover-name",
                    Placeholder.component("name", symptom.name()));
            builder.append(visible.hoverEvent(HoverEvent.showText(tooltip))
                    .clickEvent(runHealthInfoCommand("symptom", symptom.id())));
            if (i < symptoms.size() - 1) {
                builder.append(comma);
            }
        }
        return builder.build();
    }

    @Nonnull
    private static Component buildSymptomDetailBody(@Nonnull MessageContainer messageContainer,
                                                    @Nonnull Symptom symptom) {
        Component symptomMessage = symptom.data().symptomMessage();
        return messageContainer.template("messages.symptom-info",
                bulletTag(messageContainer),
                Placeholder.component("message", symptomMessage));
    }

    @Nonnull
    public static Component buildDetailedSymptomMessage(@Nonnull MessageContainer messageContainer,
                                                        @Nonnull Symptom symptom) {
        Component title = infoTitleWithPrefix(messageContainer, "messages.symptom-info-header", symptom.name());
        return title.appendNewline().append(buildSymptomDetailBody(messageContainer, symptom));
    }

    public static Component buildPlayerSymptomsMessage(@Nonnull MessageContainer messageContainer, @Nonnull Symptom symptom) {
        Component symptomMessage = symptom.data().symptomMessage();
        Component tooltip = hoverWithIdAndDetail(messageContainer, symptom.id(),
                buildSymptomDetailBody(messageContainer, symptom));
        Component visible = messageContainer.template("messages.player-symptoms.element",
                bulletTag(messageContainer),
                Placeholder.component("name", symptom.name()),
                Placeholder.component("message", symptomMessage));
        return visible.hoverEvent(HoverEvent.showText(tooltip))
                .clickEvent(runHealthInfoCommand("symptom", symptom.id()));
    }

    @Nonnull
    public static Component buildSymptomMessage(@Nonnull MessageContainer messageContainer, @Nonnull Symptom symptom) {
        return messageContainer.template("messages.symptom-list.row",
                bulletTag(messageContainer),
                Placeholder.component("name", symptom.name()));
    }

    @Nonnull
    public static Component buildSymptomListEntry(@Nonnull MessageContainer messageContainer, @Nonnull Symptom symptom) {
        return listRowWithHoverTooltip(messageContainer, "messages.symptom-list.row", symptom.id(),
                buildSymptomDetailBody(messageContainer, symptom), symptom.name(), "symptom");
    }

    public static Component buildVaccineMessage(@Nonnull MessageContainer messageContainer, @Nonnull Vaccine vaccine) {
        return messageContainer.template("messages.vaccine-list.row",
                bulletTag(messageContainer),
                Placeholder.component("name", vaccine.name()));
    }

    @Nonnull
    public static Component buildVaccineListEntry(@Nonnull MessageContainer messageContainer, @Nonnull Vaccine vaccine) {
        return listRowWithHoverTooltip(messageContainer, "messages.vaccine-list.row", vaccine.id(),
                buildVaccineDetailBody(messageContainer, vaccine), vaccine.name(), "vaccine");
    }

    @Nonnull
    private static Component buildVaccineDetailBody(@Nonnull MessageContainer messageContainer,
                                                    @Nonnull Vaccine vaccine) {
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

    @Nonnull
    public static Component buildDetailedVaccineMessage(@Nonnull MessageContainer messageContainer,
                                                        @Nonnull Vaccine vaccine) {
        Component title = infoTitleWithPrefix(messageContainer, "messages.vaccine-info-header", vaccine.name());
        return title.appendNewline().append(buildVaccineDetailBody(messageContainer, vaccine));
    }

    @FunctionalInterface
    public interface MessageProvider<T> {
        @Nonnull
        Component buildMessage(@Nonnull MessageContainer messageContainer, @Nonnull T element);
    }

    @Nonnull
    private static Component buildInfectionMethodListMessage(@Nonnull MessageContainer messageContainer,
                                                             @Nonnull Disease disease) {
        TextComponent.Builder messageBuilder = Component.text();
        Iterator<InfectionCriteria> iterator = disease.infectionCriteria().iterator();
        if (!iterator.hasNext()) {
            return messageContainer.messageFor("messages.not-applicable");
        }
        while (iterator.hasNext()) {
            InfectionCriteria criteria = iterator.next();
            Component infectionMessage = criteria.buildInfectionMessage(messageContainer);
            Component line = messageContainer.template("messages.infection-method-list.element",
                    Placeholder.component("message", infectionMessage));
            messageBuilder.append(line);
            if (iterator.hasNext()) {
                messageBuilder.appendNewline();
            }
        }
        return messageBuilder.build();
    }

    @Nonnull
    public static String formatTemperature(double temp) {
        return TEMPERATURE_FORMAT.format(temp);
    }

    /** Formats a 0–100 percentage for display, keeping up to two decimals. See {@link #PERCENT_FORMAT}. */
    @Nonnull
    public static String formatPercent(double percent) {
        return PERCENT_FORMAT.format(percent);
    }

    public static Component toCommaSeparated(@Nonnull Collection<? extends Component> components) {
        TextComponent.Builder builder = Component.text();
        Component delimiter = Component.text(", ");
        Iterator<? extends Component> iterator = components.iterator();
        while (iterator.hasNext()) {
            builder.append(iterator.next());
            if (iterator.hasNext()) {
                builder.append(delimiter);
            }
        }
        return builder.build();
    }

    @Nonnull
    public static Component getCureMessage(@Nonnull MessageContainer messageContainer,
                                           @Nonnull OnlinePlayer onlinePlayer,
                                           @Nonnull Collection<Component> cured) {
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

}
