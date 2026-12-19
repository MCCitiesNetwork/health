package com.minecraftcitiesnetwork.health.disease.model;

import com.minecraftcitiesnetwork.health.utils.Utils;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Required;
import org.spongepowered.configurate.objectmapping.meta.Setting;

@ConfigSerializable
public record TransmissionData(
        @Setting @Required double infectionRatePercent,
        @Setting @Required int radius
) {

    public TransmissionData {
        Utils.requirePercent(infectionRatePercent, "infection-rate-percent");
        if (radius < 0) {
            throw new IllegalArgumentException("radius must not be negative, not " + radius);
        }
    }
}
