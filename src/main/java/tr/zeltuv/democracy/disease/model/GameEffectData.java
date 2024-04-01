package tr.zeltuv.democracy.disease.model;

import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import tr.zeltuv.democracy.disease.action.Action;
import tr.zeltuv.democracy.utils.SoundData;

import javax.annotation.Nonnull;
import java.util.List;

@ConfigSerializable
public record GameEffectData(List<SoundData> sounds, List<Action> actions) {

    public GameEffectData(@Nonnull List<SoundData> sounds, @Nonnull List<Action> actions) {
        this.sounds = List.copyOf(sounds);
        this.actions = List.copyOf(actions);
    }

}
