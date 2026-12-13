package com.minecraftcitiesnetwork.health.disease.model.action.serializer;

import io.papermc.paper.util.Tick;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.serialize.SerializationException;
import org.spongepowered.configurate.serialize.TypeSerializer;
import com.minecraftcitiesnetwork.health.disease.model.action.Action;
import com.minecraftcitiesnetwork.health.disease.model.action.ActionType;
import com.minecraftcitiesnetwork.health.utils.DurationParser;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Type;
import java.util.EnumMap;
import java.util.Map;

public class ActionSerializer implements TypeSerializer<Action> {

    private static final String KEY_INTERVAL = "interval";
    private static final String KEY_ACTION_TYPE = "type";

    private static final String DATA = "data";

    private final Map<ActionType, TypeSerializer<? extends Action>> knownTypes;

    public ActionSerializer(@NotNull Map<ActionType, TypeSerializer<? extends Action>> knownTypes) {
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
     * Returns the interval in ticks. The string sentinel {@code "-1"} (or numeric {@code -1})
     * marks a one-shot action that runs once on apply rather than on a repeating timer; any
     * other interval must be supplied as a duration string parsed via {@link DurationParser}
     * (e.g. {@code "5s"}, {@code "20t"}).
     */
    public static int getInterval(@NotNull ConfigurationNode node) throws SerializationException {
        ConfigurationNode intervalNode = node.node(KEY_INTERVAL);
        if (intervalNode.virtual()) {
            throw new SerializationException("Missing interval!");
        }
        Object raw = intervalNode.raw();
        if (raw instanceof Number number && number.intValue() == -1) {
            return -1;
        }
        String stringValue = intervalNode.getString();
        if (stringValue == null || stringValue.isBlank()) {
            throw new SerializationException("Missing interval!");
        }
        String trimmed = stringValue.trim();
        if (trimmed.equals("-1")) {
            return -1;
        }
        try {
            int ticks = Tick.tick().fromDuration(DurationParser.parse(trimmed));
            if (ticks <= 0) {
                throw new SerializationException("Invalid interval duration: " + trimmed);
            }
            return ticks;
        } catch (IllegalArgumentException ex) {
            SerializationException wrapped = new SerializationException(
                    "Invalid interval '" + stringValue
                            + "'. Use a duration string like '1s' or '-1' for one-shot.");
            wrapped.initCause(ex);
            throw wrapped;
        }
    }


    public static void serialize(@NotNull Action action, @NotNull ConfigurationNode node)
            throws SerializationException {
        int interval = action.getInterval();
        Object out = interval == -1 ? "-1" : interval + "t";
        node.node(KEY_INTERVAL).set(out);
        node.node(KEY_ACTION_TYPE).set(action.getActionType());
    }

    public static void ensureActionType(@NotNull ActionType actionType, @NotNull ConfigurationNode node)
            throws SerializationException {
        ActionType actual = node.node(KEY_ACTION_TYPE).get(ActionType.class);
        if (actual != actionType) {
            throw new SerializationException("Expected ActionType: " + actionType + ", Got: " + actual);
        }
    }

    public static void clear(@NotNull ConfigurationNode node) {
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
