package ru.themixray.mainplugin.minigames.duels;

import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.bukkit.configuration.MemorySection;
import org.bukkit.util.Vector;

import java.util.List;

public class DuelsWorld {
    public final String name;
    public final WorldCreator worldcreator;
    public final World original;
    public final List<Vector> pos;

    public DuelsWorld(String name, MemorySection section) {
        this.name = name;

        worldcreator = new WorldCreator("duels_" + name);
        original = worldcreator.createWorld();

        pos = List.of(
                new Vector(
                        section.getInt("first.x") + 0.5,
                        section.getInt("first.y"),
                        section.getInt("first.z") + 0.5),
                new Vector(
                        section.getInt("second.x") + 0.5,
                        section.getInt("second.y"),
                        section.getInt("second.z") + 0.5));
    }
}
