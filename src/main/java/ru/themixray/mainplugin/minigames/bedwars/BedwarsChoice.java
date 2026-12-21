package ru.themixray.mainplugin.minigames.bedwars;

import org.apache.commons.io.FileUtils;
import org.bukkit.*;
import org.bukkit.configuration.MemorySection;
import org.bukkit.util.Vector;

import java.io.File;
import java.io.IOException;

public class BedwarsChoice {
    public final WorldCreator worldcreator;
    public final World original;
    public final int team_y;
    public final Vector spawn;

    public BedwarsChoice(MemorySection section) {
        worldcreator = new WorldCreator(section.getString("world"));
        original = worldcreator.createWorld();

        team_y = section.getInt("team_y");

        String[] spl = section.getString("spawn").split(",");
        spawn = new Vector(
                Double.parseDouble(spl[0]),
                Double.parseDouble(spl[1]),
                Double.parseDouble(spl[2]));
    }

    public World createCopy(String id) {
        File worldDir = original.getWorldFolder();
        String newName = "bedwars_choice_" + id;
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

    public int getTeam(Location p) {
        p = p.clone();
        p.setY(team_y);
        Material m = p.getBlock().getType();

        if (m.equals(Material.RED_WOOL)) return BedwarsMinigame.RED_TEAM;
        else if (m.equals(Material.YELLOW_WOOL)) return BedwarsMinigame.YELLOW_TEAM;
        else if (m.equals(Material.LIME_WOOL)) return BedwarsMinigame.GREEN_TEAM;
        else if (m.equals(Material.BLUE_WOOL)) return BedwarsMinigame.BLUE_TEAM;
        else return -1;
    }
}
