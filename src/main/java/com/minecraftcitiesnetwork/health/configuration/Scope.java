package com.minecraftcitiesnetwork.health.configuration;

import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Required;
import org.spongepowered.configurate.objectmapping.meta.Setting;

import java.util.List;
import java.util.Map;

@ConfigSerializable
public record Scope(
        @Setting @Required List<String> disabledWorlds,
        @Setting @Required Map<String, List<String>> disabledRegions
) {
    public Scope {
        disabledWorlds = disabledWorlds == null ? List.of() : List.copyOf(disabledWorlds);
        disabledRegions = disabledRegions == null ? Map.of() : Map.copyOf(disabledRegions);
    }
}
