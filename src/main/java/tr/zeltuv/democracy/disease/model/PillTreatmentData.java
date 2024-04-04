package tr.zeltuv.democracy.disease.model;

import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Required;
import org.spongepowered.configurate.objectmapping.meta.Setting;
import tr.zeltuv.democracy.utils.model.RecipeData;

import javax.annotation.Nonnull;
import java.util.List;

@ConfigSerializable
public record PillTreatmentData(
        @Setting @Required @Nonnull String id,
        @Setting @Required @Nonnull RecipeData recipe,
        @Setting @Required @Nonnull List<String> curedDiseases
) {
}
