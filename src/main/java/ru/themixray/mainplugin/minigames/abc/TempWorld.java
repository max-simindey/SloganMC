package ru.themixray.mainplugin.minigames.abc;

import org.apache.commons.io.FileUtils;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.util.SomeUtil;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class TempWorld {
    private World world;
    private String world_name;
    private String id;
    private boolean deleted;
    private String hub_world;

    private TempWorld(World world, String id, String hub_world) {
        this.world = world;
        this.id = id;
        this.deleted = false;
        this.world_name = world.getName();
        this.hub_world = hub_world;
    }

    public String getHubWorld() {
        return hub_world;
    }

    public World getWorld() {
        return world;
    }

    public String getID() {
        return id;
    }

    public void delete() {
        delete(hub_world);
    }

    public void delete(String hub_world) {
        if (deleted) return;

        System.out.println("try to delete "+world_name);

        for (Player p : world.getPlayers())
            MainPlugin.me.worlds.teleport(p,hub_world);

        new BukkitRunnable() {
            public void run() {
                try {
                    MainPlugin.me.worlds.temp_worlds.remove(world_name);
                    world.setAutoSave(false);
                    Bukkit.unloadWorld(world, false);
                    FileUtils.deleteDirectory(world.getWorldFolder());
                    worlds.remove(this);
                    deleted = true;
                } catch (Exception e) {
                    e.printStackTrace();
                    new BukkitRunnable() {
                        public void run() {
                            delete(hub_world);
                        }
                    }.runTaskLater(MainPlugin.me, 20 * 60);
                }
                System.out.println("unloaded "+world_name+" "+(Bukkit.getWorld(world_name) == null));
            }
        }.runTaskLater(MainPlugin.me, 1);
    }

    private static List<TempWorld> worlds = new ArrayList<>();

    public static TempWorld copyWorld(World world, String hub_world) {
        return copyWorld(world, 20 * 60 * 120, hub_world);
    }

    public static TempWorld copyWorld(World world, long delete_after, String hub_world) {
        File worldDir = world.getWorldFolder();

        String id;

        while (true) {
            id = SomeUtil.randstr(10, "qweasdzxcrtyfghvbnuiojklmp0123456789");

            boolean has_id = false;
            for (TempWorld w : worlds) {
                if (w.getID().equals(id)) {
                    has_id = true;
                    break;
                }
            }

            if (!has_id) break;
        }

        String newName = "tempw_" + world.getName() + id;

        File newFile = new File(worldDir.getParent(), newName);
        try {
            FileUtils.copyDirectory(worldDir, newFile);
            File uid = new File(newFile.getPath(), "uid.dat");
            if (uid.exists()) uid.delete();
        } catch (IOException e) {}

        World w = Bukkit.createWorld(new WorldCreator(newName));
        w.setAutoSave(false);

        TempWorld tw = new TempWorld(w,id,hub_world);
        worlds.add(tw);

        new BukkitRunnable() {
            public void run() {
                tw.delete();
            }
        }.runTaskLater(MainPlugin.me, delete_after);
        return tw;
    }
}
