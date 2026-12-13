package com.minecraftcitiesnetwork.health.utils.model;

import org.bukkit.Material;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Required;
import org.spongepowered.configurate.objectmapping.meta.Setting;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;

@ConfigSerializable
public record RecipeData(
        @Setting @Required @NotNull Map<Character, Material> characterMap,
        @Setting @Required @NotNull List<String> pattern,
        @Setting @Required @NotNull SimpleItemStack result
) {

    public RecipeData(
            @NotNull Map<Character, Material> characterMap,
            @NotNull List<String> pattern,
            @NotNull SimpleItemStack result
    ) {
        this.characterMap = Map.copyOf(characterMap);
        this.pattern = List.copyOf(pattern);
        if (this.pattern.size() != 3) {
            throw new IllegalArgumentException("Pattern must have 3 rows!");
        }
        for (String row : pattern) {
            for (char c : row.toCharArray()) {
                if (!Character.isAlphabetic(c)) {
                    continue;
                }
                if (!characterMap.containsKey(c)) {
                    throw new IllegalArgumentException("Missing material mapping for character: " + c);
                }
            }
        }
        this.result = result;
    }

    @NotNull
    public String[] shape() {
        return this.pattern.toArray(String[]::new);
    }
}
