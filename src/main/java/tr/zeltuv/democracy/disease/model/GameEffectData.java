package tr.zeltuv.democracy.disease.model;

import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Required;
import org.spongepowered.configurate.objectmapping.meta.Setting;
import tr.zeltuv.democracy.disease.model.action.Action;
import tr.zeltuv.democracy.utils.SoundData;

import javax.annotation.Nonnull;
import java.util.List;

@ConfigSerializable
public record GameEffectData(@Setting @Required @Nonnull List<SoundData> sounds,
                             @Setting @Required @Nonnull List<Action> actions) {

    public GameEffectData(@Nonnull List<SoundData> sounds, @Nonnull List<Action> actions) {
        this.sounds = List.copyOf(sounds);
        this.actions = List.copyOf(actions);
    }

}
