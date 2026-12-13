package com.minecraftcitiesnetwork.health.temperature.impl;

import com.minecraftcitiesnetwork.health.configuration.Campfire;
import com.minecraftcitiesnetwork.health.configuration.Lava;
import com.minecraftcitiesnetwork.health.player.OnlinePlayer;
import com.minecraftcitiesnetwork.health.temperature.TempModifier;
import com.minecraftcitiesnetwork.health.utils.Keys;
import com.minecraftcitiesnetwork.health.utils.store.TypedKey;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.data.Lightable;
import org.bukkit.inventory.PlayerInventory;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

/**
 * Warms a player near a lit campfire or lava, or holding a lava bucket.
 *
 * <p>Looking around a player reads over a thousand blocks, so one scan answers for campfires and lava, and
 * the answer is kept while the player stands still, for at most {@link #MAX_AGE_NANOS}.
 */
public class HeatSourceModifier implements TempModifier {

    private static final long MAX_AGE_NANOS = 5_000_000_000L;
    private static final int LAVA_RADIUS = 5;
    /** The radius of something that gives no heat, so is not looked for. */
    private static final int NOWHERE = -1;
    private static final TypedKey<Scan> KEY_LAST_SCAN = new TypedKey<>(Keys.create("nearby-heat"));

    private final double campfireTemp;
    private final double holdLava;
    private final double nearLava;
    private final int campfireRadius;
    private final int lavaRadius;

    public HeatSourceModifier(@NotNull Campfire campfire, @NotNull Lava lava) {
        this.campfireTemp = campfire.temp();
        this.holdLava = lava.hold();
        this.nearLava = lava.near();
        this.campfireRadius = campfire.temp() == 0 ? NOWHERE : (int) campfire.distance();
        this.lavaRadius = lava.near() == 0 ? NOWHERE : LAVA_RADIUS;
    }

    @Override
    public double getValue(@NotNull OnlinePlayer onlinePlayer) {
        Scan nearby = lookAround(onlinePlayer);
        PlayerInventory inventory = onlinePlayer.getPlayer().getInventory();
        int lava = 0;
        if (inventory.getItemInMainHand().getType() == Material.LAVA_BUCKET
                || inventory.getItemInOffHand().getType() == Material.LAVA_BUCKET) {
            lava = (int) this.holdLava;
        }
        if (nearby.lava()) {
            lava = (int) (lava + this.nearLava);
        }
        return lava + (nearby.campfire() ? this.campfireTemp : 0.0);
    }

    @NotNull
    private Scan lookAround(@NotNull OnlinePlayer onlinePlayer) {
        Location centre = onlinePlayer.getPlayer().getLocation().toBlockLocation();
        long now = System.nanoTime();
        Optional<Scan> last = onlinePlayer.keyValueStore().value(KEY_LAST_SCAN);
        if (last.isPresent() && now - last.get().time() < MAX_AGE_NANOS && last.get().isAt(centre)) {
            return last.get();
        }
        Scan scan = scan(centre, now);
        onlinePlayer.keyValueStore().value(KEY_LAST_SCAN, scan);
        return scan;
    }

    @NotNull
    private Scan scan(@NotNull Location centre, long now) {
        World world = centre.getWorld();
        int radius = Math.max(this.campfireRadius, this.lavaRadius);
        boolean campfire = false;
        boolean lava = false;
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dy = -radius; dy <= radius; dy++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    int x = centre.getBlockX() + dx;
                    int y = centre.getBlockY() + dy;
                    int z = centre.getBlockZ() + dz;
                    int distance = Math.max(Math.abs(dx), Math.max(Math.abs(dy), Math.abs(dz)));
                    Material type = world.getType(x, y, z);
                    if (type == Material.CAMPFIRE) {
                        campfire |= distance <= this.campfireRadius
                                && ((Lightable) world.getBlockData(x, y, z)).isLit();
                    } else if (type == Material.LAVA || type == Material.LAVA_CAULDRON) {
                        lava |= distance <= this.lavaRadius;
                    } else {
                        continue;
                    }
                    if ((campfire || this.campfireRadius < 0) && (lava || this.lavaRadius < 0)) {
                        return new Scan(centre, now, campfire, lava);
                    }
                }
            }
        }
        return new Scan(centre, now, campfire, lava);
    }

    private record Scan(@NotNull Location centre, long time, boolean campfire, boolean lava) {

        boolean isAt(@NotNull Location other) {
            return this.centre.getWorld().equals(other.getWorld())
                    && this.centre.getBlockX() == other.getBlockX()
                    && this.centre.getBlockY() == other.getBlockY()
                    && this.centre.getBlockZ() == other.getBlockZ();
        }
    }
}
