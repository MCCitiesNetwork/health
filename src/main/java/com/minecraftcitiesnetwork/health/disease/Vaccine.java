package com.minecraftcitiesnetwork.health.disease;

import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;
import com.minecraftcitiesnetwork.health.database.VaccineRecord;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import com.minecraftcitiesnetwork.health.utils.registry.GameModelRegistry;
import com.minecraftcitiesnetwork.health.utils.registry.Identifiable;

import javax.annotation.Nonnull;
import java.time.Instant;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public class Vaccine implements Identifiable {

    private final VaccineModelData data;
    private final Set<Disease> protectedDiseases;

    public Vaccine(@Nonnull GameModelRegistry<Disease> diseaseRegistry, @Nonnull VaccineModelData data) {
        this.data = data;
        this.protectedDiseases = data.protectedDiseases().stream()
                .map(diseaseRegistry::getFor)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .collect(Collectors.toUnmodifiableSet());
    }

    @NotNull
    @Override
    public String id() {
        return this.data.id();
    }

    @Nonnull
    public Component name() {
        return this.data.name();
    }

    @Nonnull
    public VaccineModelData data() {
        return this.data;
    }

    @Nonnull
    public Set<Disease> protectedDiseases() {
        return this.protectedDiseases;
    }

    public boolean isProtected(@Nonnull Disease disease) {
        return this.protectedDiseases.contains(disease);
    }

    public boolean removeIfInvalid(@Nonnull OnlinePlayer player) {
        Instant now = Instant.now();
        boolean expired = player.getPlayerData().vaccine(this.id())
                .map(vaccineRecord -> now.isAfter(vaccineRecord.protectionExpiry()))
                .orElse(false);
        if (expired) {
            removeFrom(player);
        }
        return expired;
    }

    public void applyTo(@Nonnull OnlinePlayer player) {
        Instant expiry = Instant.now().plus(this.data.protectionLength());
        player.getPlayerData().addVaccine(new VaccineRecord(this.id(), expiry));
    }

    public void removeFrom(@Nonnull OnlinePlayer player) {
        player.getPlayerData().removeVaccine(this.id());
    }

}
