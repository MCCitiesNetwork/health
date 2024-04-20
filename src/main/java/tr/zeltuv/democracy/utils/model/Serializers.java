package tr.zeltuv.democracy.utils.model;

import org.spongepowered.configurate.serialize.TypeSerializerCollection;
import tr.zeltuv.democracy.disease.model.action.Action;
import tr.zeltuv.democracy.disease.model.action.serializer.ActionSerializer;
import tr.zeltuv.democracy.disease.model.infection.InfectionCriteriaData;
import tr.zeltuv.democracy.disease.model.infection.serializer.InfectionCriteriaDataSerializer;

public class Serializers {

    private Serializers() {

    }

    public static TypeSerializerCollection createDefaults() {
        return TypeSerializerCollection.defaults().childBuilder()
                // POJOs
                .register(ComponentSerializer.MINI_MESSAGE)
                .registerExact(new ComparisonOperatorSerializer())
                .registerExact(new PotionEffectTypeSerializer())

                // Actions
                .registerExact(Action.class, ActionSerializer.createDefault())

                // InfectionCriteria
                .registerExact(InfectionCriteriaData.class, InfectionCriteriaDataSerializer.createDefault())
                .build();
    }

}
