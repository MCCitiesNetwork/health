package com.minecraftcitiesnetwork.health;

import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.Sound;
import org.bukkit.block.Biome;
import org.bukkit.entity.EntityType;
import org.bukkit.event.entity.EntityDamageEvent;
import com.minecraftcitiesnetwork.health.disease.VaccineModelData;
import com.minecraftcitiesnetwork.health.disease.model.DiseaseModelData;
import com.minecraftcitiesnetwork.health.disease.model.ItemTreatmentModelData;
import com.minecraftcitiesnetwork.health.disease.model.SideEffectCause;
import com.minecraftcitiesnetwork.health.disease.model.SideEffectData;
import com.minecraftcitiesnetwork.health.disease.model.SymptomData;
import com.minecraftcitiesnetwork.health.disease.model.SymptomModelData;
import com.minecraftcitiesnetwork.health.disease.model.TransmissionData;
import com.minecraftcitiesnetwork.health.disease.model.action.Action;
import com.minecraftcitiesnetwork.health.disease.model.action.CommandAction;
import com.minecraftcitiesnetwork.health.disease.model.action.DamageAction;
import com.minecraftcitiesnetwork.health.disease.model.action.GlowAction;
import com.minecraftcitiesnetwork.health.disease.model.action.PotionEffectAction;
import com.minecraftcitiesnetwork.health.disease.model.action.VomitAction;
import com.minecraftcitiesnetwork.health.disease.model.infection.BiomeData;
import com.minecraftcitiesnetwork.health.disease.model.infection.ConsumptionData;
import com.minecraftcitiesnetwork.health.disease.model.infection.DamageData;
import com.minecraftcitiesnetwork.health.disease.model.infection.EntityProximityData;
import com.minecraftcitiesnetwork.health.disease.model.infection.InfectionCriteriaData;
import com.minecraftcitiesnetwork.health.disease.model.infection.InfectionData;
import com.minecraftcitiesnetwork.health.disease.model.infection.MobDamageData;
import com.minecraftcitiesnetwork.health.disease.model.infection.TemperatureData;
import com.minecraftcitiesnetwork.health.utils.model.ComparisonOperator;
import com.minecraftcitiesnetwork.health.utils.model.PotionData;
import com.minecraftcitiesnetwork.health.utils.model.SoundData;
import org.jetbrains.annotations.NotNull;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public class DummyData {

    private DummyData() {
    }

    /** Sample biomes for generated example disease criteria. */
    @NotNull
    private static Set<Biome> exampleBiomesForDummyData() {
        Registry<Biome> registry = RegistryAccess.registryAccess().getRegistry(RegistryKey.BIOME);
        Biome jungle = Objects.requireNonNull(registry.get(NamespacedKey.minecraft("jungle")), "minecraft:jungle");
        Biome mushroomFields = Objects.requireNonNull(registry.get(NamespacedKey.minecraft("mushroom_fields")),
                "minecraft:mushroom_fields");
        return Set.of(jungle, mushroomFields);
    }

    @NotNull
    public static DiseaseModelData generateDiseaseData() {
        return new DiseaseModelData(
                "dummy",
                Component.text("dummy", NamedTextColor.WHITE),
                Component.text("dummy description", NamedTextColor.GRAY),
                Component.text("dummy cure", NamedTextColor.GREEN),
                Component.text("dummy infection", NamedTextColor.RED),
                generateInfectionData(),
                generateTransmissionData(),
                List.of(new SymptomData("dummy-symptom", 2.5))
        );
    }

    @NotNull
    public static SymptomModelData generateSymptomData() {
        return new SymptomModelData("dummy-symptom",
                Component.text("Dummy Symptom"),
                Component.text("dummy-message"),
                generateActions(),
                generateSounds());
    }

    @NotNull
    public static List<SoundData> generateSounds() {
        SoundData s1 = new SoundData(Duration.ofMillis(150), Sound.BLOCK_LAVA_AMBIENT, 0.5f, 0.5f);
        SoundData s2 = new SoundData(Duration.ofMillis(250), Sound.BLOCK_LAVA_POP, 0.0f, 0.0f);
        return List.of(s1, s2);
    }

    @NotNull
    public static List<Action> generateActions() {
        CommandAction commandAction = new CommandAction(1, List.of("icanhasbukkit"));
        DamageAction damageAction = new DamageAction(2, 5.5);
        PotionEffectAction effectAction = new PotionEffectAction(3, generatePotionData());
        GlowAction glowAction = new GlowAction(-1, NamedTextColor.RED, 0);
        VomitAction vomitAction = new VomitAction(120, List.of(Material.SOUL_SAND), 15, 40);
        return List.of(commandAction, damageAction, effectAction, glowAction, vomitAction);
    }

    @NotNull
    public static TransmissionData generateTransmissionData() {
        return new TransmissionData(5, 10);
    }

    public static @NotNull InfectionData generateInfectionData() {
        return new InfectionData(12.5, Duration.ofSeconds(1), generateCriteriaData());
    }

    @NotNull
    public static List<InfectionCriteriaData> generateCriteriaData() {
        BiomeData biomeData = new BiomeData(exampleBiomesForDummyData());
        ConsumptionData consumptionData = new ConsumptionData(Set.of(Material.CHICKEN, Material.RABBIT), Set.of("pancake"));
        DamageData damageData = new DamageData(Map.of(EntityDamageEvent.DamageCause.FIRE, 3D));
        EntityProximityData proximityData = new EntityProximityData(Map.of(EntityType.ZOMBIE, 7));
        MobDamageData mobDamageData = new MobDamageData(Set.of(EntityType.MAGMA_CUBE), 4D);
        TemperatureData temperatureData = new TemperatureData(38, ComparisonOperator.GREATER_THAN_OR_EQUAL);
        return List.of(biomeData, consumptionData, damageData, proximityData, mobDamageData, temperatureData);
    }

    @NotNull
    public static PotionData generatePotionData() {
        return new PotionData(
                Registry.POTION_EFFECT_TYPE.get(NamespacedKey.minecraft("nausea")),
                Duration.ofSeconds(4),
                5,
                true
        );
    }

    @NotNull
    public static ItemTreatmentModelData generateItemTreatmentData() {
        return new ItemTreatmentModelData(
                "item-treatment",
                Component.text("item treatment"),
                "health:item-cure",
                List.of("disease-1", "disease-2"),
                generateSideEffectData(),
                List.of("say %treater% was treated by %player%"),
                true,
                true,
                0.7,
                50,
                null,
                Map.of());
    }

    @NotNull
    public static List<SideEffectData> generateSideEffectData() {
        return List.of(
                new SideEffectData("dummy-symptom", Duration.ofSeconds(1), 2.5, SideEffectCause.MISDIAGNOSIS),
                new SideEffectData("dummy-symptom", Duration.ofSeconds(1), 2.5, SideEffectCause.UNAVOIDABLE)
        );
    }

    @NotNull
    public static VaccineModelData generateVaccineData() {
        return new VaccineModelData(
                "dummy-vaccine",
                Component.text("Dummy Vaccine"),
                "health:dummy-vaccine",
                true,
                true,
                List.of("dummy-disease"),
                20,
                Duration.ofSeconds(1000)
        );
    }

}
