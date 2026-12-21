package ru.themixray.mainplugin.listeners;

import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.HashMap;
import java.util.Map;

public class AFKListener implements Listener {
    private JavaPlugin plugin;

    private Map<Player, Long> last_moved;

    private static final long AFK_TIMEOUT = 1000 * 60 * 20;

    public AFKListener(JavaPlugin plugin) {
        this.plugin = plugin;

        last_moved = new HashMap<>();

        new BukkitRunnable() {
            public void run() {
                long now = System.currentTimeMillis();

                for (Map.Entry<Player, Long> e : last_moved.entrySet())
                    if (now - e.getValue() > AFK_TIMEOUT) {
                        e.getKey().kick(Component.text("Вы не двигались более 20 минут."));
                        last_moved.remove(e.getKey());
                    }
            }
        }.runTaskTimer(plugin,
                20*60,
                20*60);

        plugin.getServer().getPluginManager().registerEvents(this,plugin);
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        last_moved.put(e.getPlayer(), System.currentTimeMillis());
    }

    @EventHandler
    public void onMove(PlayerMoveEvent e) {
        last_moved.put(e.getPlayer(), System.currentTimeMillis());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        last_moved.remove(e.getPlayer());
    }
}
