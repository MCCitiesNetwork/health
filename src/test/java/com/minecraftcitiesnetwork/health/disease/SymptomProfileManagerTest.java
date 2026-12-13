package com.minecraftcitiesnetwork.health.disease;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.key.Key;
import com.minecraftcitiesnetwork.health.TestState;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import com.minecraftcitiesnetwork.health.utils.store.TypedKey;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import com.minecraftcitiesnetwork.health.disease.model.SymptomModelData;

import java.util.List;

class SymptomProfileManagerTest {

    private TestState testState;

    @BeforeEach
    void init() {
        this.testState = new TestState();
    }

    @AfterEach
    void teardown() {
        this.testState.teardown();
    }

    @Test
    void aSymptomIsRemovedByIdNotReference() {
        SymptomModelData data = new SymptomModelData(
                "bleeding",
                Component.text("Bleeding"),
                Component.text("You are bleeding!"),
                List.of(),
                List.of()
        );
        Symptom instanceA = new Symptom(data);
        Symptom instanceB = new Symptom(data);

        OnlinePlayer player = this.testState.createOnlinePlayer();
        SymptomProfileManager profiles = new SymptomProfileManager(Key.key("health:test"));
        TypedKey<List<Symptom>> key = profiles.createKey(instanceA);
        profiles.applySymptoms(player, key, List.of(instanceA));

        profiles.removeSymptom(player, key, instanceB);
        Assertions.assertEquals(List.of(), profiles.getSymptoms(player, key));
    }
}
