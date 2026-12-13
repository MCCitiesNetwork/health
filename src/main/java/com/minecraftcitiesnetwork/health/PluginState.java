package com.minecraftcitiesnetwork.health;

import com.minecraftcitiesnetwork.health.configuration.PluginRootConfig;
import com.minecraftcitiesnetwork.health.disease.LoadedModels;
import com.minecraftcitiesnetwork.health.localization.MessageDefinitions;
import org.jetbrains.annotations.NotNull;

/** Everything a reload reads from disk. */
record PluginState(@NotNull MessageDefinitions messages,
                   @NotNull PluginRootConfig configuration,
                   @NotNull LoadedModels models) {
}
