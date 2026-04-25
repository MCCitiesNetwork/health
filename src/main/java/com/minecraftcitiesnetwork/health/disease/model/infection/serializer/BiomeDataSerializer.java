package com.minecraftcitiesnetwork.health.disease.model.infection.serializer;

import org.bukkit.block.Biome;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.serialize.SerializationException;
import org.spongepowered.configurate.serialize.TypeSerializer;
import com.minecraftcitiesnetwork.health.disease.model.infection.BiomeData;
import com.minecraftcitiesnetwork.health.disease.infection.DefaultInfectionCriteria;

import java.lang.reflect.Type;
import java.util.List;
import java.util.Set;

public class BiomeDataSerializer implements TypeSerializer<BiomeData> {

    private static final String KEY_ALLOWED_BIOMES = "allowed-biomes";


    @Override
    public BiomeData deserialize(Type type, ConfigurationNode node) throws SerializationException {
        InfectionCriteriaDataSerializer.ensureCriteriaType(DefaultInfectionCriteria.BIOME, node);
        List<Biome> allowedBiomes = node.node(KEY_ALLOWED_BIOMES).getList(Biome.class);
        if (allowedBiomes == null || allowedBiomes.isEmpty()) {
            throw new SerializationException("Allowed biomes is empty!");
        }
        return new BiomeData(Set.copyOf(allowedBiomes));
    }

    @Override
    public void serialize(
            Type type,
            @Nullable BiomeData obj,
            ConfigurationNode node
    ) throws SerializationException {
        if (obj == null) {
            InfectionCriteriaDataSerializer.clear(node);
            node.removeChild(KEY_ALLOWED_BIOMES);
            return;
        }
        InfectionCriteriaDataSerializer.serialize(DefaultInfectionCriteria.BIOME, node);
        node.node(KEY_ALLOWED_BIOMES).setList(Biome.class, List.copyOf(obj.allowedBiomes()));
    }
}
