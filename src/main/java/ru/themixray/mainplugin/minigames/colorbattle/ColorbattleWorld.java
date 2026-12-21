package ru.themixray.mainplugin.minigames.colorbattle;

import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.bukkit.configuration.MemorySection;
import org.bukkit.util.Vector;
import ru.themixray.mainplugin.util.SomeUtil;
import ru.themixray.mainplugin.util.VectorBounds;

import java.util.ArrayList;
import java.util.List;

public class ColorbattleWorld {
    private final ColorbattleMinigame colorbattleMinigame;
    public final String name;
    public final WorldCreator worldcreator;
    public final World original;

    public final VectorBounds spawn;
    public final Vector picture_schem_pos;
    public final VectorBounds picture_pos;
    public final VectorBounds limits;
    public final int[] picture_size;
    public final int kill_y;

    public final List<Picture> schems;

    public ColorbattleWorld(ColorbattleMinigame colorbattleMinigame, String name, MemorySection section) {
        this.colorbattleMinigame = colorbattleMinigame;
        this.name = name;

        worldcreator = new WorldCreator("colorbattle_" + name);
        original = worldcreator.createWorld();

        spawn = VectorBounds.fromString(section.getString("spawn"));
        picture_schem_pos = SomeUtil.parseVector(section.getString("picture_schem_pos"));
        picture_pos = VectorBounds.fromString(section.getString("picture_pos"));
        String[] ss = section.getString("picture_size").split(",");
        picture_size = new int[]{Integer.parseInt(ss[0]), Integer.parseInt(ss[1])};
        kill_y = section.getInt("kill_y");
        limits = VectorBounds.fromString(section.getString("limits"));

        this.schems = new ArrayList<>();
        for (Picture s : colorbattleMinigame.pictures)
            if (s.size[0] == picture_size[0] &&
                    s.size[1] == picture_size[1])
                schems.add(s);
    }
}
