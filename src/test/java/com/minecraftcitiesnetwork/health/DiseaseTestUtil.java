package com.minecraftcitiesnetwork.health;

import net.kyori.adventure.key.KeyPattern;
import org.junit.jupiter.api.Assertions;
import com.minecraftcitiesnetwork.health.disease.Disease;
import com.minecraftcitiesnetwork.health.disease.MockInfectionCriteriaData;
import com.minecraftcitiesnetwork.health.disease.Vaccine;
import com.minecraftcitiesnetwork.health.disease.model.infection.InfectionCriteriaData;
import com.minecraftcitiesnetwork.health.disease.model.infection.InfectionData;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import org.jetbrains.annotations.NotNull;

import java.time.Duration;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class DiseaseTestUtil {

    private DiseaseTestUtil() {

    }

    public static <K> void assertCollectionImmutable(@NotNull Collection<K> collection, @NotNull K def) {
        Assertions.assertThrows(Exception.class, () -> collection.add(def));
        Assertions.assertThrows(Exception.class, () -> collection.remove(def));
    }

    public static <K, V> void assertMapImmutable(@NotNull Map<K, V> map, @NotNull K key, @NotNull V value) {
        Assertions.assertThrows(Exception.class, () -> map.put(key, value));
        Assertions.assertThrows(Exception.class, () -> map.remove(key));
    }

    public static void setPermission(@NotNull TestState testState, @NotNull OnlinePlayer onlinePlayer, String permission, boolean state) {
        onlinePlayer.getPlayer().addAttachment(testState.plugin(), permission, state);
        Assertions.assertEquals(state, onlinePlayer.getPlayer().hasPermission(permission));
    }

    public static void setBypassPermission(@NotNull TestState testState, @NotNull OnlinePlayer onlinePlayer, boolean hasPermission) {
        setPermission(testState, onlinePlayer, "health.bypass", hasPermission);
    }

    public static void assertCanRemoveDisease(@NotNull OnlinePlayer onlinePlayer, Disease disease) {
        Assertions.assertTrue(onlinePlayer.isInfected(disease));
        Assertions.assertTrue(onlinePlayer.removeDisease(disease));
    }

    public static void assertCanAddDisease(@NotNull OnlinePlayer onlinePlayer, Disease disease) {
        Assertions.assertFalse(onlinePlayer.isInfected(disease));
        Assertions.assertFalse(onlinePlayer.removeDisease(disease));

        onlinePlayer.addDisease(disease);

        Assertions.assertTrue(onlinePlayer.isInfected(disease));
        Assertions.assertSame(disease, onlinePlayer.getDiseases().get(disease.getId()));
        Assertions.assertTrue(onlinePlayer.removeDisease(disease));
    }

    public static void assertCannotAddDisease(@NotNull OnlinePlayer onlinePlayer, Disease disease) {
        Assertions.assertFalse(onlinePlayer.isInfected(disease));
        Assertions.assertFalse(onlinePlayer.removeDisease(disease));

        onlinePlayer.addDisease(disease);

        Assertions.assertFalse(onlinePlayer.isInfected(disease));
        Assertions.assertFalse(onlinePlayer.removeDisease(disease));
    }

    public static Vaccine mockVaccine(
            @NotNull TestState testState,
            @NotNull @KeyPattern String id,
            @NotNull List<String> protectedDiseases) {
        return testState.createVaccine(id, protectedDiseases, 100, Duration.ofSeconds(100));
    }

    public static Disease mockDisease(
            @NotNull TestState testState,
            @NotNull @KeyPattern String id,
            boolean infectionAllowed
    ) {
        InfectionCriteriaData infectionCriteriaData = new MockInfectionCriteriaData(infectionAllowed);
        InfectionData infectionData = new InfectionData(100, Collections.singletonList(infectionCriteriaData));
        return testState.createDisease(id, infectionData);
    }

}
