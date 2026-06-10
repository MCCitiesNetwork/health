package com.minecraftcitiesnetwork.health.disease;

import net.kyori.adventure.text.Component;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import com.minecraftcitiesnetwork.health.disease.model.SymptomModelData;

import java.util.List;

class SymptomProfileTest {

    @Test
    void withoutSymptomRemovesByIdNotReference() {
        SymptomModelData data = new SymptomModelData(
                "bleeding",
                Component.text("Bleeding"),
                Component.text("You are bleeding!"),
                List.of(),
                List.of()
        );
        Symptom instanceA = new Symptom(data);
        Symptom instanceB = new Symptom(data);

        SymptomProfile profile = new SymptomProfile(List.of(instanceA));

        Assertions.assertTrue(profile.withoutSymptom(instanceB).isEmpty());
    }
}
