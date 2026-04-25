package com.minecraftcitiesnetwork.health.disease.model.infection.serializer;

import io.leangen.geantyref.TypeToken;
import org.bukkit.Material;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.serialize.SerializationException;
import org.spongepowered.configurate.serialize.TypeSerializer;
import com.minecraftcitiesnetwork.health.disease.infection.DefaultInfectionCriteria;
import com.minecraftcitiesnetwork.health.disease.model.infection.ConsumptionData;

import java.lang.reflect.Type;
import java.util.Collections;
import java.util.List;
import java.util.Set;

public class ConsumptionDataSerializer implements TypeSerializer<ConsumptionData> {

    private static final TypeToken<Set<Material>> MATERIAL_SET_TYPE = new TypeToken<>() {};
    private static final TypeToken<Set<String>> STRING_SET_TYPE = new TypeToken<>() {};

    private static final String KEY_ITEMS = "minecraft-items";
    private static final String KEY_NEXO_ITEMS = "nexo-items";

    @Override
    public ConsumptionData deserialize(Type type, ConfigurationNode node) throws SerializationException {
        InfectionCriteriaDataSerializer.ensureCriteriaType(DefaultInfectionCriteria.CONSUMPTION, node);
        List<Material> materials = node.node(KEY_ITEMS).getList(Material.class);
        List<String> nexoIds = node.node(KEY_NEXO_ITEMS).getList(String.class);

        Set<Material> items = (materials != null) ? Set.copyOf(materials) : Collections.emptySet();
        Set<String> nexoItems = (nexoIds != null) ? Set.copyOf(nexoIds) : Collections.emptySet();

        if (items.isEmpty() && nexoItems.isEmpty()) {
            throw new SerializationException("At least one of 'minecraft-items' or 'nexo-items' must be non-empty!");
        }
        return new ConsumptionData(items, nexoItems);
    }

    @Override
    public void serialize(Type type, @Nullable ConsumptionData obj, ConfigurationNode node)
            throws SerializationException {
        if (obj == null) {
            InfectionCriteriaDataSerializer.clear(node);
            node.removeChild(KEY_ITEMS);
            node.removeChild(KEY_NEXO_ITEMS);
            return;
        }
        node.node(InfectionCriteriaDataSerializer.KEY_CRITERIA_TYPE, DefaultInfectionCriteria.CONSUMPTION);
        if (!obj.items().isEmpty()) {
            node.node(KEY_ITEMS).set(MATERIAL_SET_TYPE, obj.items());
        }
        if (!obj.nexoItems().isEmpty()) {
            node.node(KEY_NEXO_ITEMS).set(STRING_SET_TYPE, obj.nexoItems());
        }
    }
}
