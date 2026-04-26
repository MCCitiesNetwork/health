package com.minecraftcitiesnetwork.health.disease.model.action.serializer;

import io.papermc.paper.util.Tick;
import org.bukkit.Material;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.serialize.SerializationException;
import org.spongepowered.configurate.serialize.TypeSerializer;
import com.minecraftcitiesnetwork.health.disease.model.action.ActionType;
import com.minecraftcitiesnetwork.health.disease.model.action.VomitAction;
import com.minecraftcitiesnetwork.health.utils.DurationParser;

import java.lang.reflect.Type;
import java.util.List;

public class VomitActionSerializer implements TypeSerializer<VomitAction> {

    private static final String KEY_ITEMS = "items";
    private static final String KEY_COUNT = "count";
    private static final String KEY_DESPAWN = "despawn";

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
        int despawnTicks = readDespawnTicks(node);
        int interval = ActionSerializer.getInterval(node);
        return new VomitAction(interval, items, count, despawnTicks);
    }

    private static int readDespawnTicks(ConfigurationNode node) throws SerializationException {
        ConfigurationNode despawnNode = node.node(KEY_DESPAWN);
        String stringValue = despawnNode.getString();
        if (stringValue == null || stringValue.isBlank()) {
            return DEFAULT_DESPAWN_TICKS;
        }
        try {
            int ticks = Tick.tick().fromDuration(DurationParser.parse(stringValue.trim()));
            if (ticks < 0) {
                throw new SerializationException("Invalid despawn duration: " + stringValue);
            }
            return ticks;
        } catch (IllegalArgumentException ex) {
            SerializationException wrapped = new SerializationException(
                    "Invalid despawn '" + stringValue + "'. Use a duration string like '2s' or '40t'.");
            wrapped.initCause(ex);
            throw wrapped;
        }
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
        node.node(KEY_DESPAWN).set(obj.getDespawnTicks() + "t");
    }
}
