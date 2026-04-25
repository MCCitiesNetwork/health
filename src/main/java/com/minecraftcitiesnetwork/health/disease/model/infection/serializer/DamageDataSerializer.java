package com.minecraftcitiesnetwork.health.disease.model.infection.serializer;

import io.leangen.geantyref.TypeToken;
import org.bukkit.event.entity.EntityDamageEvent;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.serialize.SerializationException;
import org.spongepowered.configurate.serialize.TypeSerializer;
import com.minecraftcitiesnetwork.health.disease.infection.DefaultInfectionCriteria;
import com.minecraftcitiesnetwork.health.disease.model.infection.DamageData;

import java.lang.reflect.Type;
import java.util.EnumMap;
import java.util.Map;

public class DamageDataSerializer implements TypeSerializer<DamageData> {

    private static final TypeToken<Map<EntityDamageEvent.DamageCause, Double>> TYPE_DAMAGE_CAUSES = new TypeToken<>() {
    };
    private static final String KEY_DAMAGE_CAUSES = "damage-thresholds";

    @Override
    public DamageData deserialize(Type type, ConfigurationNode node) throws SerializationException {
        InfectionCriteriaDataSerializer.ensureCriteriaType(DefaultInfectionCriteria.DAMAGE, node);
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

    @Override
    public void serialize(Type type, @Nullable DamageData obj, ConfigurationNode node)
            throws SerializationException {
        if (obj == null) {
            InfectionCriteriaDataSerializer.clear(node);
            node.removeChild(KEY_DAMAGE_CAUSES);
            return;
        }
        InfectionCriteriaDataSerializer.serialize(DefaultInfectionCriteria.DAMAGE, node);
        node.node(KEY_DAMAGE_CAUSES).set(TYPE_DAMAGE_CAUSES, obj.damageCauses());
    }
}
