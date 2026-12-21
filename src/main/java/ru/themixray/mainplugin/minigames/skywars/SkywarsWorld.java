package ru.themixray.mainplugin.minigames.skywars;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.bukkit.configuration.MemorySection;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class SkywarsWorld {
    private SkywarsMinigame skywarsMinigame;
    public final String name;
    public final WorldCreator worldcreator;
    public final World original;
    public final List<Vector> spawns;
    public final List<List<Vector>> chests;
    public final List<Vector> ender_chests;
    public final int maxPlayers;
    public final int normPlayers;
    public final int minPlayers;
    public final List<ChanceItem> items;
    public final List<ChanceItem> ender_items;
    public SkywarsWorld(SkywarsMinigame skywarsMinigame, String name, MemorySection section) {
        this.skywarsMinigame = skywarsMinigame;

        this.name = name;

        worldcreator = new WorldCreator("skywars_"+name);
        original = worldcreator.createWorld();

        spawns = new ArrayList<>();
        for (String s : section.getStringList("spawns")) {
            String[] spl = s.split(",");
            spawns.add(new Vector(
                    Double.parseDouble(spl[0]),
                    Double.parseDouble(spl[1]),
                    Double.parseDouble(spl[2])));
        }
        chests = new ArrayList<>();
        for (List<String> chests_list : (List<List<String>>)section.getList("chests")) {
            List<Vector> list_vec = new ArrayList<>();
            for (String s : chests_list) {
                String[] spl = s.split(",");
                list_vec.add(new Vector(
                        Double.parseDouble(spl[0]),
                        Double.parseDouble(spl[1]),
                        Double.parseDouble(spl[2])));
            }
            chests.add(list_vec);
        }
        ender_chests = new ArrayList<>();
        for (String s : section.getStringList("ender_chests")) {
            String[] spl = s.split(",");
            ender_chests.add(new Vector(
                    Double.parseDouble(spl[0]),
                    Double.parseDouble(spl[1]),
                    Double.parseDouble(spl[2])));
        }
        maxPlayers = section.getInt("players.max");
        normPlayers = section.getInt("players.norm");
        minPlayers = section.getInt("players.min");
        items = new ArrayList<>();
        for (Map m : section.getMapList("items"))
            items.add(new ChanceItem(new ItemStack(
                    Material.matchMaterial((String)m.get("type")),
                    (int)m.get("count")),(int)m.get("chance")));
        ender_items = new ArrayList<>();
        for (Map m : section.getMapList("ender_items"))
            ender_items.add(new ChanceItem(new ItemStack(
                    Material.matchMaterial((String)m.get("type")),
                    (int)m.get("count")),(int)m.get("chance")));
    }
    public boolean isEnderChest(Location l) {
        return ender_chests.contains(new Vector(l.getX(),l.getY(),l.getZ()));
    }
    public boolean isChest(Location l) {
        for (List<Vector> chest : chests) {
            if (chest.contains(new Vector(l.getX(),l.getY(),l.getZ()))) {
                return true;
            }
        }
        return false;
    }
}