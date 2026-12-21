package ru.themixray.mainplugin.minigames.tntrun;

import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.bukkit.configuration.MemorySection;
import org.bukkit.util.Vector;

public class TntrunWorld {
    public final String name;
    public final WorldCreator worldcreator;
    public final World original;
    public final int maxPlayers;
    public final int normPlayers;
    public final int minPlayers;
    public final Vector pos;
    public final int floors_count;
    public final int floor_height;
    public final int width;

    public TntrunWorld(String name, MemorySection section) {
        this.name = name;

        worldcreator = new WorldCreator("tntrun_" + name);
        original = worldcreator.createWorld();

        maxPlayers = section.getInt("max");
        normPlayers = section.getInt("norm");
        minPlayers = section.getInt("min");
        pos = new Vector(section.getInt("x"),
                section.getInt("y"),
                section.getInt("z"));

        floors_count = section.getInt("floors_count");
        floor_height = section.getInt("floor_height");
        width = section.getInt("width");
    }
}
