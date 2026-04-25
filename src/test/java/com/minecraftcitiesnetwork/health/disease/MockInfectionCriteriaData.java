package com.minecraftcitiesnetwork.health.disease;

import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;
import com.minecraftcitiesnetwork.health.disease.infection.InfectionCriteria;
import com.minecraftcitiesnetwork.health.disease.model.infection.InfectionCriteriaData;
import com.minecraftcitiesnetwork.health.disease.model.infection.InfectionCriteriaType;

public class MockInfectionCriteriaData implements InfectionCriteriaData {

    private final boolean infectionAllowed;
    private final Component infectionMessage;

    public MockInfectionCriteriaData(boolean infectionAllowed) {
        this(infectionAllowed, Component.empty());
    }

    public MockInfectionCriteriaData(boolean infectionAllowed, Component infectionMessage) {
        this.infectionAllowed = infectionAllowed;
        this.infectionMessage = infectionMessage;
    }

    @Override
    public @NotNull InfectionCriteriaType type() {
        return MockInfectionCriteriaType.DEFAULT;
    }

    @Override
    public @NotNull InfectionCriteria createCriteria() {
        return new MockInfectionCriteria(this.infectionAllowed, this.infectionMessage);
    }
}
