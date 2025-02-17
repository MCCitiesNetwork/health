package tr.zeltuv.democracy.utils.model;

import io.papermc.paper.registry.RegistryKey;
import net.kyori.adventure.text.Component;
import org.bukkit.Sound;
import org.bukkit.block.Biome;
import org.spongepowered.configurate.serialize.TypeSerializerCollection;
import tr.zeltuv.democracy.disease.model.SideEffectData;
import tr.zeltuv.democracy.disease.model.SideEffectDataSerializer;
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
                .register(Component.class, ComponentSerializer.MINI_MESSAGE)
                .registerExact(new ComparisonOperatorSerializer())
                .registerExact(new PotionEffectTypeSerializer())
                .registerExact(SideEffectData.class, new SideEffectDataSerializer())
                .register(Sound.class, RegistrySerializer.create(RegistryKey.SOUND_EVENT))
                .register(Biome.class, RegistrySerializer.create(RegistryKey.BIOME))

                // Actions
                .register(Action.class, ActionSerializer.createDefault())

                // InfectionCriteria
                .registerExact(InfectionCriteriaData.class,
                        InfectionCriteriaDataSerializer.createDefault())
                .build();
    }

}
