package tr.zeltuv.democracy.disease.model;

import net.kyori.adventure.text.Component;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Required;
import org.spongepowered.configurate.objectmapping.meta.Setting;
import tr.zeltuv.democracy.disease.model.action.Action;
import tr.zeltuv.democracy.utils.model.SoundData;

import javax.annotation.Nonnull;
import java.util.List;

@ConfigSerializable
public record SymptomModelData(
        @Setting @Required @Nonnull String id,
        @Setting @Required @Nonnull Component name,
        @Setting @Required @Nonnull Component symptomMessage,
        @Setting @Nonnull List<Action> actions,
        @Setting @Nonnull List<SoundData> sounds
) {
}
