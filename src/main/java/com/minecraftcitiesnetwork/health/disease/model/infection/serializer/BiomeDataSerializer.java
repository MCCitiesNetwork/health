package com.minecraftcitiesnetwork.health.disease.model.infection.serializer;

import com.minecraftcitiesnetwork.health.utils.model.ReadOnlySerializer;
import org.bukkit.block.Biome;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.serialize.SerializationException;
import com.minecraftcitiesnetwork.health.disease.model.infection.BiomeData;

import java.lang.reflect.Type;
import java.util.List;
import java.util.Set;

public class BiomeDataSerializer extends ReadOnlySerializer<BiomeData> {

    private static final String KEY_ALLOWED_BIOMES = "allowed-biomes";


    @Override
    public BiomeData deserialize(Type type, ConfigurationNode node) throws SerializationException {
        List<Biome> allowedBiomes = node.node(KEY_ALLOWED_BIOMES).getList(Biome.class);
        if (allowedBiomes == null || allowedBiomes.isEmpty()) {
            throw new SerializationException("Allowed biomes is empty!");
        }
        return new BiomeData(Set.copyOf(allowedBiomes));
    }
}
