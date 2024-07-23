package tr.zeltuv.democracy.command.util;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import tr.zeltuv.democracy.configuration.Configuration;
import tr.zeltuv.democracy.disease.Disease;
import tr.zeltuv.democracy.disease.Symptom;
import tr.zeltuv.democracy.disease.Treatment;
import tr.zeltuv.democracy.disease.infection.InfectionCriteria;
import tr.zeltuv.democracy.disease.model.DiseaseData;

import javax.annotation.Nonnull;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.Collection;

public class CommandUtil {

    private static final NumberFormat TEMPERATURE_FORMAT = new DecimalFormat("##.#");

    private CommandUtil() {

    }

    public static Component buildTreatmentListMessage(@Nonnull Collection<Treatment> treatments) {
        TextComponent.Builder treatmentBuilder = Component.text();
        for (Treatment treatment : treatments) {
            Component messsage = Component.text("disease-list.element");
            Component formatted = messsage.replaceText(builder -> builder.matchLiteral("%id%")
                            .replacement(treatment.id()))
                    .replaceText(builder -> builder.matchLiteral("%name%")
                            .replacement(treatment.displayName()));
            treatmentBuilder.append(formatted).appendNewline();
        }
        return treatmentBuilder.build();
    }

    @Nonnull
    public static Component buildDiseaseListMessage(@Nonnull Collection<Disease> diseases) {
        TextComponent.Builder diseaseBuilder = Component.text();
        for (Disease disease : diseases) {
            Component messsage = Component.text("disease-list.element");
            Component formatted = messsage.replaceText(builder -> builder.matchLiteral("%id%")
                            .replacement(disease.id()))
                    .replaceText(builder -> builder.matchLiteral("%name%")
                            .replacement(disease.displayName()));
            diseaseBuilder.append(formatted).appendNewline();
        }
        return diseaseBuilder.build();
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
        Component symptoms = buildSymptomListMessage(disease.symptoms());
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
    public static Component buildSymptomListMessage(@Nonnull Collection<Symptom> symptoms) {
        TextComponent.Builder builder = Component.text();
        for (Symptom symptom : symptoms) {
            Component symptomMessage = symptom.data().symptomMessage();
            Component line = Component.text("    - ", NamedTextColor.GRAY).append(symptomMessage);
            builder.append(line).appendNewline();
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

    @Nonnull
    public static String formatTemperature(double temp) {
        return TEMPERATURE_FORMAT.format(temp);
    }

}
