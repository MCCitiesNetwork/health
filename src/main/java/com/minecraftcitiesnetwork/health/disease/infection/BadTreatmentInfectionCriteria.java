package com.minecraftcitiesnetwork.health.disease.infection;

import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;
import com.minecraftcitiesnetwork.health.localization.MessageContainer;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import com.minecraftcitiesnetwork.health.disease.Treatment;
import com.minecraftcitiesnetwork.health.disease.model.infection.BadTreatmentData;
import com.minecraftcitiesnetwork.health.utils.Keys;
import com.minecraftcitiesnetwork.health.utils.store.TypedKey;

import javax.annotation.Nonnull;
import java.util.Optional;

public class BadTreatmentInfectionCriteria implements InfectionCriteria {

    private static final TypedKey<Treatment> RECENT_TREATMENT = new TypedKey<>(Treatment.class, Keys.create("recent-treatment"));

    private final BadTreatmentData treatmentData;

    public BadTreatmentInfectionCriteria(@Nonnull BadTreatmentData treatmentData) {
        this.treatmentData = treatmentData;
    }

    @Override
    public boolean canInfect(@NotNull OnlinePlayer subject) {
        Optional<Treatment> recentTreatment = subject.transientKVStore().value(RECENT_TREATMENT);
        return recentTreatment.filter(treatment -> this.treatmentData.applicableTreatments().contains(treatment.id())).isPresent();
    }

    @NotNull
    @Override
    public Component buildInfectionMessage(@Nonnull MessageContainer messageContainer) {
        return messageContainer.messageFor("infection-method-info.bad-treatment");
    }
}
