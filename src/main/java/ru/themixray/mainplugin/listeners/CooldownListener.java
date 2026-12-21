package ru.themixray.mainplugin.listeners;

import org.bukkit.Bukkit;
import org.bukkit.command.PluginCommand;
import org.bukkit.configuration.MemorySection;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.event.ClearCacheEvent;

import java.util.HashMap;
import java.util.Map;

import static ru.themixray.mainplugin.util.SendLog.focus;
import static ru.themixray.mainplugin.util.SendLog.sendAlert;

public class CooldownListener implements Listener {
    private JavaPlugin plugin;

    public final Integer default_cooldown;
    public final Map<String,Integer> cooldowns;

    public Map<String,Map<String,Integer>> in_cooldown;

    public CooldownListener(JavaPlugin plugin) {
        this.plugin = plugin;

        default_cooldown = MainPlugin.me.file.getInt("default_cooldown");
        cooldowns = new HashMap<>();
        for (Map.Entry<String,Object> e:((MemorySection)MainPlugin.me.
                file.get("cooldowns")).getValues(false).entrySet())
            cooldowns.put(e.getKey(), (Integer) e.getValue());

        in_cooldown = new HashMap<>();

        new BukkitRunnable() {
            public void run() {
                for (Map.Entry<String,Map<String,Integer>> e:in_cooldown.entrySet()) {
                    for (Map.Entry<String,Integer> c:e.getValue().entrySet()) {
                        Player p = Bukkit.getPlayer(e.getKey());
                        if (p != null) minusCooldown(p,c.getKey(),20);
                    }
                }
            }
        }.runTaskTimer(plugin,20,20);

        plugin.getServer().getPluginManager().registerEvents(this,plugin);
    }

    public boolean isCooldown(Player p,String cmd) {
        return !p.isOp() && in_cooldown.containsKey(p.getName()) && in_cooldown.get(p.getName()).containsKey(cmd);
    }

    public void minusCooldown(Player p,String cmd,int timeout) {
        if (in_cooldown.containsKey(p.getName())) {
            if (in_cooldown.get(p.getName()).containsKey(cmd)) {
                in_cooldown.get(p.getName()).put(cmd,
                        in_cooldown.get(p.getName()).get(cmd) - timeout);
                if (in_cooldown.get(p.getName()).get(cmd) < 0)
                    in_cooldown.get(p.getName()).remove(cmd);
            }
        }
    }

    public void addCooldown(Player p,String cmd,int timeout) {
        if (!in_cooldown.containsKey(p.getName())) {
            in_cooldown.put(p.getName(),new HashMap<>());
            in_cooldown.get(p.getName()).put(cmd,timeout);
        } else if (in_cooldown.get(p.getName()).containsKey(cmd)) {
            in_cooldown.get(p.getName()).put(cmd,
                in_cooldown.get(p.getName()).get(cmd)+timeout);
        } else {
            in_cooldown.get(p.getName()).put(cmd,timeout);
        }
    }

    public int getCooldown(Player p,String cmd) {
        if (in_cooldown.containsKey(p.getName()))
            if (in_cooldown.get(p.getName()).containsKey(cmd))
                return in_cooldown.get(p.getName()).get(cmd);
        return 0;
    }

    @EventHandler
    public void onClear(ClearCacheEvent e) {
        in_cooldown.clear();
    }

    @EventHandler
    public void onCommand(PlayerCommandPreprocessEvent e) {
        Player p = e.getPlayer();

        String msg = e.getMessage();
        if (msg.startsWith("/"))
            msg = msg.substring(1);

        PluginCommand pc = Bukkit.getPluginCommand(msg.split(" ")[0]);
        if (pc != null) {
            String cmd = pc.getName();
            if (isCooldown(p,cmd)) {
                sendAlert(p, "Таймаут команды "+focus(String.valueOf(getCooldown(p,cmd)/20f))+" секунд");
                e.setCancelled(true);
                return;
            }

            addCooldown(p,cmd,cooldowns.getOrDefault(cmd,default_cooldown));
        }
    }
}
