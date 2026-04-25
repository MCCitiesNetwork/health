package com.minecraftcitiesnetwork.health.utils.model;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.key.KeyPattern;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.potion.PotionEffectType;
import org.spongepowered.configurate.serialize.ScalarSerializer;
import org.spongepowered.configurate.serialize.SerializationException;

import java.lang.reflect.Type;
import java.util.function.Predicate;

public class PotionEffectTypeSerializer extends ScalarSerializer<PotionEffectType> {

    public PotionEffectTypeSerializer() {
        super(PotionEffectType.class);
    }

    @Override
    public PotionEffectType deserialize(Type type, Object obj) throws SerializationException {
        if (obj == null) {
            return null;
        }

        if (!(obj instanceof @KeyPattern String string)) {
            throw new SerializationException("Unsupported type! Expected String, got: " + obj.getClass().getName());
        }
        if (!Key.parseable(string)) {
            throw new SerializationException("Invalid key: " + string);
        }
        NamespacedKey key = NamespacedKey.fromString(string);
        if (key == null) {
            throw new SerializationException("Invalid Key: " + string);
        }
        PotionEffectType effectType = Registry.EFFECT.get(key);
        if (effectType == null) {
            throw new SerializationException("Unrecognized effect type: " + key);
        }
        return effectType;
    }

    @Override
    protected Object serialize(PotionEffectType item, Predicate<Class<?>> typeSupported) {
        return item.getKey().toString();
    }
}
