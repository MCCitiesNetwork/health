package tr.zeltuv.democracy.command.impl;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import tr.zeltuv.democracy.configuration.Configuration;
import tr.zeltuv.democracy.disease.Disease;
import tr.zeltuv.democracy.disease.Symptom;
import tr.zeltuv.democracy.disease.infection.InfectionCriteria;
import tr.zeltuv.democracy.disease.model.DiseaseData;

import javax.annotation.Nonnull;
import java.text.NumberFormat;

public class CommandUtil {

    private CommandUtil() {

    }

    @Nonnull
    public static Component buildDiseaseDisplayMessage(@Nonnull Disease disease) {
        DiseaseData data = disease.data();
        String id = data.id();
        Component displayName = data.name();
        Component description = data.description();
        String contagious = disease.isContagious() ? "Yes" : "No";
        String spreadChance = NumberFormat.getPercentInstance().format(disease.getTransmissionChance());
        String infectionChance = NumberFormat.getPercentInstance().format(disease.getInfectionChance());
        Component symptoms = buildSymptomsMessage(disease);
        Component infectionMethod = buildInfectionMethodMessage(disease);
        TextComponent.Builder builder = Component.text();
        for (String s : Configuration.MESSAGES.getStringList("disease-info", true)) {
            Component message = LegacyComponentSerializer.legacyAmpersand().deserialize(s);
            Component formatted =
                    message.replaceText(b -> b.matchLiteral("%disease_displayname%").replacement(displayName))
                            .replaceText(b -> b.matchLiteral("%disease_id%").replacement(id))
                            .replaceText(b -> b.matchLiteral("%disease_description%").replacement(description))
                            .replaceText(b -> b.matchLiteral("%disease_symptoms%").replacement(symptoms))
                            .replaceText(b -> b.matchLiteral("%disease_method%").replacement(infectionMethod))
                            .replaceText(b -> b.matchLiteral("%disease_contagious%").replacement(contagious))
                            .replaceText(b -> b.matchLiteral("%disease_chance%").replacement(infectionChance))
                            .replaceText(b -> b.matchLiteral("%disease_contagious_chance%").replacement(spreadChance));
            builder.append(formatted).appendNewline();
        }
        return builder.build();
    }

    @Nonnull
    private static Component buildSymptomsMessage(@Nonnull Disease disease) {
        TextComponent.Builder builder = Component.text();
        for (Symptom symptom : disease.symptoms()) {
            Component symptomMessage = symptom.data().symptomMessage();
            Component line = Component.text("    - ", NamedTextColor.GRAY).append(symptomMessage);
            builder.append(line);
        }
        return builder.build();
    }

    @Nonnull
    private static Component buildInfectionMethodMessage(@Nonnull Disease disease) {
        TextComponent.Builder builder = Component.text();
        for (InfectionCriteria criteria : disease.infectionCriteria()) {
            Component infectionMessage = criteria.buildInfectionMessage();
            Component line = Component.text("    - ", NamedTextColor.GRAY)
                    .append(infectionMessage);
            builder.append(infectionMessage.append(line)).appendNewline();
        }
        return builder.build();
    }

}
