package com.minecraftcitiesnetwork.health.disease;

import com.minecraftcitiesnetwork.health.database.VaccineRecord;
import com.minecraftcitiesnetwork.health.disease.model.VaccineModelData;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;
import com.minecraftcitiesnetwork.health.utils.registry.GameModelRegistry;

import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

public final class Vaccine implements Administerable {

    private final VaccineModelData data;
    private final Set<Disease> protectedDiseases;

    public Vaccine(@NotNull GameModelRegistry<Disease> diseaseRegistry, @NotNull VaccineModelData data) {
        this.data = data;
        this.protectedDiseases = diseaseRegistry.mapIds(data.protectedDiseases()).collect(Collectors.toUnmodifiableSet());
    }

    @NotNull
    @Override
    public String id() {
        return this.data.id();
    }

    @NotNull
    @Override
    public Component name() {
        return this.data.name();
    }

    @NotNull
    @Override
    public String nexoId() {
        return this.data.nexoId();
    }

    @Override
    public boolean selfAdministerable() {
        return this.data.selfAdministerable();
    }

    @Override
    public boolean administerableToOthers() {
        return this.data.administerableToOthers();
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

    /**
     * Whether the dose took, which {@code protection-rate-percent} of doses do. It is decided once per dose: the
     * same player, vaccine and expiry always give the same answer, so it holds through relogs and restarts, and a
     * new dose is decided again. Raising the rate takes protection from nobody.
     */
    public boolean doseTook(@NotNull UUID player, @NotNull VaccineRecord dose) {
        return doseDraw(player, dose) < this.data.protectionRatePercent();
    }

    /**
     * A fixed number from 0 up to 100 for the dose. The expiry counts to the second, as a saved one may have lost
     * the finer part.
     */
    private static double doseDraw(@NotNull UUID player, @NotNull VaccineRecord dose) {
        long hash = mix(player.getMostSignificantBits());
        hash = mix(hash ^ player.getLeastSignificantBits());
        hash = mix(hash ^ dose.vaccineId().hashCode());
        hash = mix(hash ^ dose.protectionExpiry().getEpochSecond());
        // The top 53 bits as a fraction from 0 up to 1.
        return (hash >>> 11) * 0x1.0p-53 * 100;
    }

    /** SplitMix64's step, written out so the draws never change with the JDK. */
    private static long mix(long value) {
        long z = value + 0x9E3779B97F4A7C15L;
        z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
        z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
        return z ^ (z >>> 31);
    }
}
