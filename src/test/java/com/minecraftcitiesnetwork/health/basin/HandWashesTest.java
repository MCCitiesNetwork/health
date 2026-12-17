package com.minecraftcitiesnetwork.health.basin;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

class HandWashesTest {

    private final HandWashes handWashes = new HandWashes();
    private final UUID player = UUID.randomUUID();
    private final Instant now = Instant.parse("2026-12-17T12:00:00Z");

    @Test
    void aPlayerWhoNeverWashedHasNotWashed() {
        Assertions.assertFalse(this.handWashes.washedSince(this.player, this.now.minusSeconds(60)));
    }

    @Test
    void aWashCountsFromTheMomentItHappened() {
        this.handWashes.washed(this.player, this.now);

        Assertions.assertTrue(this.handWashes.washedSince(this.player, this.now));
        Assertions.assertFalse(this.handWashes.washedSince(this.player, this.now.plusMillis(1)));
    }

    @Test
    void aWashIsOnlyTheirs() {
        this.handWashes.washed(this.player, this.now);

        Assertions.assertFalse(this.handWashes.washedSince(UUID.randomUUID(), this.now.minusSeconds(60)));
    }
}
