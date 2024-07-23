package tr.zeltuv.democracy.disease;

import net.kyori.adventure.text.Component;
import tr.zeltuv.democracy.disease.model.ItemTreatmentData;
import tr.zeltuv.democracy.disease.model.SideEffectData;
import tr.zeltuv.democracy.utils.registry.Identifiable;

import javax.annotation.Nonnull;
import java.util.Collection;
import java.util.Set;

public interface Treatment extends Identifiable {

    @Nonnull
    Collection<SideEffectData> sideEffects();

    @Nonnull
    Set<String> curedDiseases();

    @Nonnull
    Component displayName();

}
