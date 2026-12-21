package ru.themixray.mainplugin.flyingtext;

import org.bukkit.*;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import ru.themixray.mainplugin.util.LegacyColor;

public class HurtListener implements Listener {
    private JavaPlugin plugin;
    private HologramManager holo;

    public HurtListener(JavaPlugin plugin,
                        HologramManager holo) {
        this.plugin = plugin;
        this.holo = holo;

        Bukkit.getServer().getPluginManager()
                .registerEvents(this,plugin);
    }

    @EventHandler
    public void onDamageEntity(EntityDamageByEntityEvent e) {
        if (!e.isCancelled()) {
            if (e.getDamager() instanceof Player) {
                Player damager = (Player) e.getDamager();
                Entity entity  = e.getEntity();

                HologramManager.hologram h = holo.createHologram(
                    entity.getLocation().add(0,entity.getBoundingBox().getHeight()/2,0),
                        LegacyColor.RED +Math.round(e.getFinalDamage())+"♥");
                for (Player p:damager.getWorld().getPlayers())
                    if (!damager.getUniqueId().equals(p.getUniqueId())) h.hideFor(p);
                new BukkitRunnable() {
                    public void run() {
                        h.hide();
                        new BukkitRunnable() {
                            public void run() {
                                h.remove();
                            }
                        }.runTaskLater(plugin,20);
                    }
                }.runTaskLater(plugin,40);
            }
        }
    }
}
