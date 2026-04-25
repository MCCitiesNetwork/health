package com.minecraftcitiesnetwork.health.disease.model.infection.serializer;

import org.bukkit.entity.EntityType;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.serialize.SerializationException;
import org.spongepowered.configurate.serialize.TypeSerializer;
import com.minecraftcitiesnetwork.health.disease.infection.DefaultInfectionCriteria;
import com.minecraftcitiesnetwork.health.disease.model.infection.MobDamageData;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class MobDamageDataSerializer implements TypeSerializer<MobDamageData> {

    private static final String KEY_ENTITIES = "entities";
    private static final String KEY_DAMAGE = "damage-threshold";


    @Override
    public MobDamageData deserialize(Type type, ConfigurationNode node) throws SerializationException {
        InfectionCriteriaDataSerializer.ensureCriteriaType(DefaultInfectionCriteria.MOB_DAMAGE, node);
        List<EntityType> entityTypes = node.node(KEY_ENTITIES).getList(EntityType.class);
        double damage = node.node(KEY_DAMAGE).getDouble(-1);
        if (entityTypes == null || entityTypes.isEmpty()) {
            throw new SerializationException("Missing entities");
        }
        if (damage == -1) {
            throw new SerializationException("Missing damage");
        } else if (damage <= 0) {
            throw new SerializationException("Invalid damage: " + damage);
        }
        return new MobDamageData(Set.copyOf(entityTypes), damage);
    }

    @Override
    public void serialize(Type type, @Nullable MobDamageData obj, ConfigurationNode node)
            throws SerializationException {
        if (obj == null) {
            InfectionCriteriaDataSerializer.clear(node);
            node.removeChild(KEY_DAMAGE);
            node.removeChild(KEY_ENTITIES);
            return;
        }
        InfectionCriteriaDataSerializer.serialize(DefaultInfectionCriteria.MOB_DAMAGE, node);
        node.node(KEY_DAMAGE).set(obj.damageMinThreshold());
        node.node(KEY_ENTITIES).setList(EntityType.class, new ArrayList<>(obj.entityTypes()));
    }
}
