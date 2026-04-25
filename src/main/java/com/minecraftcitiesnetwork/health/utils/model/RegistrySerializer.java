package com.minecraftcitiesnetwork.health.utils.model;

import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import net.kyori.adventure.key.Key;
import org.bukkit.Keyed;
import org.bukkit.Registry;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.serialize.SerializationException;
import org.spongepowered.configurate.serialize.TypeSerializer;

import java.lang.reflect.Type;
import java.util.Locale;

public class RegistrySerializer<T extends Keyed> implements TypeSerializer<T> {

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
        return this.registry.get(Key.key(key.toLowerCase(Locale.ENGLISH)));
    }

    @Override
    public void serialize(Type type,
                          @Nullable T obj,
                          ConfigurationNode node) throws SerializationException {
        if (obj == null) {
            node.set(String.class, null);
            return;
        }
        node.set(obj.key().toString().toLowerCase(Locale.ENGLISH));
    }
}
