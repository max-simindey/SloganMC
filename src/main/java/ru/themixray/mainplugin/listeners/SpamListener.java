package ru.themixray.mainplugin.listeners;

import org.bukkit.BanList;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.event.PlayerChatEvent;

import java.util.*;

public class SpamListener implements Listener {
    public JavaPlugin plugin;
    public Map<String, List<String>> msgs = new HashMap<>();
    public Map<String, Long> delays = new HashMap<>();
    public List<String> anti_ddos;

    public SpamListener(JavaPlugin plugin) {
        this.plugin = plugin;
        anti_ddos = plugin.getConfig().getStringList("anti-ddos");
        plugin.getServer()
            .getPluginManager()
            .registerEvents(
                this, plugin);
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        msgs.put(e.getPlayer().getName(),new ArrayList<>());
        delays.put(e.getPlayer().getName(),0l);
    }

    @EventHandler
    public void onLeave(PlayerQuitEvent e) {
        msgs.remove(e.getPlayer().getName());
        delays.remove(e.getPlayer().getName());
    }

    public void onCommand(PlayerCommandPreprocessEvent e)  {
        for (String s:anti_ddos) {
            if (e.getMessage().contains(s)) {
                e.setCancelled(true);
                return;
            }
        }
    }

    @EventHandler(priority = EventPriority.LOW)
    public void onChat(PlayerChatEvent e) {
        String n = e.getPlayer().getName();
        List<String> l = msgs.get(n);
        String m = e.getRawMessage();
        Long d = System.currentTimeMillis();
        if (l.size() >= 5 && delays.get(n)+1000 > d) {
            l = l.subList(l.size()-5, l.size());
            boolean i = true;
            for (String k:l) {
                if (!k.equals(m)) {
                    i = false;
                    break;
                }
            }
            if (i == true) {
                e.setCancelled(true);
                new BukkitRunnable() {
                    @Override
                    public void run() {
                        String reason = "спам";
                        Calendar cal = Calendar.getInstance();
                        cal.setTime(new Date());
                        cal.add(Calendar.HOUR, 1);
                        MainPlugin.me.loggerCord.send("`консоль` забанил гниду `"+n+"` по причине\n`"+reason+"`");
                        Player gn = Bukkit.getPlayer(n);
                        gn.getWorld().strikeLightningEffect(gn.getLocation());
                        Bukkit.getBanList(BanList.Type.NAME).addBan(n,reason,cal.getTime(),null);
                        Bukkit.getPlayer(n).kickPlayer(reason);
                    }
                }.runTask(plugin);
            }
        }
        l.add(m);
        msgs.put(n,l);
        delays.put(n,d);

        for (String s:anti_ddos) {
            if (e.getRawMessage().contains(s)) {
                e.setCancelled(true);
                return;
            }
        }
    }
}