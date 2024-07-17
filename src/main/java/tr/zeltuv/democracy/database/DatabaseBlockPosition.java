package tr.zeltuv.democracy.database;

import org.bukkit.Location;
import org.bukkit.World;

import javax.annotation.Nonnull;
import java.util.Objects;
import java.util.UUID;

public record DatabaseBlockPosition(@Nonnull UUID worldUID, int x, int y, int z) {

    public static DatabaseBlockPosition of(@Nonnull Location location) {
        World world = Objects.requireNonNull(location.getWorld(), "Location cannot have a null world!");
        return new DatabaseBlockPosition(world.getUID(), location.getBlockX(), location.getBlockY(), location.getBlockZ());
    }

}
