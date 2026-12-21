package ru.themixray.mainplugin.minigames.bedwars;

import org.bukkit.Location;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

public class BedwarsDropper {
    private final BedwarsMinigame bedWarsMinigame;
    public Location loc;
    public ItemStack item;
    public int interval;

    public BukkitTask waiter;

    public BedwarsDropper(BedwarsMinigame bedWarsMinigame, Location loc,
                          ItemStack item,
                          int interval) {
        this.bedWarsMinigame = bedWarsMinigame;
        this.loc = loc;
        this.item = item;
        this.interval = interval;

        this.waiter = null;
    }

    public void start() {
        if (waiter == null) {
            waiter = new BukkitRunnable() {
                public void run() {
                    drop();
                }
            }.runTaskTimer(bedWarsMinigame.plugin, 0, interval);
        }
    }

    public void stop() {
        waiter.cancel();
    }

    public void drop() {
        loc.getWorld().dropItem(loc, item);
    }
}
