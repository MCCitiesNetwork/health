package com.minecraftcitiesnetwork.health.basin;

import org.jetbrains.annotations.NotNull;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * When each player last washed their hands. It lasts as long as the plugin, so a reload or a relog does not leave a
 * medic who has just washed counted as unwashed.
 */
public final class HandWashes {

    private final Map<UUID, Instant> lastWashes = new HashMap<>();

    public void washed(@NotNull UUID player, @NotNull Instant at) {
        this.lastWashes.put(player, at);
    }

    /** @return whether the player has washed at or after {@code since} */
    public boolean washedSince(@NotNull UUID player, @NotNull Instant since) {
        Instant last = this.lastWashes.get(player);
        return last != null && !last.isBefore(since);
    }
}
