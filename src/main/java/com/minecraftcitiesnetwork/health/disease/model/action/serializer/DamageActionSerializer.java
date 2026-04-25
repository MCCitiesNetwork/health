package com.minecraftcitiesnetwork.health.disease.model.action.serializer;

import org.checkerframework.checker.nullness.qual.Nullable;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.serialize.SerializationException;
import org.spongepowered.configurate.serialize.TypeSerializer;
import com.minecraftcitiesnetwork.health.disease.model.action.ActionType;
import com.minecraftcitiesnetwork.health.disease.model.action.DamageAction;

import java.lang.reflect.Type;

public class DamageActionSerializer implements TypeSerializer<DamageAction> {

    private static final String KEY_DAMAGE = "damage";

    @Override
    public DamageAction deserialize(Type type, ConfigurationNode node) throws SerializationException {
        ActionSerializer.ensureActionType(ActionType.DAMAGE, node);
        double damage = node.node(KEY_DAMAGE).getDouble(-1);
        if (damage == -1) {
            throw new SerializationException("Missing damage!");
        } else if (damage <= 0) {
            throw new SerializationException("Invalid damage: " + damage);
        }
        int interval = ActionSerializer.getInterval(node);
        return new DamageAction(interval, damage);
    }

    @Override
    public void serialize(Type type, @Nullable DamageAction obj, ConfigurationNode node)
            throws SerializationException {
        if (obj == null) {
            ActionSerializer.clear(node);
            return;
        }
        ActionSerializer.serialize(obj, node);
        node.node(KEY_DAMAGE).set(obj.getDamageAmount());
    }
}
