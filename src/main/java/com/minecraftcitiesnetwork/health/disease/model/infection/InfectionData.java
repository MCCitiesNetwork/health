package com.minecraftcitiesnetwork.health.disease.model.infection;

import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Required;
import org.spongepowered.configurate.objectmapping.meta.Setting;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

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
        @Setting("check-interval") @Nullable Duration checkIntervalSetting,
        @Setting @Required @NotNull List<InfectionCriteriaData> infectionCriterion) {

    /**
     * Default check interval applied when {@code check-interval} is absent. Matches the historical
     * behavior where infection criteria were re-evaluated once per second on the global player
     * tick.
     */
    public static final Duration DEFAULT_CHECK_INTERVAL = Duration.ofSeconds(1);

    public InfectionData(double infectionChancePercent,
                         @Nullable Duration checkIntervalSetting,
                         @NotNull List<InfectionCriteriaData> infectionCriterion) {
        this.infectionChancePercent = infectionChancePercent;
        this.checkIntervalSetting = checkIntervalSetting;
        this.infectionCriterion = List.copyOf(infectionCriterion);
    }

    /** Convenience constructor that defaults the check interval to {@code null}. */
    public InfectionData(double infectionChancePercent,
                         @NotNull List<InfectionCriteriaData> infectionCriterion) {
        this(infectionChancePercent, null, infectionCriterion);
    }

    /**
     * Returns the disease's per-check infection cadence. {@code infection-chance-percent} is
     * applied each time this interval elapses.
     */
    @NotNull
    public Duration checkInterval() {
        return this.checkIntervalSetting == null ? DEFAULT_CHECK_INTERVAL : this.checkIntervalSetting;
    }

}
