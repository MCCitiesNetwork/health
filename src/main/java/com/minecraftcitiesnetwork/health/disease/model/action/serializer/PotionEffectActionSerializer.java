package com.minecraftcitiesnetwork.health.disease.model.action.serializer;

import com.minecraftcitiesnetwork.health.utils.model.ReadOnlySerializer;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.serialize.SerializationException;
import com.minecraftcitiesnetwork.health.disease.model.action.PotionEffectAction;
import com.minecraftcitiesnetwork.health.utils.model.PotionData;

import java.lang.reflect.Type;

public class PotionEffectActionSerializer extends ReadOnlySerializer<PotionEffectAction> {

    private static final String KEY_POTION_DATA = "potion-data";

    @Override
    public PotionEffectAction deserialize(Type type, ConfigurationNode node) throws SerializationException {
        PotionData potionData = node.node(KEY_POTION_DATA).get(PotionData.class);
        if (potionData == null) {
            throw new SerializationException("Empty potion data!");
        }
        int interval = ActionSerializer.getInterval(node);
        return new PotionEffectAction(interval, potionData);
    }
}
