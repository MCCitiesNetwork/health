package com.minecraftcitiesnetwork.health.disease.model.action.serializer;

import org.bukkit.Material;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.serialize.SerializationException;
import org.spongepowered.configurate.serialize.TypeSerializer;
import com.minecraftcitiesnetwork.health.disease.model.action.ActionType;
import com.minecraftcitiesnetwork.health.disease.model.action.VomitAction;

import java.lang.reflect.Type;
import java.util.List;

public class VomitActionSerializer implements TypeSerializer<VomitAction> {

    private static final String KEY_ITEMS = "items";
    private static final String KEY_COUNT = "count";
    private static final String KEY_DESPAWN_TICKS = "despawn-ticks";

    private static final int DEFAULT_COUNT = 15;
    private static final int DEFAULT_DESPAWN_TICKS = 40;

    @Override
    public VomitAction deserialize(Type type, ConfigurationNode node) throws SerializationException {
        ActionSerializer.ensureActionType(ActionType.VOMIT, node);
        List<Material> items = node.node(KEY_ITEMS).getList(Material.class);
        if (items == null || items.isEmpty()) {
            throw new SerializationException("Missing or empty 'items' for VOMIT action!");
        }
        int count = node.node(KEY_COUNT).getInt(DEFAULT_COUNT);
        if (count <= 0) {
            throw new SerializationException("Invalid count: " + count);
        }
        int despawnTicks = node.node(KEY_DESPAWN_TICKS).getInt(DEFAULT_DESPAWN_TICKS);
        if (despawnTicks < 0) {
            throw new SerializationException("Invalid despawn-ticks: " + despawnTicks);
        }
        int interval = ActionSerializer.getInterval(node);
        return new VomitAction(interval, items, count, despawnTicks);
    }

    @Override
    public void serialize(Type type, @Nullable VomitAction obj, ConfigurationNode node)
            throws SerializationException {
        if (obj == null) {
            ActionSerializer.clear(node);
            return;
        }
        ActionSerializer.serialize(obj, node);
        node.node(KEY_ITEMS).setList(Material.class, obj.getItems());
        node.node(KEY_COUNT).set(obj.getCount());
        node.node(KEY_DESPAWN_TICKS).set(obj.getDespawnTicks());
    }
}
