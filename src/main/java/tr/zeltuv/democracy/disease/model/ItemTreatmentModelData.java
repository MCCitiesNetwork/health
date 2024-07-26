package tr.zeltuv.democracy.disease.model;

import net.kyori.adventure.text.Component;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Required;
import org.spongepowered.configurate.objectmapping.meta.Setting;

import javax.annotation.Nonnull;
import java.util.List;

@ConfigSerializable
public record ItemTreatmentModelData(
        @Setting @Required @Nonnull String id,
        @Setting @Required @Nonnull Component name,
        @Setting("itemsadder-id") @Required @Nonnull String itemsadderId,
        @Setting @Required @Nonnull List<String> curableDiseases,
        @Setting @Required @Nonnull List<SideEffectData> sideEffects
) {
}
