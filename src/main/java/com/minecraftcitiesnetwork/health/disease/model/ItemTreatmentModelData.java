package com.minecraftcitiesnetwork.health.disease.model;

import net.kyori.adventure.text.Component;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Required;
import org.spongepowered.configurate.objectmapping.meta.Setting;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@ConfigSerializable
public record ItemTreatmentModelData(
        @Setting @Required @NotNull String id,
        @Setting @Required @NotNull Component name,
        @Setting("nexo-id") @Required @NotNull String nexoId,
        @Setting @NotNull List<String> curableDiseases,
        @Setting @NotNull List<SideEffectData> sideEffects,
        @Setting @NotNull List<String> curedCommands,
        @Setting("self-administerable") @Nullable Boolean selfAdministerableRaw,
        @Setting("administerable-to-others") @Nullable Boolean administerableToOthersRaw,
        @Setting("treatment-reduction-multiplier") @Nullable Double treatmentReductionMultiplierRaw,
        @Setting("bloodstream-bonk-units") @Nullable Integer bloodstreamBonkUnitsRaw,
        @Setting("side-effect-damage-from-applicator") @Nullable Boolean sideEffectDamageFromApplicatorRaw,
        @Setting("disabled-administerable-to-others-regions") @NotNull
        Map<String, List<String>> disabledAdministerableToOthersRegions
) {

    public ItemTreatmentModelData(
            @NotNull String id,
            @NotNull Component name,
            @NotNull String nexoId,
            @Nullable List<String> curableDiseases,
            @Nullable List<SideEffectData> sideEffects,
            @Nullable List<String> curedCommands,
            @Nullable Boolean selfAdministerableRaw,
            @Nullable Boolean administerableToOthersRaw,
            @Nullable Double treatmentReductionMultiplierRaw,
            @Nullable Integer bloodstreamBonkUnitsRaw,
            @Nullable Boolean sideEffectDamageFromApplicatorRaw,
            @Nullable Map<String, List<String>> disabledAdministerableToOthersRegions
    ) {
        this.id = id;
        this.name = name;
        this.nexoId = nexoId;
        this.curableDiseases = curableDiseases == null ? Collections.emptyList() : List.copyOf(curableDiseases);
        this.sideEffects = sideEffects == null ? Collections.emptyList() : List.copyOf(sideEffects);
        this.curedCommands = curedCommands == null ? Collections.emptyList() : List.copyOf(curedCommands);
        this.selfAdministerableRaw = selfAdministerableRaw;
        this.administerableToOthersRaw = administerableToOthersRaw;
        this.treatmentReductionMultiplierRaw = treatmentReductionMultiplierRaw;
        this.bloodstreamBonkUnitsRaw = bloodstreamBonkUnitsRaw;
        this.sideEffectDamageFromApplicatorRaw = sideEffectDamageFromApplicatorRaw;
        this.disabledAdministerableToOthersRegions = disabledAdministerableToOthersRegions == null
                ? Map.of()
                : disabledAdministerableToOthersRegions.entrySet()
                .stream()
                .collect(Collectors.toUnmodifiableMap(Map.Entry::getKey, entry -> List.copyOf(entry.getValue())));
    }

    /**
     * When {@code null} (missing from config), defaults to {@code true} so existing treatments keep prior behavior.
     */
    public boolean selfAdministerable() {
        return this.selfAdministerableRaw == null || Boolean.TRUE.equals(this.selfAdministerableRaw);
    }

    /**
     * When {@code null} (missing from config), defaults to {@code true} so existing treatments keep prior behavior.
     */
    public boolean administerableToOthers() {
        return this.administerableToOthersRaw == null || Boolean.TRUE.equals(this.administerableToOthersRaw);
    }

    /**
     * Clamped override for the treatment reduction multiplier. Returns {@code null} when no override is configured so
     * callers can fall back to the plugin-wide default.
     */
    @Nullable
    public Double treatmentReductionMultiplier() {
        if (this.treatmentReductionMultiplierRaw == null) {
            return null;
        }
        double value = this.treatmentReductionMultiplierRaw;
        if (value < 0.0D) {
            return 0.0D;
        }
        if (value > 1.0D) {
            return 1.0D;
        }
        return value;
    }

    /**
     * Optional lethal bonk threshold in internal bloodstream units. Returns {@code null} when unset or when a
     * non-positive value is configured (treated as disabled).
     */
    @Nullable
    public Integer bloodstreamBonkUnits() {
        if (this.bloodstreamBonkUnitsRaw == null || this.bloodstreamBonkUnitsRaw <= 0) {
            return null;
        }
        return this.bloodstreamBonkUnitsRaw;
    }

    /**
     * When {@code true}, side-effect damage dealt to another player counts as coming from the treatment applicator.
     * Defaults to {@code false} when unset.
     */
    public boolean sideEffectDamageFromApplicator() {
        return Boolean.TRUE.equals(this.sideEffectDamageFromApplicatorRaw);
    }

    @NotNull
    public Map<String, List<String>> disabledAdministerableToOthersRegions() {
        return this.disabledAdministerableToOthersRegions;
    }
}
