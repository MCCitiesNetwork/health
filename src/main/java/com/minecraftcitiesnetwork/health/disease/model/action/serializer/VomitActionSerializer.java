package com.minecraftcitiesnetwork.health.disease.model.action.serializer;

import com.minecraftcitiesnetwork.health.utils.model.ReadOnlySerializer;
import io.papermc.paper.util.Tick;
import org.bukkit.Material;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.serialize.SerializationException;
import com.minecraftcitiesnetwork.health.disease.model.action.VomitAction;

import java.lang.reflect.Type;
import java.time.Duration;
import java.util.List;

public class VomitActionSerializer extends ReadOnlySerializer<VomitAction> {

    private static final String KEY_ITEMS = "items";
    private static final String KEY_COUNT = "count";
    private static final String KEY_DESPAWN = "despawn";

    private static final int DEFAULT_COUNT = 15;
    private static final Duration DEFAULT_DESPAWN = Duration.ofSeconds(2);

    @Override
    public VomitAction deserialize(Type type, ConfigurationNode node) throws SerializationException {
        List<Material> items = node.node(KEY_ITEMS).getList(Material.class);
        if (items == null || items.isEmpty()) {
            throw new SerializationException("Missing or empty 'items' for VOMIT action!");
        }
        int count = node.node(KEY_COUNT).getInt(DEFAULT_COUNT);
        if (count <= 0) {
            throw new SerializationException("Invalid count: " + count);
        }
        int despawnTicks = Tick.tick().fromDuration(node.node(KEY_DESPAWN).get(Duration.class, DEFAULT_DESPAWN));
        int interval = ActionSerializer.getInterval(node);
        return new VomitAction(interval, items, count, despawnTicks);
    }
}
