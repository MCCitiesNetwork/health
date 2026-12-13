package com.minecraftcitiesnetwork.health.utils.model;

import io.papermc.paper.registry.RegistryKey;
import net.kyori.adventure.text.Component;
import org.bukkit.Sound;
import org.bukkit.block.Biome;
import org.bukkit.potion.PotionEffectType;
import org.spongepowered.configurate.serialize.TypeSerializerCollection;
import com.minecraftcitiesnetwork.health.disease.model.SideEffectData;
import com.minecraftcitiesnetwork.health.disease.model.SideEffectDataSerializer;
import com.minecraftcitiesnetwork.health.disease.model.action.Action;
import com.minecraftcitiesnetwork.health.disease.model.action.serializer.ActionSerializer;
import com.minecraftcitiesnetwork.health.disease.model.infection.InfectionCriteriaData;
import com.minecraftcitiesnetwork.health.disease.model.infection.serializer.InfectionCriteriaDataSerializer;

import java.time.Duration;

public class Serializers {

    private Serializers() {

    }

    public static TypeSerializerCollection createDefaults() {
        return TypeSerializerCollection.defaults().childBuilder()
                // POJOs
                .register(Component.class, new ComponentSerializer())
                .registerExact(ComparisonOperator.class, new ComparisonOperatorSerializer())
                .registerExact(Duration.class, new DurationSerializer())
                .registerExact(SideEffectData.class, new SideEffectDataSerializer())
                .register(Sound.class, RegistrySerializer.create(RegistryKey.SOUND_EVENT))
                .register(PotionEffectType.class, RegistrySerializer.create(RegistryKey.MOB_EFFECT))
                .register(Biome.class, RegistrySerializer.create(RegistryKey.BIOME))

                // Actions
                .register(Action.class, new ActionSerializer())

                // InfectionCriteria
                .registerExact(InfectionCriteriaData.class, new InfectionCriteriaDataSerializer())
                .build();
    }

}
