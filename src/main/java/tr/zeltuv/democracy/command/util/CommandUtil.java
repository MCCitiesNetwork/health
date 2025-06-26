package tr.zeltuv.democracy.command.util;

import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import tr.zeltuv.democracy.disease.Disease;
import tr.zeltuv.democracy.disease.Symptom;
import tr.zeltuv.democracy.disease.Treatment;
import tr.zeltuv.democracy.disease.Vaccine;
import tr.zeltuv.democracy.disease.infection.InfectionCriteria;
import tr.zeltuv.democracy.disease.model.DiseaseModelData;
import tr.zeltuv.democracy.localization.MessageContainer;
import tr.zeltuv.democracy.player.OnlinePlayer;
import tr.zeltuv.democracy.utils.Utils;

import javax.annotation.Nonnull;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.Collection;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

public class CommandUtil {

    private static final NumberFormat TEMPERATURE_FORMAT = new DecimalFormat("##.#");

    private CommandUtil() {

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
    public static Component buildDetailedTreatmentMessage(@Nonnull MessageContainer messageContainer,
                                                          @Nonnull Treatment treatment) {
        Set<Disease> curedDiseases = treatment.curedDiseases();
        Component curedDiseasesMsg = toCommaSeparated(curedDiseases.stream().map(Disease::displayName).toList());
        Component messsage = messageContainer.messageFor("messages.treatment-info");

        return messsage.replaceText(builder -> builder.matchLiteral("%id%").replacement(treatment.id()))
                .replaceText(builder -> builder.matchLiteral("%name%").replacement(treatment.displayName()))
                .replaceText(builder -> builder.matchLiteral("%cured_disease%").replacement(curedDiseasesMsg));
    }

    @Nonnull
    public static Component buildTreatmentMessage(@Nonnull MessageContainer messageContainer,
                                                  @Nonnull Treatment treatment) {
        Component messsage = messageContainer.messageFor("messages.treatment-list.element");
        return messsage
                .replaceText(builder -> builder.matchLiteral("%id%").replacement(treatment.id()))
                .replaceText(builder -> builder.matchLiteral("%name%").replacement(treatment.displayName()));
    }

    @Nonnull
    public static Component buildDetailedDiseaseMessage(@Nonnull MessageContainer messageContainer,
                                                        @Nonnull Disease disease) {
        DiseaseModelData data = disease.data();
        String id = data.id();
        Component displayName = data.name();
        Component description = data.description();
        String contagious = disease.isContagious() ? "Yes" : "No";
        String spreadChance = NumberFormat.getPercentInstance().format(disease.getTransmissionChance() / 100);
        String infectionChance = NumberFormat.getPercentInstance().format(disease.getInfectionChance() / 100);
        String transmissionRadius = NumberFormat.getIntegerInstance().format(disease.getTransmissionRadius());
        Component detailedSymptoms = buildListMessage(messageContainer,
                CommandUtil::buildDetailedSymptomMessage,
                disease.symptoms());
        Component symptoms = Component.newline().append(detailedSymptoms);
        Component infectionMethod = buildInfectionMethodListMessage(messageContainer, disease);
        Component infoMessage = messageContainer.messageFor("messages.disease-info");
        return infoMessage.replaceText(b -> b.matchLiteral("%name%").replacement(displayName))
                .replaceText(b -> b.matchLiteral("%id%").replacement(id))
                .replaceText(b -> b.matchLiteral("%description%").replacement(description))
                .replaceText(b -> b.matchLiteral("%symptoms%").replacement(symptoms))
                .replaceText(b -> b.matchLiteral("%disease_contagious%").replacement(contagious))
                .replaceText(b -> b.matchLiteral("%infection_chance%").replacement(infectionChance))
                .replaceText(b -> b.matchLiteral("%transmission_chance%").replacement(spreadChance))
                .replaceText(b -> b.matchLiteral("%transmission_radius%").replacement(transmissionRadius))
                .replaceText(b -> b.matchLiteral("%infection_method%").replacement(infectionMethod));
    }

    @Nonnull
    public static Component buildDiseaseMessage(@Nonnull MessageContainer messageContainer, @Nonnull Disease disease) {
        Component message = messageContainer.messageFor("messages.disease-list.element");
        return message.replaceText(builder -> builder.matchLiteral("%id%").replacement(disease.id()))
                .replaceText(builder -> builder.matchLiteral("%name%").replacement(disease.displayName()));
    }

    @Nonnull
    public static Component buildDetailedSymptomMessage(@Nonnull MessageContainer messageContainer,
                                                        @Nonnull Symptom symptom) {
        Component symptomMessage = symptom.data().symptomMessage();
        return messageContainer.messageFor("messages.symptom-info")
                .replaceText(builder -> builder.matchLiteral("%id%").replacement(symptom.id()))
                .replaceText(builder -> builder.matchLiteral("%name%").replacement(symptom.name()))
                .replaceText(builder -> builder.matchLiteral("%message%").replacement(symptomMessage));
    }

    public static Component buildPlayerSymptomsMessage(@Nonnull MessageContainer messageContainer, @Nonnull Symptom symptom) {
        Component symptomMessage = symptom.data().symptomMessage();
        return messageContainer.messageFor("messages.player-symptoms.element")
                .replaceText(builder -> builder.matchLiteral("%id%").replacement(symptom.id()))
                .replaceText(builder -> builder.matchLiteral("%name%").replacement(symptom.name()))
                .replaceText(builder -> builder.matchLiteral("%message%").replacement(symptomMessage));
    }

    @Nonnull
    public static Component buildSymptomMessage(@Nonnull MessageContainer messageContainer, @Nonnull Symptom symptom) {
        return messageContainer.messageFor("messages.symptom-list.element")
                .replaceText(builder -> builder.matchLiteral("%id%").replacement(symptom.id()))
                .replaceText(builder -> builder.matchLiteral("%name%").replacement(symptom.name()));
    }

    public static Component buildVaccineMessage(@Nonnull MessageContainer messageContainer, @Nonnull Vaccine vaccine) {
        return messageContainer.messageFor("messages.vaccine-list.element")
                .replaceText(builder -> builder.matchLiteral("%id%").replacement(vaccine.id()))
                .replaceText(builder -> builder.matchLiteral("%name%").replacement(vaccine.name()));
    }

    public static Component buildDetailedVaccineMessage(@Nonnull MessageContainer messageContainer,
                                                        @Nonnull Vaccine vaccine) {
        var diseaseNames = vaccine.protectedDiseases().stream().map(Disease::displayName).toList();
        String protectionLength = Utils.formatDuration(vaccine.data().protectionLengthDuration());
        Component protectedDiseases = toCommaSeparated(diseaseNames);
        String protectionRate = NumberFormat.getPercentInstance().format(vaccine.data().protectionRatePercent() / 100);
        return messageContainer.messageFor("messages.vaccine-info")
                .replaceText(builder -> builder.matchLiteral("%id%").replacement(vaccine.id()))
                .replaceText(builder -> builder.matchLiteral("%name%").replacement(vaccine.name()))
                .replaceText(builder -> builder.matchLiteral("%protection_length%").replacement(protectionLength))
                .replaceText(builder -> builder.matchLiteral("%protected_diseases%").replacement(protectedDiseases))
                .replaceText(builder -> builder.matchLiteral("%protection_rate%").replacement(protectionRate));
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
        while (iterator.hasNext()) {
            InfectionCriteria criteria = iterator.next();
            Component infectionMessage = criteria.buildInfectionMessage(messageContainer);
            Component line = messageContainer.messageFor("messages.infection-method-list.element")
                    .replaceText(builder -> builder.matchLiteral("%message%").replacement(infectionMessage));
            messageBuilder.append(line).appendNewline();
            if (iterator.hasNext())
            {
                messageBuilder.append(line);
                if (iterator.hasNext()) {
                    messageBuilder.appendNewline();
                }
            }
        }
        return messageBuilder.build();
    }

    @Nonnull
    public static String formatTemperature(double temp) {
        return TEMPERATURE_FORMAT.format(temp);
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
        Component message;
        Component playerName = onlinePlayer.getPlayer().name();
        if (cured.isEmpty()) {
            message = messageContainer.messageFor("player-cured-none")
                    .replaceText(builder -> builder.matchLiteral("%player%").replacement(playerName));
        } else {
            Component diseases = CommandUtil.toCommaSeparated(cured);
            message = messageContainer.messageFor("player-cured")
                    .replaceText(builder -> builder.matchLiteral("%player%").replacement(playerName))
                    .replaceText(builder -> builder.matchLiteral("%disease%").replacement(diseases));
        }
        return message;
    }

}
