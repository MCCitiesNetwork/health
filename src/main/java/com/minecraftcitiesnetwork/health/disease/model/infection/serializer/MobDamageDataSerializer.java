package com.minecraftcitiesnetwork.health.disease.model.infection.serializer;

import com.minecraftcitiesnetwork.health.utils.model.ReadOnlySerializer;
import org.bukkit.entity.EntityType;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.serialize.SerializationException;
import com.minecraftcitiesnetwork.health.disease.model.infection.MobDamageData;

import java.lang.reflect.Type;
import java.util.List;
import java.util.Set;

public class MobDamageDataSerializer extends ReadOnlySerializer<MobDamageData> {

    private static final String KEY_ENTITIES = "entities";
    private static final String KEY_DAMAGE = "damage-threshold";


    @Override
    public MobDamageData deserialize(Type type, ConfigurationNode node) throws SerializationException {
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
}
