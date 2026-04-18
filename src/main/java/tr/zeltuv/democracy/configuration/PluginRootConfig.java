package tr.zeltuv.democracy.configuration;

import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Required;
import org.spongepowered.configurate.objectmapping.meta.Setting;

import javax.annotation.Nullable;

import java.util.List;
import java.util.Map;

/**
 * Root mapping for {@code configuration.yml}, loaded via Configurate object mapping.
 */
@ConfigSerializable
public record PluginRootConfig(
        @Setting @Required Scope scope,
        @Setting @Required Placeholders placeholders,
        @Setting @Required Temperature temperature,
        @Setting @Required Disease disease
) {

    @ConfigSerializable
    public record Scope(
            @Setting @Required List<String> disabledWorlds,
            @Setting @Required Map<String, List<String>> disabledRegions
    ) {
        public Scope {
            disabledWorlds = disabledWorlds == null ? List.of() : List.copyOf(disabledWorlds);
            disabledRegions = disabledRegions == null ? Map.of() : Map.copyOf(disabledRegions);
        }
    }

    @ConfigSerializable
    public record Placeholders(
            @Setting @Required String none
    ) {
    }

    @ConfigSerializable
    public record Temperature(
            @Setting("default") @Required double defaultTemperature,
            @Setting @Required boolean actionbar,
            @Setting @Required Map<String, Double> armor,
            @Setting("biome-offset") @Required Map<String, Double> biomeOffset,
            @Setting("biome-stay") @Required Map<String, BiomeStay> biomeStay,
            @Setting @Required double nether,
            @Setting @Required Environment environment
    ) {
        public Temperature {
            armor = armor == null ? Map.of() : Map.copyOf(armor);
            biomeOffset = biomeOffset == null ? Map.of() : Map.copyOf(biomeOffset);
            biomeStay = biomeStay == null ? Map.of() : Map.copyOf(biomeStay);
        }
    }

    @ConfigSerializable
    public record BiomeStay(
            @Setting("interval-seconds") @Required int intervalSeconds,
            @Setting @Required double temperature
    ) {
    }

    @ConfigSerializable
    public record Environment(
            @Setting @Required Lava lava,
            @Setting @Required OutHouseEffect night,
            @Setting @Required OutHouseEffect rain,
            @Setting @Required Campfire campfire
    ) {
    }

    @ConfigSerializable
    public record Lava(
            @Setting @Required double hold,
            @Setting @Required double near
    ) {
    }

    @ConfigSerializable
    public record OutHouseEffect(
            @Setting("out-house") @Required double outHouse
    ) {
    }

    @ConfigSerializable
    public record Campfire(
            @Setting @Required double distance,
            @Setting @Required double temp
    ) {
    }

    @ConfigSerializable
    public record Disease(
            @Setting("wash-basin-effective-seconds") @Required int washBasinEffectiveSeconds,
            @Setting("general-infection-disease-id") @Nullable String generalInfectionDiseaseId
    ) {
    }
}
