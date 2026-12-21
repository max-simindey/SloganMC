package ru.themixray.mainplugin.listeners;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.util.SomeUtil;

import java.util.ArrayList;
import java.util.List;

public class FeatureStaffListener implements Listener {
    private JavaPlugin plugin;
    private World hub;

    public List<Entity> entities;

    public FeatureStaffListener(JavaPlugin plugin) {
        this.plugin = plugin;

        hub = Bukkit.getWorld("hub");

        entities = new ArrayList<>();

        if (MainPlugin.me.isHalloween) {
            new BukkitRunnable() {
                public void run() {
                    for (Entity e : entities) e.remove();
                    if (hub.getPlayerCount() == 0) return;
                    List<Location> locs = getNearLocations(hub.getPlayers().get(SomeUtil.randint(0,hub.getPlayerCount()-1)));
                    int[] types = SomeUtil.randints(locs.size(), 0, 3, true);
                    for (int i = 0; i < types.length; i++) {
                        entities.add(hub.spawn(locs.get(i),
                                List.of(Zombie.class,
                                        Skeleton.class,
                                        Spider.class,
                                        Creeper.class
                                ).get(types[i]), (e) -> {
                                    e.setSilent(true);
                                    e.setCollidable(false);
                                    e.getEquipment().clear();
                                }));
                    }
                }
            }.runTaskTimer(plugin, 20 * 60, 20 * 60);
            new BukkitRunnable() {
                public void run() {
                    for (Player p : Bukkit.getOnlinePlayers())
                        p.setArrowsInBody(1);
                }
            }.runTaskTimer(plugin, 20*5, 20*5);
        }

        MainPlugin.me.onDisable.add(() -> {
            for (Entity e:entities)
                e.remove();
        });

        plugin.getServer().getPluginManager()
            .registerEvents(this,plugin);
    }

    public List<Location> getNearLocations(Player p) {
        List<Location> locs = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            Location l = null;
            for (int x = 0; x < 10; x++) {
                l = p.getLocation().add(
                        SomeUtil.randint(0, 20) - 10, 0,
                        SomeUtil.randint(0, 20) - 10);
                l = l.getWorld().getHighestBlockAt(l)
                        .getLocation().add(0, 1, 0);
                if (l != null && l.getY() > 0)
                    break;
            }
            locs.add(l);
        }
        return locs;
    }

    @EventHandler
    public void onDamage(EntityDamageByEntityEvent e) {
        Entity damager = e.getDamager();

        if (MainPlugin.me.isHalloween) {
            if (damager.getWorld().equals(hub)) {
                if (damager instanceof Player && e.getEntity() instanceof LivingEntity) {
                    LivingEntity entity = (LivingEntity) e.getEntity();
                    Player player = (Player) damager;
                    if (entities.contains(entity)) {
                        entity.setVelocity(
                                entity.getLocation().toVector().subtract(
                                        player.getLocation().toVector().add(new Vector(
                                                0, player.getLocation().getPitch() / 90, 0))).multiply(2));
                        entity.setHealth(0);
                    }
                    if (List.of("TheMixRay", "PansanGG_").contains(entity.getName())) {
                        entity.setVelocity(
                                entity.getLocation().toVector().subtract(
                                        player.getLocation().toVector().add(new Vector(
                                                0, player.getLocation().getPitch() / 90, 0))).multiply(2));
                        e.setCancelled(true);
                    }
                }
            }
        }
    }
}
