/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.Location
 *  org.bukkit.World
 */
package tr.zeltuv.democracy.utils;

import java.text.DecimalFormat;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;

public class LocationWrapper {
    private World world;
    private double x;
    private double y;
    private double z;
    private float yaw;
    private float pitch;
    private Location location;
    private static DecimalFormat decimalFormat = new DecimalFormat("#.#");

    public LocationWrapper(String s) {
        String[] strings = s.split(":");
        this.world = Bukkit.getWorld((String)strings[0]);
        this.x = Double.parseDouble(strings[1]);
        this.y = Double.parseDouble(strings[2]);
        this.z = Double.parseDouble(strings[3]);
        this.yaw = (float)Double.parseDouble(strings[4]);
        this.pitch = (float)Double.parseDouble(strings[5]);
    }

    public LocationWrapper(Location location) {
        this.world = location.getWorld();
        this.x = location.getX();
        this.y = location.getY();
        this.z = location.getZ();
        this.yaw = location.getYaw();
        this.pitch = location.getPitch();
    }

    public String serialize() {
        return this.world.getName() + ":" + this.x + ":" + this.y + ":" + this.z + ":" + this.yaw + ":" + this.pitch;
    }

    public Location getAsLocation() {
        if (this.location == null) {
            this.location = new Location(this.world, this.x, this.y, this.z, this.yaw, this.pitch);
        }
        return this.location;
    }

    public void setLocation(Location location) {
        this.location = location;
    }

    public World getWorld() {
        return this.world;
    }

    public void setWorld(World world) {
        this.world = world;
    }

    public double getX() {
        return this.x;
    }

    public void setX(double x) {
        this.x = x;
    }

    public double getY() {
        return this.y;
    }

    public LocationWrapper setY(double y) {
        this.y = y;
        return this;
    }

    public double getZ() {
        return this.z;
    }

    public void setZ(double z) {
        this.z = z;
    }

    public float getYaw() {
        return this.yaw;
    }

    public void setYaw(float yaw) {
        this.yaw = yaw;
    }

    public float getPitch() {
        return this.pitch;
    }

    public void setPitch(float pitch) {
        this.pitch = pitch;
    }

    public static boolean isSameLocation(Location loc1, Location loc2) {
        return loc1.getWorld().getName().equals(loc2.getWorld().getName()) && LocationWrapper.getDoubleWithLowDecimals(loc1.getX()) == LocationWrapper.getDoubleWithLowDecimals(loc2.getX()) && LocationWrapper.getDoubleWithLowDecimals(loc1.getY()) == LocationWrapper.getDoubleWithLowDecimals(loc2.getY()) && LocationWrapper.getDoubleWithLowDecimals(loc1.getZ()) == LocationWrapper.getDoubleWithLowDecimals(loc2.getZ());
    }

    public static double getDoubleWithLowDecimals(double d) {
        return Double.parseDouble(decimalFormat.format(d).replace(",", "."));
    }
}

