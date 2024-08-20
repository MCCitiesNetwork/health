package tr.zeltuv.democracy;

import net.kyori.adventure.key.KeyPattern;
import org.junit.jupiter.api.Assertions;
import tr.zeltuv.democracy.disease.Disease;
import tr.zeltuv.democracy.disease.MockInfectionCriteriaData;
import tr.zeltuv.democracy.disease.model.infection.InfectionCriteriaData;
import tr.zeltuv.democracy.disease.model.infection.InfectionData;
import tr.zeltuv.democracy.player.OnlinePlayer;

import javax.annotation.Nonnull;
import java.util.Collections;

public class DiseaseTestUtil {

    private DiseaseTestUtil() {

    }

    public static void setBypassPermission(@Nonnull TestState testState, @Nonnull OnlinePlayer onlinePlayer, boolean hasPermission) {
        onlinePlayer.getPlayer().addAttachment(testState.plugin(), "democracyhealth.bypass", hasPermission);
        Assertions.assertEquals(hasPermission, onlinePlayer.getPlayer().hasPermission("democracyhealth.bypass"));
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
