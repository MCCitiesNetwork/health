package com.minecraftcitiesnetwork.health.disease.model.action.serializer;

import com.minecraftcitiesnetwork.health.utils.model.ReadOnlySerializer;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.serialize.SerializationException;
import com.minecraftcitiesnetwork.health.disease.model.action.DamageAction;

import java.lang.reflect.Type;

public class DamageActionSerializer extends ReadOnlySerializer<DamageAction> {

    private static final String KEY_DAMAGE = "damage";

    @Override
    public DamageAction deserialize(Type type, ConfigurationNode node) throws SerializationException {
        double damage = node.node(KEY_DAMAGE).getDouble(-1);
        if (damage == -1) {
            throw new SerializationException("Missing damage!");
        } else if (damage <= 0) {
            throw new SerializationException("Invalid damage: " + damage);
        }
        int interval = ActionSerializer.getInterval(node);
        return new DamageAction(interval, damage);
    }
}
