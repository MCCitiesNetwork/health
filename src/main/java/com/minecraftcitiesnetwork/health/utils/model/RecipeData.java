package com.minecraftcitiesnetwork.health.utils.model;

import org.bukkit.Material;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Required;
import org.spongepowered.configurate.objectmapping.meta.Setting;

import javax.annotation.Nonnull;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

@ConfigSerializable
public record RecipeData(
        @Setting @Required @Nonnull Map<Character, Material> characterMap,
        @Setting @Required @Nonnull List<String> pattern,
        @Setting @Required @Nonnull SimpleItemStack result
) {

    public RecipeData(
            @Nonnull Map<Character, Material> characterMap,
            @Nonnull List<String> pattern,
            @Nonnull SimpleItemStack result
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

    @Nonnull
    public String[] shape() {
        return this.pattern.toArray(String[]::new);
    }
}
