package com.minecraftcitiesnetwork.health.disease.model.action.serializer;

import org.checkerframework.checker.nullness.qual.Nullable;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.serialize.SerializationException;
import org.spongepowered.configurate.serialize.TypeSerializer;
import com.minecraftcitiesnetwork.health.disease.model.action.Action;
import com.minecraftcitiesnetwork.health.disease.model.action.ActionType;

import javax.annotation.Nonnull;
import java.lang.reflect.Type;
import java.util.EnumMap;
import java.util.Map;

public class ActionSerializer implements TypeSerializer<Action> {

    private static final String KEY_INTERVAL = "interval";
    private static final String KEY_ACTION_TYPE = "type";

    private static final String DATA = "data";

    private final Map<ActionType, TypeSerializer<? extends Action>> knownTypes;

    public ActionSerializer(@Nonnull Map<ActionType, TypeSerializer<? extends Action>> knownTypes) {
        this.knownTypes = knownTypes;
    }

    public static ActionSerializer createDefault() {
        Map<ActionType, TypeSerializer<? extends Action>> knownTypes = new EnumMap<>(ActionType.class);
        knownTypes.put(ActionType.DAMAGE, new DamageActionSerializer());
        knownTypes.put(ActionType.COMMAND, new CommandActionSerializer());
        knownTypes.put(ActionType.POTION_EFFECT, new PotionEffectActionSerializer());
        knownTypes.put(ActionType.GLOW, new GlowActionSerializer());
        knownTypes.put(ActionType.VOMIT, new VomitActionSerializer());
        return new ActionSerializer(knownTypes);
    }


    /**
     * Returns the interval in ticks. -1 allows the action to run once on apply, not on a repeating timer.
     */
    public static int getInterval(@Nonnull ConfigurationNode node) throws SerializationException {
        ConfigurationNode intervalNode = node.node(KEY_INTERVAL);
        if (intervalNode.virtual()) {
            throw new SerializationException("Missing interval!");
        }
        int interval = intervalNode.getInt();
        if (interval == 0 || interval < -1) {
            throw new SerializationException("Invalid interval: " + interval + ". Use a positive number for repeating, or -1 for a one-shot apply.");
        }
        return interval;
    }


    public static void serialize(@Nonnull Action action, @Nonnull ConfigurationNode node)
            throws SerializationException {
        node.node(KEY_INTERVAL).set(action.getInterval());
        node.node(KEY_ACTION_TYPE).set(action.getActionType());
    }

    public static void ensureActionType(@Nonnull ActionType actionType, @Nonnull ConfigurationNode node)
            throws SerializationException {
        ActionType actual = node.node(KEY_ACTION_TYPE).get(ActionType.class);
        if (actual != actionType) {
            throw new SerializationException("Expected ActionType: " + actionType + ", Got: " + actual);
        }
    }

    public static void clear(@Nonnull ConfigurationNode node) {
        node.removeChild(KEY_ACTION_TYPE);
        node.removeChild(KEY_INTERVAL);
    }

    @Override
    public Action deserialize(Type type, ConfigurationNode node) throws SerializationException {
        ActionType actionType = node.node(KEY_ACTION_TYPE).get(ActionType.class);
        if (actionType == null) {
            throw new SerializationException("ActionType is empty!");
        }
        TypeSerializer<? extends Action> serializer = this.knownTypes.get(actionType);
        if (serializer == null) {
            throw new SerializationException("Unsupported ActionType: " + actionType);
        }
        return serializer.deserialize(type, node);
    }

    @Override
    @SuppressWarnings({"rawtypes", "unchecked"})
    public void serialize(Type type, @Nullable Action obj, ConfigurationNode node) throws SerializationException {
        if (obj == null) {
            clear(node);
            return;
        }
        TypeSerializer serializer = this.knownTypes.get(obj.getActionType());
        if (serializer == null) {
            throw new SerializationException("Unsupported type: " + type);
        }
        serializer.serialize(type, obj, node);
    }
}
