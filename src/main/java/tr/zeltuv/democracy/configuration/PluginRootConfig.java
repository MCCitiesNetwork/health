package tr.zeltuv.democracy.configuration;

import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Setting;

import javax.annotation.Nullable;

import java.util.List;
import java.util.Map;

/**
 * Root mapping for {@code configuration.yml}, loaded via Configurate object mapping.
 */
@ConfigSerializable
public record PluginRootConfig(
        @Setting Scope scope,
        @Setting Placeholders placeholders,
        @Setting Temperature temperature,
        @Setting Disease disease
) {

    @ConfigSerializable
    public record Scope(
            @Setting List<String> disabledWorlds,
            @Setting Map<String, List<String>> disabledRegions
    ) {
        public Scope {
            disabledWorlds = disabledWorlds == null ? List.of() : List.copyOf(disabledWorlds);
            disabledRegions = disabledRegions == null ? Map.of() : Map.copyOf(disabledRegions);
        }
    }

    @ConfigSerializable
    public record Placeholders(
            @Setting String none
    ) {
    }

    @ConfigSerializable
    public record Temperature(
            @Setting("default") double defaultTemperature,
            @Setting boolean actionbar,
            @Setting Map<String, Double> armor,
            @Setting("biome-offset") Map<String, Double> biomeOffset,
            @Setting("biome-stay") Map<String, BiomeStay> biomeStay,
            @Setting double nether,
            @Setting Environment environment
    ) {
        public Temperature {
            armor = armor == null ? Map.of() : Map.copyOf(armor);
            biomeOffset = biomeOffset == null ? Map.of() : Map.copyOf(biomeOffset);
            biomeStay = biomeStay == null ? Map.of() : Map.copyOf(biomeStay);
        }
    }

    @ConfigSerializable
    public record BiomeStay(
            @Setting("interval-seconds") int intervalSeconds,
            @Setting double temperature
    ) {
    }

    @ConfigSerializable
    public record Environment(
            @Setting Lava lava,
            @Setting OutHouseEffect night,
            @Setting OutHouseEffect rain,
            @Setting Campfire campfire
    ) {
    }

    @ConfigSerializable
    public record Lava(
            @Setting double hold,
            @Setting double near
    ) {
    }

    @ConfigSerializable
    public record OutHouseEffect(
            @Setting("out-house") double outHouse
    ) {
    }

    @ConfigSerializable
    public record Campfire(
            @Setting double distance,
            @Setting double temp
    ) {
    }

    @ConfigSerializable
    public record Disease(
            @Setting("wash-basin-effective-seconds") int washBasinEffectiveSeconds,
            @Setting("general-infection-disease-id") @Nullable String generalInfectionDiseaseId
    ) {
    }
}
