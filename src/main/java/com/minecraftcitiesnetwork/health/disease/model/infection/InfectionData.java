package com.minecraftcitiesnetwork.health.disease.model.infection;

import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Required;
import org.spongepowered.configurate.objectmapping.meta.Setting;
import org.jetbrains.annotations.NotNull;

import java.time.Duration;
import java.util.List;

/**
 * Disease infection settings.
 *
 * <p>Semantics:
 * <ul>
 *   <li>{@code infection-chance-percent} - whole percent (0-100) applied <b>per check</b>. The
 *       roll only occurs when the player meets at least one of the {@code infection-criterion}
 *       conditions during the check.</li>
 *   <li>{@code check-interval} - how often this disease re-evaluates infection criteria for a
 *       given player. Accepts duration strings (e.g. {@code "1s"}, {@code "30m"},
 *       {@code "20t"}). Defaults to {@code 1s} when omitted.</li>
 * </ul>
 */
@ConfigSerializable
public record InfectionData(
        @Setting @Required double infectionChancePercent,
        @Setting @NotNull Duration checkInterval,
        @Setting @Required @NotNull List<InfectionCriteriaData> infectionCriterion) {

    /**
     * Default check interval applied when {@code check-interval} is absent. Matches the historical
     * behavior where infection criteria were re-evaluated once per second on the global player
     * tick.
     */
    public static final Duration DEFAULT_CHECK_INTERVAL = Duration.ofSeconds(1);

    public InfectionData {
        checkInterval = checkInterval == null ? DEFAULT_CHECK_INTERVAL : checkInterval;
        infectionCriterion = List.copyOf(infectionCriterion);
    }
}
