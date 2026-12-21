package ru.themixray.mainplugin.worlds;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;

public class WorldInfo {
    private final float yaw;
    private final float pitch;
    private final double z;
    private final double y;
    private final double x;

    private final String name;
    private final World world;

    public WorldInfo(String name, double x, double y, double z) {
        this(name, x, y, z, 0, 0);
    }

    public WorldInfo(String name, double x, double y, double z, float yaw, float pitch) {
        this.name = name;
        this.x = x;
        this.y = y;
        this.z = z;
        this.pitch = pitch;
        this.yaw = yaw;

        this.world = Bukkit.getWorld(name);
    }

    public String getWorldName() {
        return name;
    }

    public World getWorld() {
        return world;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getZ() {
        return z;
    }

    public float getYaw() {
        return yaw;
    }

    public float getPitch() {
        return pitch;
    }

    public Location toLocation() {
        return new Location(world, x + 0.5, y, z + 0.5, yaw, pitch);
    }
}
