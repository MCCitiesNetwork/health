package com.minecraftcitiesnetwork.health.disease.model.action.serializer;

import net.kyori.adventure.text.format.NamedTextColor;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.serialize.SerializationException;
import org.spongepowered.configurate.serialize.TypeSerializer;
import com.minecraftcitiesnetwork.health.disease.model.action.ActionType;
import com.minecraftcitiesnetwork.health.disease.model.action.GlowAction;

import java.lang.reflect.Type;

public class GlowActionSerializer implements TypeSerializer<GlowAction> {

    private static final String KEY_COLOUR = "colour";
    private static final String KEY_PRIORITY = "priority";
    private static final int DEFAULT_PRIORITY = 0;

    @Override
    public GlowAction deserialize(Type type, ConfigurationNode node) throws SerializationException {
        ActionSerializer.ensureActionType(ActionType.GLOW, node);
        String colourName = node.node(KEY_COLOUR).getString();
        if (colourName == null || colourName.isBlank()) {
            throw new SerializationException("Missing colour!");
        }
        NamedTextColor colour = NamedTextColor.NAMES.value(colourName.toLowerCase());
        if (colour == null) {
            throw new SerializationException(
                    "Unknown colour '" + colourName + "'. Valid values: " + NamedTextColor.NAMES.keys()
            );
        }
        int priority = node.node(KEY_PRIORITY).getInt(DEFAULT_PRIORITY);
        int interval = ActionSerializer.getInterval(node);
        return new GlowAction(interval, colour, priority);
    }

    @Override
    public void serialize(Type type, @Nullable GlowAction obj, ConfigurationNode node)
            throws SerializationException {
        if (obj == null) {
            ActionSerializer.clear(node);
            return;
        }
        ActionSerializer.serialize(obj, node);
        node.node(KEY_COLOUR).set(NamedTextColor.NAMES.key(obj.getColour()).toUpperCase());
        node.node(KEY_PRIORITY).set(obj.getPriority());
    }
}
