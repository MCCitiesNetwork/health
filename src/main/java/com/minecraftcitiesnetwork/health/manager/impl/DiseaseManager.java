package com.minecraftcitiesnetwork.health.manager.impl;

import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldguard.WorldGuard;
import org.bukkit.Location;
import org.bukkit.Server;
import com.minecraftcitiesnetwork.health.configuration.PluginConfiguration;
import com.minecraftcitiesnetwork.health.configuration.Scope;
import com.minecraftcitiesnetwork.health.disease.Disease;
import com.minecraftcitiesnetwork.health.disease.ItemTreatment;
import com.minecraftcitiesnetwork.health.disease.LoadedModels;
import com.minecraftcitiesnetwork.health.disease.Symptom;
import com.minecraftcitiesnetwork.health.disease.Treatment;
import com.minecraftcitiesnetwork.health.disease.TreatmentUtil;
import com.minecraftcitiesnetwork.health.disease.Vaccine;
import com.minecraftcitiesnetwork.health.utils.registry.GameModelRegistry;
import com.minecraftcitiesnetwork.health.utils.registry.Identifiable;
import com.minecraftcitiesnetwork.health.utils.registry.SimpleRegistry;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.logging.Logger;

/** Holds the game models in use. */
public class DiseaseManager {

    private final GameModelRegistry<Treatment> treatmentRegistry = new SimpleRegistry<>("health:treatments");
    private final GameModelRegistry<Disease> diseaseRegistry = new SimpleRegistry<>("health:diseases");
    private final GameModelRegistry<Symptom> symptomRegistry = new SimpleRegistry<>("health:symptoms");
    private final GameModelRegistry<Vaccine> vaccineRegistry = new SimpleRegistry<>("health:vaccines");
    private final TreatmentUtil treatmentUtil;
    private final PluginConfiguration pluginConfiguration;

    public DiseaseManager(
            @NotNull Logger logger,
            @NotNull PluginConfiguration pluginConfiguration,
            @NotNull Server server
    ) {
        this.pluginConfiguration = pluginConfiguration;
        this.treatmentUtil = new TreatmentUtil(this.symptomRegistry, this.diseaseRegistry, logger, pluginConfiguration,
                server);
    }

    /** Replaces every model in use. */
    public void apply(@NotNull LoadedModels models) {
        replaceAll(this.symptomRegistry, models.symptoms());
        replaceAll(this.diseaseRegistry, models.diseases());
        replaceAll(this.treatmentRegistry, models.treatments());
        replaceAll(this.vaccineRegistry, models.vaccines());
    }

    private static <T extends Identifiable> void replaceAll(@NotNull GameModelRegistry<T> registry,
                                                            @NotNull LoadedModels.Category<T> category) {
        registry.clear();
        category.models().forEach(registry::register);
    }

    public boolean isDisabledRegion(@NotNull Location location) {
        Scope scope = this.pluginConfiguration.root().scope();
        String world = location.getWorld().getName();
        return scope.disabledWorlds().contains(world) || inAnyRegion(location, scope.disabledRegions().get(world));
    }

    public boolean isTreatmentDisabledForOthers(@NotNull ItemTreatment treatment, @NotNull Location location) {
        return inAnyRegion(location,
                treatment.data().disabledAdministerableToOthersRegions().get(location.getWorld().getName()));
    }

    private static boolean inAnyRegion(@NotNull Location location, @Nullable List<String> regionIds) {
        if (regionIds == null || regionIds.isEmpty()) {
            return false;
        }
        return WorldGuard.getInstance().getPlatform().getRegionContainer().createQuery()
                .getApplicableRegions(BukkitAdapter.adapt(location)).getRegions().stream()
                .anyMatch(region -> regionIds.contains(region.getId()));
    }

    @NotNull
    public GameModelRegistry<Treatment> treatmentRegistry() {
        return this.treatmentRegistry;
    }

    @NotNull
    public GameModelRegistry<Disease> diseaseRegistry() {
        return this.diseaseRegistry;
    }

    @NotNull
    public GameModelRegistry<Symptom> symptomRegistry() {
        return this.symptomRegistry;
    }

    @NotNull
    public GameModelRegistry<Vaccine> vaccineRegistry() {
        return this.vaccineRegistry;
    }

    @NotNull
    public TreatmentUtil treatmentUtil() {
        return this.treatmentUtil;
    }
}

