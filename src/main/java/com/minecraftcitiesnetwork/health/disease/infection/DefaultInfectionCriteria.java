package com.minecraftcitiesnetwork.health.disease.infection;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.key.KeyPattern;
import com.minecraftcitiesnetwork.health.disease.model.infection.InfectionCriteriaType;
import com.minecraftcitiesnetwork.health.utils.Keys;
import org.jetbrains.annotations.NotNull;


public enum DefaultInfectionCriteria implements InfectionCriteriaType {

    BIOME("biome"),
    CONSUMPTION("consumption"),
    DAMAGE("damage"),
    ENTITY_PROXIMITY("entity-proximity"),
    MOB_DAMAGE("mob-damage"),
    TEMPERATURE("temperature"),
    BAD_TREATMENT("bad-treatment");

    private final Key key;

    DefaultInfectionCriteria(@NotNull @KeyPattern.Value String value) {
        this.key = Keys.create(value);
    }

    @NotNull
    @Override
    public Key key() {
        return this.key;
    }
}
