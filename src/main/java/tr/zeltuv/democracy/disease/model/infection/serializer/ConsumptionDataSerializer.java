package tr.zeltuv.democracy.disease.model.infection.serializer;

import io.leangen.geantyref.TypeToken;
import org.bukkit.Material;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.serialize.SerializationException;
import org.spongepowered.configurate.serialize.TypeSerializer;
import tr.zeltuv.democracy.disease.infection.DefaultInfectionCriteria;
import tr.zeltuv.democracy.disease.model.infection.ConsumptionData;

import java.lang.reflect.Type;
import java.util.List;
import java.util.Set;

public class ConsumptionDataSerializer implements TypeSerializer<ConsumptionData> {

    private static final TypeToken<Set<Material>> ITEM_TYPE = new TypeToken<>() {};

    private static final String KEY_ITEMS = "items";

    @Override
    public ConsumptionData deserialize(Type type, ConfigurationNode node) throws SerializationException {
        InfectionCriteriaDataSerializer.ensureCriteriaType(DefaultInfectionCriteria.CONSUMPTION, node);
        List<Material> materials = node.node(KEY_ITEMS).getList(Material.class);
        if (materials == null || materials.isEmpty()) {
            throw new SerializationException("Items is empty!");
        }
        return new ConsumptionData(Set.copyOf(materials));
    }

    @Override
    public void serialize(Type type, @Nullable ConsumptionData obj, ConfigurationNode node)
            throws SerializationException {
        if (obj == null) {
            InfectionCriteriaDataSerializer.clear(node);
            node.removeChild(KEY_ITEMS);
            return;
        }
        node.node(InfectionCriteriaDataSerializer.KEY_CRITERIA_TYPE, DefaultInfectionCriteria.CONSUMPTION);
        node.node(KEY_ITEMS).set(ITEM_TYPE, obj.items());
    }
}
