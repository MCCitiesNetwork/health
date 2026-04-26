package com.minecraftcitiesnetwork.health.disease.model.infection;

import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Required;
import org.spongepowered.configurate.objectmapping.meta.Setting;
import com.minecraftcitiesnetwork.health.utils.DurationParser;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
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
        @Setting("check-interval") @Nullable String checkIntervalRaw,
        @Setting @Required @Nonnull List<InfectionCriteriaData> infectionCriterion) {

    /**
     * Default check interval applied when {@code check-interval} is absent. Matches the historical
     * behavior where infection criteria were re-evaluated once per second on the global player
     * tick.
     */
    public static final Duration DEFAULT_CHECK_INTERVAL = Duration.ofSeconds(1);

    public InfectionData(double infectionChancePercent,
                         @Nullable String checkIntervalRaw,
                         @Nonnull List<InfectionCriteriaData> infectionCriterion) {
        this.infectionChancePercent = infectionChancePercent;
        this.checkIntervalRaw = checkIntervalRaw;
        this.infectionCriterion = List.copyOf(infectionCriterion);
    }

    /** Convenience constructor that defaults {@code checkIntervalRaw} to {@code null}. */
    public InfectionData(double infectionChancePercent,
                         @Nonnull List<InfectionCriteriaData> infectionCriterion) {
        this(infectionChancePercent, null, infectionCriterion);
    }

    /**
     * Returns the disease's per-check infection cadence. {@code infection-chance-percent} is
     * applied each time this interval elapses.
     */
    @Nonnull
    public Duration checkInterval() {
        return DurationParser.parseOrFallback(this.checkIntervalRaw, DEFAULT_CHECK_INTERVAL);
    }

}
