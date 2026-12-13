package com.minecraftcitiesnetwork.health.disease;

import com.minecraftcitiesnetwork.health.disease.model.VaccineModelData;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;
import com.minecraftcitiesnetwork.health.utils.registry.GameModelRegistry;

import java.util.Set;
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
}
