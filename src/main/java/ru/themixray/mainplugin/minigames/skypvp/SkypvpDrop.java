package ru.themixray.mainplugin.minigames.skypvp;

import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.Material;
import org.bukkit.configuration.MemorySection;
import org.bukkit.entity.ItemFrame;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.util.SomeUtil;

import java.util.UUID;

public class SkypvpDrop {
    private final SkypvpMinigame skyPVPMinigame;
    public UUID uuid;
    public ItemFrame entity;
    public int timer;
    public ItemStack item;

    public SkypvpDrop(SkypvpMinigame skyPVPMinigame, String n, MemorySection m) {
        this.skyPVPMinigame = skyPVPMinigame;
        uuid = UUID.fromString(n);

        String[] ss = m.getString("chunk").split(",");
        Chunk c = skyPVPMinigame.world.getChunkAt(
                Integer.parseInt(ss[0]),
                Integer.parseInt(ss[1]));
        if (c.isLoaded())
            c.unload();
        c.load();

        entity = (ItemFrame) Bukkit.getEntity(uuid);

        if (entity == null) {
            MainPlugin.me.getLogger().warning(n + " dont works");
            return;
        }
        timer = m.getInt("timer", 60);
        item = skyPVPMinigame.kits_manager.getItemFromRaw(m);

        entity.setFixed(false);
        entity.setItemDropChance(0);
        entity.setInvulnerable(false);

        entity.setItem(item, false);
        entity.getLocation().getChunk().unload();
        entity.getLocation().getChunk().load();

        MainPlugin.me.getLogger().warning("set source item -> " + item.getType() + " entity item -> " + entity.getItem().getType());
    }

    public void pickItem(Player p) {
        MainPlugin.me.getLogger().warning("get source item -> " + item.getType() + " entity item -> " + entity.getItem().getType());
        if (!entity.getItem().getType().equals(Material.LAVA) &&
                !entity.getItem().getType().equals(Material.AIR)) {
            SomeUtil.giveItem(p, item);
            new BukkitRunnable() {
                public void run() {
                    entity.setItem(item, false);
                    entity.getLocation().getChunk().unload();
                    entity.getLocation().getChunk().load();
                }
            }.runTaskLater(MainPlugin.me, timer * 20L);
        }
    }
}
