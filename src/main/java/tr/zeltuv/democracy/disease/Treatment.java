package tr.zeltuv.democracy.disease;

import net.kyori.adventure.text.Component;
import tr.zeltuv.democracy.disease.model.SideEffectData;
import tr.zeltuv.democracy.utils.registry.GameModelRegistry;
import tr.zeltuv.democracy.utils.registry.Identifiable;

import javax.annotation.Nonnull;
import java.util.Collection;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public interface Treatment extends Identifiable {

    @Nonnull
    Collection<SideEffectData> sideEffects();

    @Nonnull
    Set<String> curedDiseaseIds();

    default Set<Disease> curedDiseases(@Nonnull GameModelRegistry<Disease> registry) {
        return curedDiseaseIds().stream()
                .map(registry::getFor)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .collect(Collectors.toUnmodifiableSet());
    }

    @Nonnull
    Component displayName();

}
