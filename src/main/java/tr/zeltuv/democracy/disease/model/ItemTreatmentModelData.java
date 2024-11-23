package tr.zeltuv.democracy.disease.model;

import net.kyori.adventure.text.Component;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Required;
import org.spongepowered.configurate.objectmapping.meta.Setting;
import tr.zeltuv.democracy.disease.model.action.Action;
import tr.zeltuv.democracy.disease.model.action.CommandAction;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;

@ConfigSerializable
public record ItemTreatmentModelData(
        @Setting @Required @Nonnull String id,
        @Setting @Required @Nonnull Component name,
        @Setting("itemsadder-id") @Required @Nonnull String itemsadderId,
        @Setting @Required @Nonnull List<String> curableDiseases,
        @Setting @Nonnull List<SideEffectData> sideEffects,
        @Setting @Nonnull List<CommandAction> curedCommands
) {

    public ItemTreatmentModelData(
            @Nonnull String id,
            @Nonnull Component name,
            @Nonnull String itemsadderId,
            @Nonnull List<String> curableDiseases,
            @Nullable List<SideEffectData> sideEffects,
            @Nullable List<CommandAction> curedCommands
    ) {
        this.id = id;
        this.name = name;
        this.itemsadderId = itemsadderId;
        this.curableDiseases = List.copyOf(curableDiseases);
        this.sideEffects = sideEffects == null ? Collections.emptyList() : List.copyOf(sideEffects);
        this.curedCommands = curedCommands == null ? Collections.emptyList() : List.copyOf(curedCommands);
    }
}
