package com.minecraftcitiesnetwork.health.utils.model;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.serialize.SerializationException;

import java.lang.reflect.Type;

/** Reads MiniMessage text. */
public class ComponentSerializer extends ReadOnlySerializer<Component> {

    @Override
    public Component deserialize(Type type, ConfigurationNode node) throws SerializationException {
        if (node.isNull()) {
            return null;
        }
        String s = node.getString();
        if (s == null) {
            return null;
        }
        try {
            return MiniMessage.miniMessage().deserialize(s);
        } catch (Exception ex) {
            throw new SerializationException(ex);
        }
    }
}
