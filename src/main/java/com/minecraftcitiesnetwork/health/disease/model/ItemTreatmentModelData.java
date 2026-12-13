package com.minecraftcitiesnetwork.health.disease.model;

import net.kyori.adventure.text.Component;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Required;
import org.spongepowered.configurate.objectmapping.meta.Setting;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;

@ConfigSerializable
public record ItemTreatmentModelData(
        @Setting @Required @NotNull String id,
        @Setting @Required @NotNull Component name,
        @Setting("nexo-id") @Required @NotNull String nexoId,
        @Setting @NotNull List<String> curableDiseases,
        @Setting @NotNull List<SideEffectData> sideEffects,
        @Setting @NotNull List<String> curedCommands,
        @Setting("self-administerable") @NotNull Boolean selfAdministerable,
        @Setting("administerable-to-others") @NotNull Boolean administerableToOthers,
        @Setting("treatment-reduction-multiplier") @Nullable Double treatmentReductionMultiplier,
        @Setting("bloodstream-bonk-units") @Nullable Integer bloodstreamBonkUnits,
        @Setting("side-effect-damage-from-applicator") boolean sideEffectDamageFromApplicator,
        @Setting("disabled-administerable-to-others-regions") @NotNull
        Map<String, List<String>> disabledAdministerableToOthersRegions
) {

    /**
     * A treatment that does not say who may give it can be given to anyone. Without a reduction multiplier
     * it never enters the bloodstream, and without a positive bonk threshold it cannot be overdosed on.
     */
    public ItemTreatmentModelData {
        curableDiseases = curableDiseases == null ? List.of() : List.copyOf(curableDiseases);
        sideEffects = sideEffects == null ? List.of() : List.copyOf(sideEffects);
        curedCommands = curedCommands == null ? List.of() : List.copyOf(curedCommands);
        selfAdministerable = selfAdministerable == null || selfAdministerable;
        administerableToOthers = administerableToOthers == null || administerableToOthers;
        treatmentReductionMultiplier = treatmentReductionMultiplier == null
                ? null
                : Double.valueOf(Math.clamp(treatmentReductionMultiplier, 0.0D, 1.0D));
        bloodstreamBonkUnits = bloodstreamBonkUnits == null || bloodstreamBonkUnits <= 0 ? null : bloodstreamBonkUnits;
        disabledAdministerableToOthersRegions = disabledAdministerableToOthersRegions == null
                ? Map.of()
                : Map.copyOf(disabledAdministerableToOthersRegions);
    }
}
