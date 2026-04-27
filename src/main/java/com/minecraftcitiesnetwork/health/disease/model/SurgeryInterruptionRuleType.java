package com.minecraftcitiesnetwork.health.disease.model;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.key.KeyPattern;
import com.minecraftcitiesnetwork.health.utils.Keys;

import javax.annotation.Nonnull;

public enum SurgeryInterruptionRuleType {

    MOVEMENT("movement"),
    DAMAGE("damage"),
    LETHAL_DAMAGE("lethal-damage");

    private final Key key;

    SurgeryInterruptionRuleType(@Nonnull @KeyPattern.Value String value) {
        this.key = Keys.create(value);
    }

    @Nonnull
    public Key key() {
        return this.key;
    }
}
