package tr.zeltuv.democracy.disease;

import net.kyori.adventure.text.Component;
import tr.zeltuv.democracy.disease.model.SideEffectData;
import tr.zeltuv.democracy.disease.model.action.CommandAction;
import tr.zeltuv.democracy.utils.registry.Identifiable;

import javax.annotation.Nonnull;
import java.util.Collection;
import java.util.Set;

public interface Treatment extends Identifiable, SymptomHolder {

    @Nonnull
    Collection<SideEffectData> sideEffects();

    Set<Disease> curedDiseases();

    @Nonnull
    Component displayName();

    @Nonnull Collection<CommandAction> curedCommands();

}
