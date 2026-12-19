package com.minecraftcitiesnetwork.health.command.util;

import com.minecraftcitiesnetwork.health.disease.Disease;
import com.minecraftcitiesnetwork.health.disease.Symptom;
import com.minecraftcitiesnetwork.health.disease.Treatment;
import com.minecraftcitiesnetwork.health.disease.Vaccine;
import com.minecraftcitiesnetwork.health.localization.MessageContainer;
import com.minecraftcitiesnetwork.health.utils.registry.Identifiable;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.jetbrains.annotations.NotNull;


/**
 * How one kind of game model is shown by {@code /health info} and {@code /health list}.
 *
 * @param name the literal after {@code info}; with an "s", the one after {@code list}
 * @param details everything below the model's name
 */
public record ModelView<T extends Identifiable>(
        @NotNull Class<T> type,
        @NotNull String name,
        @NotNull String infoHeaderKey,
        @NotNull String listHeaderKey,
        @NotNull String rowKey,
        @NotNull MessageProvider<T> details
) {

    public static final ModelView<Disease> DISEASE = new ModelView<>(Disease.class, "disease",
            "messages.disease-info-header", "messages.disease-list.header", "messages.disease-list.row",
            CommandUtil::buildDiseaseDetailBody);
    public static final ModelView<Symptom> SYMPTOM = new ModelView<>(Symptom.class, "symptom",
            "messages.symptom-info-header", "messages.symptom-list.header", "messages.symptom-list.row",
            CommandUtil::buildSymptomDetailBody);
    public static final ModelView<Treatment> TREATMENT = new ModelView<>(Treatment.class, "treatment",
            "messages.treatment-info-header", "messages.treatment-list.header", "messages.treatment-list.row",
            CommandUtil::buildTreatmentDetailBody);
    public static final ModelView<Vaccine> VACCINE = new ModelView<>(Vaccine.class, "vaccine",
            "messages.vaccine-info-header", "messages.vaccine-list.header", "messages.vaccine-list.row",
            CommandUtil::buildVaccineDetailBody);

    /** The name alone, as {@code /health info --simple} shows it. */
    @NotNull
    public Component row(@NotNull MessageContainer messageContainer, @NotNull T model) {
        return messageContainer.template(this.rowKey,
                CommandUtil.bulletTag(messageContainer),
                Placeholder.component("name", model.name()));
    }

    @NotNull
    public Component info(@NotNull MessageContainer messageContainer, @NotNull T model) {
        return messageContainer.prefixedTemplate(this.infoHeaderKey,
                        Placeholder.component("name", model.name()))
                .appendNewline()
                .append(this.details.buildMessage(messageContainer, model));
    }

    /** A {@link #row} with the details in its tooltip. */
    @NotNull
    public Component listEntry(@NotNull MessageContainer messageContainer, @NotNull T model) {
        return withDetails(messageContainer, row(messageContainer, model), model);
    }

    /** Adds a tooltip holding the model's details, and a click that runs {@code /health info} for it. */
    @NotNull
    Component withDetails(@NotNull MessageContainer messageContainer, @NotNull Component visible, @NotNull T model) {
        return CommandUtil.withInfoTooltip(messageContainer, visible, this.name, model.id(),
                this.details.buildMessage(messageContainer, model));
    }
}
