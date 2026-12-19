package com.minecraftcitiesnetwork.health.disease;

import com.minecraftcitiesnetwork.health.configuration.PluginConfiguration;
import com.minecraftcitiesnetwork.health.configuration.Scope;
import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldguard.WorldGuard;
import org.bukkit.Location;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** The worlds and WorldGuard regions where something is switched off. */
public final class DisabledRegions {

    private final PluginConfiguration pluginConfiguration;

    public DisabledRegions(@NotNull PluginConfiguration pluginConfiguration) {
        this.pluginConfiguration = pluginConfiguration;
    }

    /** Whether diseases do not spread at {@code location}. */
    public boolean isDisabled(@NotNull Location location) {
        Scope scope = this.pluginConfiguration.root().scope();
        String world = location.getWorld().getName();
        return scope.disabledWorlds().contains(world) || inAnyRegion(location, scope.disabledRegions().get(world));
    }

    /** Whether {@code treatment} cannot be given to another player at {@code location}. */
    public boolean isDisabledForOthers(@NotNull Treatment treatment, @NotNull Location location) {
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
}
