package com.minecraftcitiesnetwork.health.disease.infection;

import com.minecraftcitiesnetwork.health.TestState;
import com.minecraftcitiesnetwork.health.disease.model.infection.ConsumptionData;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import java.util.Set;
import org.bukkit.Material;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ConsumptionInfectionCriteriaTest {

    private static final String NEXO_COOKIE_ID = "chocolate_chip_cookie";

    private static final ConsumedItem PLAIN_COOKIE = new ConsumedItem(Material.COOKIE, null);
    private static final ConsumedItem NEXO_COOKIE = new ConsumedItem(Material.COOKIE, NEXO_COOKIE_ID);

    private TestState testState;
    private OnlinePlayer player;

    @BeforeEach
    void init() {
        this.testState = new TestState();
        this.player = this.testState.createOnlinePlayer();
    }

    @AfterEach
    void teardown() {
        this.testState.teardown();
    }

    private ConsumptionInfectionCriteria criteria(Set<Material> items, Set<String> nexoItems) {
        return new ConsumptionInfectionCriteria(new ConsumptionData(items, nexoItems));
    }

    private void consume(ConsumedItem item) {
        this.player.transientKVStore().value(ConsumptionInfectionCriteria.KEY_LAST_CONSUMED_ITEM, item);
    }

    @Test
    void aPlainCookieInfectsWhenCookieIsListed() {
        consume(PLAIN_COOKIE);

        Assertions.assertTrue(criteria(Set.of(Material.COOKIE), Set.of()).canInfect(this.player));
    }

    @Test
    void aNexoCookieDoesNotInfectWhenOnlyTheVanillaCookieIsListed() {
        consume(NEXO_COOKIE);

        Assertions.assertFalse(criteria(Set.of(Material.COOKIE), Set.of()).canInfect(this.player));
    }

    @Test
    void aNexoCookieInfectsWhenItsIdIsListed() {
        consume(NEXO_COOKIE);

        Assertions.assertTrue(criteria(Set.of(), Set.of(NEXO_COOKIE_ID)).canInfect(this.player));
    }

    @Test
    void aNexoCookieDoesNotInfectWhenADifferentNexoIdIsListed() {
        consume(NEXO_COOKIE);

        Assertions.assertFalse(criteria(Set.of(Material.COOKIE), Set.of("frosted_donut")).canInfect(this.player));
    }

    @Test
    void aPlainCookieDoesNotInfectWhenOnlyNexoIdsAreListed() {
        consume(PLAIN_COOKIE);

        Assertions.assertFalse(criteria(Set.of(), Set.of(NEXO_COOKIE_ID)).canInfect(this.player));
    }

    @Test
    void anUnlistedVanillaItemDoesNotInfect() {
        consume(new ConsumedItem(Material.BREAD, null));

        Assertions.assertFalse(criteria(Set.of(Material.COOKIE), Set.of()).canInfect(this.player));
    }

    @Test
    void aPlayerWhoHasEatenNothingIsNotInfected() {
        Assertions.assertFalse(criteria(Set.of(Material.COOKIE), Set.of()).canInfect(this.player));
    }
}
