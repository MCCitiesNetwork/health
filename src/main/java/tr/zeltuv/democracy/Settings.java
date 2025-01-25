package tr.zeltuv.democracy;

import io.papermc.paper.util.Tick;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Required;
import org.spongepowered.configurate.objectmapping.meta.Setting;

import java.time.Duration;
import java.time.temporal.ChronoUnit;

@ConfigSerializable
public record Settings(
        @Setting @Required DatabaseSettings databaseSettings,
        @Setting @Required int savePeriodSeconds,
        @Setting String generalInfectionDiseaseId,
        @Setting @Required int washBasinEffectiveDuration
) {

    public long savePeriodTicks() {
        return Tick.tick().fromDuration(Duration.of(this.savePeriodSeconds, ChronoUnit.SECONDS));
    }

}
