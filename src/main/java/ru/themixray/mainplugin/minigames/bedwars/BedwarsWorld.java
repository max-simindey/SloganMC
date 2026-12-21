package ru.themixray.mainplugin.minigames.bedwars;

import org.apache.commons.io.FileUtils;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.bukkit.configuration.MemorySection;
import org.bukkit.util.Vector;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class BedwarsWorld {
    public final String name;
    public final WorldCreator worldcreator;
    public final World original;
    public final List<BedwarsIsland> teams;
    public final List<Vector> iron;
    public final List<Vector> gold;
    public final List<Vector> emerald;

    public BedwarsWorld(String name, MemorySection section) {
        this.name = name;

        worldcreator = new WorldCreator("bedwars_" + name);
        original = worldcreator.createWorld();

        teams = new ArrayList<>();
        for (MemorySection s : new MemorySection[]{
                (MemorySection) section.get("red"),
                (MemorySection) section.get("yellow"),
                (MemorySection) section.get("green"),
                (MemorySection) section.get("blue")}) {
            String[] spl = s.getString("spawn").split(",");
            String[] ltpl = s.getString("left_trader").split(",");
            String[] rtpl = s.getString("right_trader").split(",");
            teams.add(new BedwarsIsland(
                    new Vector(
                            Double.parseDouble(spl[0]),
                            Double.parseDouble(spl[1]),
                            Double.parseDouble(spl[2])
                    ), new Vector(
                    Double.parseDouble(ltpl[0]),
                    Double.parseDouble(ltpl[1]),
                    Double.parseDouble(ltpl[2])
            ), new Vector(
                    Double.parseDouble(rtpl[0]),
                    Double.parseDouble(rtpl[1]),
                    Double.parseDouble(rtpl[2])
            )));
        }

        iron = new ArrayList<>();
        for (String s : section.getStringList("iron")) {
            String[] spl = s.split(",");
            iron.add(new Vector(
                    Double.parseDouble(spl[0]),
                    Double.parseDouble(spl[1]),
                    Double.parseDouble(spl[2])));
        }

        gold = new ArrayList<>();
        for (String s : section.getStringList("gold")) {
            String[] spl = s.split(",");
            gold.add(new Vector(
                    Double.parseDouble(spl[0]),
                    Double.parseDouble(spl[1]),
                    Double.parseDouble(spl[2])));
        }

        emerald = new ArrayList<>();
        for (String s : section.getStringList("emerald")) {
            String[] spl = s.split(",");
            emerald.add(new Vector(
                    Double.parseDouble(spl[0]),
                    Double.parseDouble(spl[1]),
                    Double.parseDouble(spl[2])));
        }
    }

    public World createCopy(String id) {
        File worldDir = original.getWorldFolder();
        String newName = "bedwars_" + id;
        File newFile = new File(worldDir.getParent(), newName);
        try {
            FileUtils.copyDirectory(worldDir, newFile);
            File uid = new File(newFile.getPath(), "uid.dat");
            if (uid.exists()) uid.delete();
        } catch (IOException e) {
        }
        World w = Bukkit.createWorld(new WorldCreator(newName));
        w.setAutoSave(false);
        return w;
    }
}
