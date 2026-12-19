package com.minecraftcitiesnetwork.health.disease.model.action.serializer;

import com.minecraftcitiesnetwork.health.utils.model.ReadOnlySerializer;
import net.kyori.adventure.text.format.NamedTextColor;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.serialize.SerializationException;
import com.minecraftcitiesnetwork.health.disease.model.action.GlowAction;

import java.lang.reflect.Type;

public class GlowActionSerializer extends ReadOnlySerializer<GlowAction> {

    private static final String KEY_COLOUR = "colour";
    private static final String KEY_PRIORITY = "priority";
    private static final int DEFAULT_PRIORITY = 0;

    @Override
    public GlowAction deserialize(Type type, ConfigurationNode node) throws SerializationException {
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
}
