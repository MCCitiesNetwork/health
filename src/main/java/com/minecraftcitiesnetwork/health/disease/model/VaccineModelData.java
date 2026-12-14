package com.minecraftcitiesnetwork.health.disease.model;

import com.minecraftcitiesnetwork.health.utils.Utils;
import net.kyori.adventure.text.Component;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Required;
import org.spongepowered.configurate.objectmapping.meta.Setting;
import org.jetbrains.annotations.NotNull;

import java.time.Duration;
import java.util.List;

@ConfigSerializable
public record VaccineModelData(
        @Setting @Required @NotNull String id,
        @Setting @Required @NotNull Component name,
        @Setting("nexo-id") @Required @NotNull String nexoId,
        @Setting("self-administerable") @NotNull Boolean selfAdministerable,
        @Setting("administerable-to-others") @NotNull Boolean administerableToOthers,
        @Setting @Required @NotNull List<String> protectedDiseases,
        @Setting @Required double protectionRatePercent,
        @Setting("protection-length") @Required @NotNull Duration protectionLength
) {

    /** A vaccine that does not say who may give it can be given to anyone. */
    public VaccineModelData {
        Utils.requirePercent(protectionRatePercent, "protection-rate-percent");
        selfAdministerable = selfAdministerable == null || selfAdministerable;
        administerableToOthers = administerableToOthers == null || administerableToOthers;
        protectedDiseases = List.copyOf(protectedDiseases);
    }
}
