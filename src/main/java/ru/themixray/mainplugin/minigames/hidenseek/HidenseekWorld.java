package ru.themixray.mainplugin.minigames.hidenseek;

import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.bukkit.block.data.BlockData;
import org.bukkit.configuration.MemorySection;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class HidenseekWorld {
    public final String name;
    public final WorldCreator worldcreator;
    public final World original;
    public final int maxPlayers;
    public final int normPlayers;
    public final int minPlayers;
    public final int seekersPercent;
    public final Vector pos;
    public final List<Vector> door;
    public final String door_type;
    public final Vector min;
    public final Vector max;
    public final float yaw;
    public final Map<Vector, BlockData> blocks_change;

    public HidenseekWorld(String name, MemorySection section) {
        this.name = name;

        String[] ss;

        worldcreator = new WorldCreator("hidenseek_" + name);
        original = worldcreator.createWorld();

        maxPlayers = section.getInt("max");
        normPlayers = section.getInt("norm");
        minPlayers = section.getInt("min");
        pos = new Vector(section.getInt("x") + 0.5,
                section.getInt("y"),
                section.getInt("z") + 0.5);
        yaw = (float) section.getDouble("yaw");
        door = new ArrayList<>();
        String[] door_ss = section.getString("door").split(";");
        for (String s : door_ss) {
            ss = s.split(",");
            door.add(new Vector(
                    Integer.parseInt(ss[0]),
                    Integer.parseInt(ss[1]),
                    Integer.parseInt(ss[2])));
        }
        door_type = section.getString("door_type");

        seekersPercent = section.getInt("seekers_percent");
        ss = section.getString("limits.min").split(",");
        min = new Vector(Integer.parseInt(ss[0]),
                0, Integer.parseInt(ss[1]));
        ss = section.getString("limits.max").split(",");
        max = new Vector(Integer.parseInt(ss[0]),
                255, Integer.parseInt(ss[1]));
        blocks_change = new HashMap<>();
        Object o = section.get("blocks_change");
        if (o != null) {
            for (Map.Entry<String, Object> e :
                    ((MemorySection) o)
                            .getValues(true).entrySet()) {
                ss = e.getKey().split(",");
                blocks_change.put(new Vector(
                        Integer.parseInt(ss[0]),
                        Integer.parseInt(ss[1]),
                        Integer.parseInt(ss[2])
                ), Bukkit.createBlockData((String) e.getValue()));
            }
        }
    }
}
