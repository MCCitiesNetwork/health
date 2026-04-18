package tr.zeltuv.democracy.configuration;

import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Required;
import org.spongepowered.configurate.objectmapping.meta.Setting;

import javax.annotation.Nullable;

@ConfigSerializable
public record DiseaseSettings(
        @Setting("wash-basin-effective-seconds") @Required int washBasinEffectiveSeconds,
        @Setting("general-infection-disease-id") @Nullable String generalInfectionDiseaseId
) {
}
