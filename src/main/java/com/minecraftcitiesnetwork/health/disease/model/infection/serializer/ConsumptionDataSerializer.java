package com.minecraftcitiesnetwork.health.disease.model.infection.serializer;

import com.minecraftcitiesnetwork.health.utils.model.ReadOnlySerializer;
import io.leangen.geantyref.TypeToken;
import org.bukkit.Material;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.serialize.SerializationException;
import com.minecraftcitiesnetwork.health.disease.model.infection.ConsumptionData;

import java.lang.reflect.Type;
import java.util.Collections;
import java.util.List;
import java.util.Set;

public class ConsumptionDataSerializer extends ReadOnlySerializer<ConsumptionData> {

    private static final TypeToken<Set<Material>> MATERIAL_SET_TYPE = new TypeToken<>() {};
    private static final TypeToken<Set<String>> STRING_SET_TYPE = new TypeToken<>() {};

    private static final String KEY_ITEMS = "minecraft-items";
    private static final String KEY_NEXO_ITEMS = "nexo-items";

    @Override
    public ConsumptionData deserialize(Type type, ConfigurationNode node) throws SerializationException {
        List<Material> materials = node.node(KEY_ITEMS).getList(Material.class);
        List<String> nexoIds = node.node(KEY_NEXO_ITEMS).getList(String.class);

        Set<Material> items = (materials != null) ? Set.copyOf(materials) : Collections.emptySet();
        Set<String> nexoItems = (nexoIds != null) ? Set.copyOf(nexoIds) : Collections.emptySet();

        if (items.isEmpty() && nexoItems.isEmpty()) {
            throw new SerializationException("At least one of 'minecraft-items' or 'nexo-items' must be non-empty!");
        }
        return new ConsumptionData(items, nexoItems);
    }
}
