package com.minecraftcitiesnetwork.health.disease;

import net.kyori.adventure.key.Key;
import org.jetbrains.annotations.NotNull;
import com.minecraftcitiesnetwork.health.disease.model.infection.InfectionCriteriaType;

import javax.annotation.Nonnull;

public record MockInfectionCriteriaType(Key key) implements InfectionCriteriaType {

    public static final InfectionCriteriaType DEFAULT = new MockInfectionCriteriaType(Key.key(
            "health:mock-infection-criteria"));

    public MockInfectionCriteriaType(@Nonnull Key key) {
        this.key = key;
    }

    @Override
    public @NotNull Key key() {
        return this.key;
    }
}
