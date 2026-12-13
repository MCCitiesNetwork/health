package com.minecraftcitiesnetwork.health.disease;

import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;
import com.minecraftcitiesnetwork.health.database.VaccineRecord;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import com.minecraftcitiesnetwork.health.utils.registry.GameModelRegistry;
import com.minecraftcitiesnetwork.health.utils.registry.Identifiable;

import java.time.Instant;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public class Vaccine implements Identifiable {

    private final VaccineModelData data;
    private final Set<Disease> protectedDiseases;

    public Vaccine(@NotNull GameModelRegistry<Disease> diseaseRegistry, @NotNull VaccineModelData data) {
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

    @NotNull
    public Component name() {
        return this.data.name();
    }

    @NotNull
    public VaccineModelData data() {
        return this.data;
    }

    @NotNull
    public Set<Disease> protectedDiseases() {
        return this.protectedDiseases;
    }

    public boolean isProtected(@NotNull Disease disease) {
        return this.protectedDiseases.contains(disease);
    }

    public boolean removeIfInvalid(@NotNull OnlinePlayer player) {
        Instant now = Instant.now();
        boolean expired = player.getPlayerData().vaccine(this.id())
                .map(vaccineRecord -> now.isAfter(vaccineRecord.protectionExpiry()))
                .orElse(false);
        if (expired) {
            removeFrom(player);
        }
        return expired;
    }

    public void applyTo(@NotNull OnlinePlayer player) {
        Instant expiry = Instant.now().plus(this.data.protectionLength());
        player.getPlayerData().addVaccine(new VaccineRecord(this.id(), expiry));
    }

    public void removeFrom(@NotNull OnlinePlayer player) {
        player.getPlayerData().removeVaccine(this.id());
    }

}
