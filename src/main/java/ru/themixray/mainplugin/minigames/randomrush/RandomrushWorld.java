package ru.themixray.mainplugin.minigames.randomrush;

import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.bukkit.util.Vector;
import ru.themixray.mainplugin.minigames.abc.TempWorld;
import ru.themixray.mainplugin.util.SomeUtil;

import java.util.List;
import java.util.Map;

public class RandomrushWorld {
    private String name;
    private World world;
    private List<Vector> islands;
    private int max_players;
    private int min_players;
    private int norm_players;

    public RandomrushWorld(String name, Map<String,Object> data) {
        this.name = name;

        this.world = new WorldCreator("randomrush_" + name).createWorld();

        this.islands = ((List<String>)data.get("islands")).stream().map(SomeUtil::parseVector).toList();
        this.max_players = ((Number) data.get("max_players")).intValue();
        this.min_players = ((Number) data.get("min_players")).intValue();
        this.norm_players = ((Number) data.get("norm_players")).intValue();
    }

    public int getMaxPlayers() {
        return max_players;
    }

    public int getMinPlayers() {
        return min_players;
    }

    public int getNormPlayers() {
        return norm_players;
    }

    public List<Vector> getIslands() {
        return islands;
    }

    public String getName() {
        return name;
    }

    public World getWorld() {
        return world;
    }

    public TempWorld copyWorld() {
        return TempWorld.copyWorld(getWorld(), "randomrush_hub");
    }
}
