package com.minecraftcitiesnetwork.health.utils.model;

import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import org.bukkit.Keyed;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.serialize.SerializationException;

import java.lang.reflect.Type;
import java.util.Locale;

public class RegistrySerializer<T extends Keyed> extends ReadOnlySerializer<T> {

    private final Registry<T> registry;

    public RegistrySerializer(Registry<T> registry) {
        this.registry = registry;
    }

    public static <T extends Keyed> RegistrySerializer<T> create(RegistryKey<T> key) {
        return new RegistrySerializer<>(RegistryAccess.registryAccess().getRegistry(key));
    }

    @Override
    public T deserialize(Type type, ConfigurationNode node) throws SerializationException {
        String key = node.getString();
        if (key == null) {
            return null;
        }
        NamespacedKey namespacedKey = NamespacedKey.fromString(key.toLowerCase(Locale.ENGLISH));
        T value = namespacedKey == null ? null : this.registry.get(namespacedKey);
        if (value == null) {
            throw new SerializationException("Unknown " + type.getTypeName() + " key: " + key);
        }
        return value;
    }
}
