package com.minecraftcitiesnetwork.health;

import com.minecraftcitiesnetwork.health.configuration.PluginRootConfig;
import com.minecraftcitiesnetwork.health.disease.LoadedModels;
import com.minecraftcitiesnetwork.health.localization.MessageDefinitions;
import com.minecraftcitiesnetwork.health.temperature.TempModifier;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/** Everything the plugin reads from disk, or derives from it. */
record PluginState(@NotNull MessageDefinitions messages,
                   @NotNull PluginRootConfig configuration,
                   @NotNull List<TempModifier> temperatureModifiers,
                   @NotNull LoadedModels models) {
}
