package tr.zeltuv.democracy.disease.model;

import net.kyori.adventure.text.Component;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Required;
import org.spongepowered.configurate.objectmapping.meta.Setting;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;

@ConfigSerializable
public record ItemTreatmentModelData(
        @Setting @Required @Nonnull String id,
        @Setting @Required @Nonnull Component name,
        @Setting("nexo-id") @Required @Nonnull String nexoId,
        @Setting @Nonnull List<String> curableDiseases,
        @Setting @Nonnull List<SideEffectData> sideEffects,
        @Setting @Nonnull List<String> curedCommands,
        @Setting("self-administerable") @Nullable Boolean selfAdministerableRaw,
        @Setting("administerable-to-others") @Nullable Boolean administerableToOthersRaw
) {

    public ItemTreatmentModelData(
            @Nonnull String id,
            @Nonnull Component name,
            @Nonnull String nexoId,
            @Nullable List<String> curableDiseases,
            @Nullable List<SideEffectData> sideEffects,
            @Nullable List<String> curedCommands,
            @Nullable Boolean selfAdministerableRaw,
            @Nullable Boolean administerableToOthersRaw
    ) {
        this.id = id;
        this.name = name;
        this.nexoId = nexoId;
        this.curableDiseases = curableDiseases == null ? Collections.emptyList() : List.copyOf(curableDiseases);
        this.sideEffects = sideEffects == null ? Collections.emptyList() : List.copyOf(sideEffects);
        this.curedCommands = curedCommands == null ? Collections.emptyList() : List.copyOf(curedCommands);
        this.selfAdministerableRaw = selfAdministerableRaw;
        this.administerableToOthersRaw = administerableToOthersRaw;
    }

    /**
     * When {@code null} (missing from config), defaults to {@code true} so existing treatments keep prior behavior.
     */
    public boolean selfAdministerable() {
        return this.selfAdministerableRaw == null || Boolean.TRUE.equals(this.selfAdministerableRaw);
    }

    /**
     * When {@code null} (missing from config), defaults to {@code true} so existing treatments keep prior behavior.
     */
    public boolean administerableToOthers() {
        return this.administerableToOthersRaw == null || Boolean.TRUE.equals(this.administerableToOthersRaw);
    }
}
