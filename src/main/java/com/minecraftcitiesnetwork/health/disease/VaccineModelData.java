package com.minecraftcitiesnetwork.health.disease;

import net.kyori.adventure.key.KeyPattern;
import net.kyori.adventure.text.Component;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Required;
import org.spongepowered.configurate.objectmapping.meta.Setting;
import com.minecraftcitiesnetwork.health.utils.DurationParser;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.time.Duration;
import java.util.List;

@ConfigSerializable
public record VaccineModelData(
        @Setting @Required @Nonnull @KeyPattern String id,
        @Setting @Required @Nonnull Component name,
        @Setting("nexo-id") @Required @Nonnull String nexoId,
        @Setting("self-administerable") @Nullable Boolean selfAdministerableRaw,
        @Setting("administerable-to-others") @Nullable Boolean administerableToOthersRaw,
        @Setting @Required @Nonnull List<String> protectedDiseases,
        @Setting @Required double protectionRatePercent,
        @Setting("protection-length") @Required @Nonnull String protectionLengthRaw
) {

    public VaccineModelData(@KeyPattern @Nonnull String id,
                            @Nonnull Component name,
                            @Nonnull String nexoId,
                            @Nullable Boolean selfAdministerableRaw,
                            @Nullable Boolean administerableToOthersRaw,
                            @Nonnull List<String> protectedDiseases,
                            double protectionRatePercent,
                            @Nonnull String protectionLengthRaw) {
        this.id = id;
        this.name = name;
        this.nexoId = nexoId;
        this.selfAdministerableRaw = selfAdministerableRaw;
        this.administerableToOthersRaw = administerableToOthersRaw;
        this.protectedDiseases = List.copyOf(protectedDiseases);
        this.protectionRatePercent = protectionRatePercent;
        this.protectionLengthRaw = protectionLengthRaw;
    }

    /**
     * When {@code null} (missing from config), defaults to {@code true}.
     */
    public boolean selfAdministerable() {
        return this.selfAdministerableRaw == null || Boolean.TRUE.equals(this.selfAdministerableRaw);
    }

    /**
     * When {@code null} (missing from config), defaults to {@code true}.
     */
    public boolean administerableToOthers() {
        return this.administerableToOthersRaw == null || Boolean.TRUE.equals(this.administerableToOthersRaw);
    }

    @Nonnull
    public Duration protectionLengthDuration() {
        return DurationParser.parse(this.protectionLengthRaw);
    }
}
