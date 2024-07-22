package tr.zeltuv.democracy.disease;

import net.kyori.adventure.text.Component;
import tr.zeltuv.democracy.utils.registry.Identifiable;

import javax.annotation.Nonnull;
import java.util.Set;

public interface Treatment extends Identifiable {

    @Nonnull
    Set<String> curedDiseases();

    @Nonnull
    Component displayName();

}
