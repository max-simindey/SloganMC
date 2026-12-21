package ru.themixray.mainplugin.listeners;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerLoginEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.auth.PlayerLoginPassedEvent;
import ru.themixray.mainplugin.util.SendLog;
import ru.themixray.mainplugin.util.SomeUtil;

import java.util.HashMap;
import java.util.Map;

import static ru.themixray.mainplugin.listeners.SubdomainListener.rsHandler.rsTypes.ON_JOIN;
import static ru.themixray.mainplugin.listeners.SubdomainListener.rsHandler.rsTypes.ON_LOGIN;

public class SubdomainListener implements Listener {
    private JavaPlugin plugin;
    public Map<String,String> subdomains;
    public Map<String,rsHandler> handlers;

    public interface rsHandler {
        void run(Player p,rsTypes r);

        enum rsTypes {
            ON_JOIN,
            ON_LOGIN
        }
    }

    public SubdomainListener(JavaPlugin plugin) {
        this.plugin = plugin;

        this.subdomains = new HashMap<>();
        this.handlers = new HashMap<>();

        addHandler("build", (p,r) -> {
            if (r == ON_LOGIN) {
                MainPlugin.me.connectServer(p, "build");
            }
        });

        addHandler("blob", (p,r) -> {
            if (r == ON_JOIN) {
                SendLog.sendError(p, "Сервер выключен!");
            }
        });

        plugin.getServer().getPluginManager().registerEvents(this,plugin);
    }

    public void addHandler(String name, rsHandler handler) {
        handlers.put(name, handler);
    }

    public String getSubdomain(String player) {
        return subdomains.get(player);
    }

    @EventHandler
    public void onPlayerLogin(PlayerLoginEvent e) {
        Player p = e.getPlayer();

        String s = SomeUtil.hostnameToSubdomain(e.getHostname());
        if (s != null) {
            subdomains.put(p.getName(),s);
            new BukkitRunnable() {
                public void run() {
                    if (handlers.containsKey(s)) {
                        handlers.get(s).run(p, ON_JOIN);
                    }
                }
            }.runTaskLater(plugin,1);
        }
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent e) {
        Player p = e.getPlayer();
        String s = getSubdomain(p.getName());
        if (s != null) {
            if (handlers.containsKey(s))
                e.setQuitMessage("reconnect");
        }
        subdomains.remove(p.getName());
    }

    @EventHandler
    public void onPlayerLoginPassed(PlayerLoginPassedEvent e) {
        Player p = e.getPlayer();
        String s = getSubdomain(p.getName());
        if (s != null) {
            if (handlers.containsKey(s)) {
                e.setCancelled(true);
                new BukkitRunnable() {
                    public void run() {
                        handlers.get(s).run(p,ON_LOGIN);
                    }
                }.runTaskLater(plugin,1);
            }
        }
    }
}