package com.minecraftcitiesnetwork.health.disease.model.infection.serializer;

import com.minecraftcitiesnetwork.health.utils.model.ReadOnlySerializer;
import io.leangen.geantyref.TypeToken;
import org.bukkit.event.entity.EntityDamageEvent;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.serialize.SerializationException;
import com.minecraftcitiesnetwork.health.disease.model.infection.DamageData;

import java.lang.reflect.Type;
import java.util.Map;

public class DamageDataSerializer extends ReadOnlySerializer<DamageData> {

    private static final TypeToken<Map<EntityDamageEvent.DamageCause, Double>> TYPE_DAMAGE_CAUSES = new TypeToken<>() {
    };
    private static final String KEY_DAMAGE_CAUSES = "damage-thresholds";

    @Override
    public DamageData deserialize(Type type, ConfigurationNode node) throws SerializationException {
        Map<EntityDamageEvent.DamageCause, Double> damageData = node.node(KEY_DAMAGE_CAUSES).get(TYPE_DAMAGE_CAUSES);
        if (damageData == null || damageData.isEmpty()) {
            throw new SerializationException("Damage causes is empty!");
        }
        for (Map.Entry<EntityDamageEvent.DamageCause, Double> entry : damageData.entrySet()) {
            if (entry.getValue() <= 0) {
                throw new SerializationException("Invalid damage cause! Cause: " + entry.getKey() + " Threshold: " + entry.getValue());
            }
        }
        return new DamageData(damageData);
    }
}
