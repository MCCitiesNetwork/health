package tr.zeltuv.democracy.command.util;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import tr.zeltuv.democracy.disease.Disease;
import tr.zeltuv.democracy.disease.Symptom;
import tr.zeltuv.democracy.disease.Treatment;
import tr.zeltuv.democracy.disease.infection.InfectionCriteria;
import tr.zeltuv.democracy.disease.model.DiseaseModelData;
import tr.zeltuv.democracy.localization.MessageContainer;
import tr.zeltuv.democracy.player.OnlinePlayer;
import tr.zeltuv.democracy.utils.registry.GameModelRegistry;

import javax.annotation.Nonnull;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.Collection;
import java.util.Iterator;
import java.util.Set;

public class CommandUtil {

    private static final NumberFormat TEMPERATURE_FORMAT = new DecimalFormat("##.#");

    private CommandUtil() {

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
    public static Component buildTreatmentInfoMessage(@Nonnull MessageContainer messageContainer,
                                                      @Nonnull GameModelRegistry<Disease> diseaseRegistry,
                                                      @Nonnull Treatment treatment) {
        Set<Disease> curedDiseases = treatment.curedDiseases(diseaseRegistry);
        Component curedDiseasesMsg = toCommaSeparated(curedDiseases.stream().map(Disease::displayName).toList());
        Component messsage = messageContainer.messageFor("messages.treatment-info");

        return messsage.replaceText(builder -> builder.matchLiteral("%id%").replacement(treatment.id()))
                .replaceText(builder -> builder.matchLiteral("%name%").replacement(treatment.displayName()))
                .replaceText(builder -> builder.matchLiteral("%cured_disease%").replacement(curedDiseasesMsg));
    }

    @Nonnull
    public static Component buildTreatmentInfoListMessage(@Nonnull MessageContainer messageContainer,
                                                          @Nonnull GameModelRegistry<Disease> diseaseRegistry,
                                                          @Nonnull Collection<Treatment> treatments) {
        TextComponent.Builder treatmentBuilder = Component.text();
        for (Treatment treatment : treatments) {
            Component formatted = buildTreatmentInfoMessage(messageContainer, diseaseRegistry, treatment);
            treatmentBuilder.append(formatted).appendNewline();
        }
        return treatmentBuilder.build();
    }

    @Nonnull
    public static Component buildTreatmentListMessage(@Nonnull MessageContainer messageContainer,
                                                      @Nonnull Collection<Treatment> treatments) {
        TextComponent.Builder treatmentBuilder = Component.text();
        for (Treatment treatment : treatments) {
            Component formatted = buildTreatmentMessage(messageContainer, treatment);
            treatmentBuilder.append(formatted).appendNewline();
        }
        return treatmentBuilder.build();
    }

    @Nonnull
    public static Component buildDiseaseListMessage(@Nonnull MessageContainer messageContainer,
                                                    @Nonnull Collection<Disease> diseases) {
        TextComponent.Builder diseaseBuilder = Component.text();
        for (Disease disease : diseases) {
            Component formatted = buildDiseaseMessage(messageContainer, disease);
            diseaseBuilder.append(formatted).appendNewline();
        }
        return diseaseBuilder.build();
    }

    @Nonnull
    public static Component buildDiseaseMessage(@Nonnull MessageContainer messageContainer, @Nonnull Disease disease) {
        Component message = messageContainer.messageFor("messages.disease-list.element");
        return message.replaceText(builder -> builder.matchLiteral("%id%").replacement(disease.id()))
                .replaceText(builder -> builder.matchLiteral("%name%").replacement(disease.displayName()));
    }

    @Nonnull
    public static Component buildDiseaseInfoListMessage(@Nonnull MessageContainer messageContainer,
                                                        @Nonnull Collection<Disease> diseases) {
        TextComponent.Builder diseaseBuilder = Component.text();
        for (Disease disease : diseases) {
            Component messsage = buildDiseaseInfoMessage(messageContainer, disease);
            diseaseBuilder.append(messsage).appendNewline();
        }
        return diseaseBuilder.build();
    }

    @Nonnull
    public static Component buildDiseaseInfoMessage(@Nonnull MessageContainer messageContainer,
                                                    @Nonnull Disease disease) {
        DiseaseModelData data = disease.data();
        String id = data.id();
        Component displayName = data.name();
        Component description = data.description();
        String contagious = disease.isContagious() ? "Yes" : "No";
        String spreadChance = NumberFormat.getPercentInstance().format(disease.getTransmissionChance() / 100);
        String infectionChance = NumberFormat.getPercentInstance().format(disease.getInfectionChance() / 100);
        Component symptoms = Component.newline().append(buildSymptomInfoListMessage(messageContainer, disease.symptoms()));
        Component infectionMethod = buildInfectionMethodListMessage(messageContainer, disease);
        Component infoMessage = messageContainer.messageFor("messages.disease-info");
        return infoMessage.replaceText(b -> b.matchLiteral("%name%").replacement(displayName))
                .replaceText(b -> b.matchLiteral("%id%").replacement(id))
                .replaceText(b -> b.matchLiteral("%description%").replacement(description))
                .replaceText(b -> b.matchLiteral("%symptoms%").replacement(symptoms))
                .replaceText(b -> b.matchLiteral("%disease_contagious%").replacement(contagious))
                .replaceText(b -> b.matchLiteral("%infection_chance%").replacement(infectionChance))
                .replaceText(b -> b.matchLiteral("%transmission_chance%").replacement(spreadChance))
                .appendNewline()
                .append(messageContainer.messageFor("messages.infection-method-list.header"))
                .append(infectionMethod);
    }

    @Nonnull
    public static Component buildSymptomMessage(@Nonnull MessageContainer messageContainer, @Nonnull Symptom symptom) {
        return messageContainer.messageFor("messages.symptom-list.element")
                .replaceText(builder -> builder.matchLiteral("%id%").replacement(symptom.id()))
                .replaceText(builder -> builder.matchLiteral("%name%").replacement(symptom.name()));
    }

    @Nonnull
    public static Component buildSymptomInfoMessage(@Nonnull MessageContainer messageContainer, @Nonnull Symptom symptom) {
        Component symptomMessage = symptom.data().symptomMessage();
        return messageContainer.messageFor("messages.symptom-info")
                .replaceText(builder -> builder.matchLiteral("%id%").replacement(symptom.id()))
                .replaceText(builder -> builder.matchLiteral("%name%").replacement(symptom.name()))
                .replaceText(builder -> builder.matchLiteral("%message%").replacement(symptomMessage));
    }

    @Nonnull
    public static Component buildSymptomListMessage(@Nonnull MessageContainer messageContainer,
                                                    @Nonnull Collection<Symptom> symptoms) {
        TextComponent.Builder messageBuilder = Component.text();
        for (Symptom symptom : symptoms) {
            Component line = buildSymptomMessage(messageContainer, symptom);
            messageBuilder.append(line).appendNewline();
        }
        return messageBuilder.build();
    }

    @Nonnull
    public static Component buildSymptomInfoListMessage(@Nonnull MessageContainer messageContainer,
                                                        @Nonnull Collection<Symptom> symptoms) {
        TextComponent.Builder messageBuilder = Component.text();
        for (Symptom symptom : symptoms) {
            Component line = buildSymptomInfoMessage(messageContainer, symptom);
            messageBuilder.append(line).appendNewline();
        }
        return messageBuilder.build();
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
            messageBuilder.append(line);
            if (iterator.hasNext())
            {
                messageBuilder.append(line);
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
                                           @Nonnull Collection<Disease> cured) {
        var diseaseNames = cured.stream().map(Disease::displayName).toList();
        onlinePlayer.removeAllDiseases();
        Component diseases = CommandUtil.toCommaSeparated(diseaseNames);
        Component message;
        Component playerName = onlinePlayer.getPlayer().name();
        if (diseaseNames.isEmpty()) {
            message = messageContainer.messageFor("player-cured-none")
                    .replaceText(builder -> builder.matchLiteral("%player%").replacement(playerName));
        } else {
            message = messageContainer.messageFor("player-cured")
                    .replaceText(builder -> builder.matchLiteral("%player%").replacement(playerName))
                    .replaceText(builder -> builder.matchLiteral("%disease%").replacement(diseases));
        }
        return message;
    }

}
