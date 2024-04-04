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
                .register(new ComparisonOperatorSerializer())
                .register(new PotionEffectTypeSerializer())

                // Actions
                .register(Action.class, ActionSerializer.createDefault())

                // InfectionCriteria
                .register(InfectionCriteriaData.class, InfectionCriteriaDataSerializer.createDefault())
                .build();
    }

}
