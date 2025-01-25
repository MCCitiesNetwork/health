package tr.zeltuv.democracy.disease;

import net.kyori.adventure.key.KeyPattern;
import net.kyori.adventure.text.Component;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Required;
import org.spongepowered.configurate.objectmapping.meta.Setting;

import javax.annotation.Nonnull;
import java.time.Duration;
import java.util.List;

@ConfigSerializable
public record VaccineModelData(
        @Setting @Required @Nonnull @KeyPattern String id,
        @Setting @Required @Nonnull Component name,
        @Setting("itemsadder-id") @Required @Nonnull String itemsadderId,
        @Setting @Required @Nonnull List<String> protectedDiseases,
        @Setting @Required double protectionRatePercent,
        @Setting @Required long protectionLength
) {

    public VaccineModelData(@KeyPattern @Nonnull String id,
                            @Nonnull Component name,
                            @Nonnull String itemsadderId,
                            @Nonnull List<String> protectedDiseases,
                            double protectionRatePercent,
                            long protectionLength) {
        this.id = id;
        this.name = name;
        this.itemsadderId = itemsadderId;
        this.protectedDiseases = List.copyOf(protectedDiseases);
        this.protectionRatePercent = protectionRatePercent;
        this.protectionLength = protectionLength;
    }

    @Nonnull
    public Duration protectionLengthDuration() {
        return Duration.ofSeconds(this.protectionLength);
    }

}
