package com.minecraftcitiesnetwork.health.disease.model.action.serializer;

import com.minecraftcitiesnetwork.health.utils.model.ReadOnlySerializer;
import io.papermc.paper.util.Tick;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.serialize.SerializationException;
import org.spongepowered.configurate.serialize.TypeSerializer;
import com.minecraftcitiesnetwork.health.disease.model.action.Action;
import com.minecraftcitiesnetwork.health.disease.model.action.ActionType;
import com.minecraftcitiesnetwork.health.utils.DurationParser;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Type;
import java.util.Map;

public class ActionSerializer extends ReadOnlySerializer<Action> {

    private static final String KEY_INTERVAL = "interval";
    private static final String KEY_ACTION_TYPE = "type";

    private final Map<ActionType, TypeSerializer<? extends Action>> serializers = Map.of(
            ActionType.DAMAGE, new DamageActionSerializer(),
            ActionType.COMMAND, new CommandActionSerializer(),
            ActionType.POTION_EFFECT, new PotionEffectActionSerializer(),
            ActionType.GLOW, new GlowActionSerializer(),
            ActionType.VOMIT, new VomitActionSerializer());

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

    @Override
    public Action deserialize(Type type, ConfigurationNode node) throws SerializationException {
        ActionType actionType = node.node(KEY_ACTION_TYPE).get(ActionType.class);
        if (actionType == null) {
            throw new SerializationException("ActionType is empty!");
        }
        return this.serializers.get(actionType).deserialize(type, node);
    }
}
