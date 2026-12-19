package com.minecraftcitiesnetwork.health.essentials;

import com.earth2me.essentials.IEssentials;
import com.earth2me.essentials.IUser;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;


/**
 * AFK detection via EssentialsX. This class is only instantiated when Essentials is present so tests
 * without Essentials on the classpath do not load it.
 */
public final class EssentialsAfkChecker implements AfkChecker {

    private final IEssentials essentials;

    public EssentialsAfkChecker(@NotNull Plugin essentialsPlugin) {
        if (!(essentialsPlugin instanceof IEssentials essentialsApi)) {
            throw new IllegalArgumentException("Essentials plugin does not implement IEssentials");
        }
        this.essentials = essentialsApi;
    }

    @Override
    public boolean isAfk(@NotNull Player player) {
        IUser user = this.essentials.getUser(player);
        return user != null && user.isAfk();
    }
}
