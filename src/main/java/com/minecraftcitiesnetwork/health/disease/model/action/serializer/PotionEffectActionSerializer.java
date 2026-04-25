package com.minecraftcitiesnetwork.health.disease.model.action.serializer;

import org.checkerframework.checker.nullness.qual.Nullable;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.serialize.SerializationException;
import org.spongepowered.configurate.serialize.TypeSerializer;
import com.minecraftcitiesnetwork.health.disease.model.action.ActionType;
import com.minecraftcitiesnetwork.health.disease.model.action.PotionEffectAction;
import com.minecraftcitiesnetwork.health.utils.model.PotionData;

import java.lang.reflect.Type;

public class PotionEffectActionSerializer implements TypeSerializer<PotionEffectAction> {

    private static final String KEY_POTION_DATA = "potion-data";

    @Override
    public PotionEffectAction deserialize(Type type, ConfigurationNode node) throws SerializationException {
        ActionSerializer.ensureActionType(ActionType.POTION_EFFECT, node);
        PotionData potionData = node.node(KEY_POTION_DATA).get(PotionData.class);
        if (potionData == null) {
            throw new SerializationException("Empty potion data!");
        }
        int interval = ActionSerializer.getInterval(node);
        return new PotionEffectAction(interval, potionData);
    }

    @Override
    public void serialize(Type type, @Nullable PotionEffectAction obj, ConfigurationNode node)
            throws SerializationException {
        if (obj == null) {
            ActionSerializer.clear(node);
            return;
        }
        ActionSerializer.serialize(obj, node);
        node.node(KEY_POTION_DATA).set(obj.data());
    }
}
