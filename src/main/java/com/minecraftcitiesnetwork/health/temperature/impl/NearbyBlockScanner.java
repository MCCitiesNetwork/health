package com.minecraftcitiesnetwork.health.temperature.impl;

import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import com.minecraftcitiesnetwork.health.utils.Keys;
import com.minecraftcitiesnetwork.health.utils.store.TypedKey;
import net.kyori.adventure.key.KeyPattern;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;
import java.util.function.Predicate;

/**
 * Looks for a kind of block in the cube around a player. A scan reads over a thousand blocks, so the
 * answer is kept while the player stands still, for at most {@link #MAX_AGE_NANOS}.
 */
final class NearbyBlockScanner {

    private static final long MAX_AGE_NANOS = 5_000_000_000L;

    private final TypedKey<Scan> key;
    private final Predicate<Block> wanted;
    private final int radius;

    /** @param name distinguishes this scanner's answers from the others' */
    NearbyBlockScanner(@NotNull @KeyPattern.Value String name, @NotNull Predicate<Block> wanted, int radius) {
        this.key = new TypedKey<>(Scan.class, Keys.create(name));
        this.wanted = wanted;
        this.radius = radius;
    }

    boolean isNear(@NotNull OnlinePlayer onlinePlayer) {
        Location centre = onlinePlayer.getPlayer().getLocation().toBlockLocation();
        long now = System.nanoTime();
        Optional<Scan> last = onlinePlayer.keyValueStore().value(this.key);
        if (last.isPresent() && now - last.get().time() < MAX_AGE_NANOS && last.get().isAt(centre)) {
            return last.get().found();
        }
        boolean found = scan(centre);
        onlinePlayer.keyValueStore().value(this.key, new Scan(centre, now, found));
        return found;
    }

    private boolean scan(@NotNull Location centre) {
        World world = centre.getWorld();
        for (int x = centre.getBlockX() - this.radius; x <= centre.getBlockX() + this.radius; x++) {
            for (int y = centre.getBlockY() - this.radius; y <= centre.getBlockY() + this.radius; y++) {
                for (int z = centre.getBlockZ() - this.radius; z <= centre.getBlockZ() + this.radius; z++) {
                    if (this.wanted.test(world.getBlockAt(x, y, z))) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private record Scan(@NotNull Location centre, long time, boolean found) {

        boolean isAt(@NotNull Location other) {
            return this.centre.getWorld().equals(other.getWorld())
                    && this.centre.getBlockX() == other.getBlockX()
                    && this.centre.getBlockY() == other.getBlockY()
                    && this.centre.getBlockZ() == other.getBlockZ();
        }
    }
}
