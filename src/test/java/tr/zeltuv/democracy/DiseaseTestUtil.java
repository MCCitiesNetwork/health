package tr.zeltuv.democracy;

import net.kyori.adventure.key.KeyPattern;
import org.junit.jupiter.api.Assertions;
import tr.zeltuv.democracy.disease.Disease;
import tr.zeltuv.democracy.disease.MockInfectionCriteriaData;
import tr.zeltuv.democracy.disease.Vaccine;
import tr.zeltuv.democracy.disease.model.infection.InfectionCriteriaData;
import tr.zeltuv.democracy.disease.model.infection.InfectionData;
import tr.zeltuv.democracy.player.OnlinePlayer;

import javax.annotation.Nonnull;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class DiseaseTestUtil {

    private DiseaseTestUtil() {

    }

    public static <K> void assertCollectionImmutable(@Nonnull Collection<K> collection, @Nonnull K def) {
        Assertions.assertThrows(Exception.class, () -> collection.add(def));
        Assertions.assertThrows(Exception.class, () -> collection.remove(def));
    }

    public static <K, V> void assertMapImmutable(@Nonnull Map<K, V> map, @Nonnull K key, @Nonnull V value) {
        Assertions.assertThrows(Exception.class, () -> map.put(key, value));
        Assertions.assertThrows(Exception.class, () -> map.remove(key));
    }

    public static void setPermission(@Nonnull TestState testState, @Nonnull OnlinePlayer onlinePlayer, String permission, boolean state) {
        onlinePlayer.getPlayer().addAttachment(testState.plugin(), permission, state);
        Assertions.assertEquals(state, onlinePlayer.getPlayer().hasPermission(permission));
    }

    public static void setBypassPermission(@Nonnull TestState testState, @Nonnull OnlinePlayer onlinePlayer, boolean hasPermission) {
        setPermission(testState, onlinePlayer, "democracyhealth.bypass", hasPermission);
    }

    public static void assertCanRemoveDisease(@Nonnull OnlinePlayer onlinePlayer, Disease disease) {
        Assertions.assertTrue(onlinePlayer.isInfected(disease));
        Assertions.assertTrue(onlinePlayer.removeDisease(disease));
    }

    public static void assertCanAddDisease(@Nonnull OnlinePlayer onlinePlayer, Disease disease) {
        Assertions.assertFalse(onlinePlayer.isInfected(disease));
        Assertions.assertFalse(onlinePlayer.removeDisease(disease));

        onlinePlayer.addDisease(disease);

        Assertions.assertTrue(onlinePlayer.isInfected(disease));
        Assertions.assertSame(disease, onlinePlayer.getDiseases().get(disease.getId()));
        Assertions.assertTrue(onlinePlayer.removeDisease(disease));
    }

    public static void assertCannotAddDisease(@Nonnull OnlinePlayer onlinePlayer, Disease disease) {
        Assertions.assertFalse(onlinePlayer.isInfected(disease));
        Assertions.assertFalse(onlinePlayer.removeDisease(disease));

        onlinePlayer.addDisease(disease);

        Assertions.assertFalse(onlinePlayer.isInfected(disease));
        Assertions.assertFalse(onlinePlayer.removeDisease(disease));
    }

    public static Vaccine mockVaccine(
            @Nonnull TestState testState,
            @Nonnull @KeyPattern String id,
            @Nonnull List<String> protectedDiseases) {
        return testState.createVaccine(id, protectedDiseases, 100, 100);
    }

    public static Disease mockDisease(
            @Nonnull TestState testState,
            @Nonnull @KeyPattern String id,
            boolean infectionAllowed
    ) {
        InfectionCriteriaData infectionCriteriaData = new MockInfectionCriteriaData(infectionAllowed);
        InfectionData infectionData = new InfectionData(100, Collections.singletonList(infectionCriteriaData));
        return testState.createDisease(id, infectionData);
    }

}
