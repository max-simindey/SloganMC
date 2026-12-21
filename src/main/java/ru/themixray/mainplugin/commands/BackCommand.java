package ru.themixray.mainplugin.commands;

import org.bukkit.Location;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Vector;
import ru.themixray.mainplugin.util.errorUsage;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static ru.themixray.mainplugin.util.SendLog.focus;
import static ru.themixray.mainplugin.util.SendLog.sendSuccess;

public class BackCommand implements CommandExecutor, TabCompleter, Listener {
    public static String NAME = "back";
    public Map<String,Map<String,Vector>> backs = new HashMap<>();
    public JavaPlugin plugin;

    public BackCommand(JavaPlugin plugin) {
        this.plugin = plugin;
        PluginCommand cmd = plugin.getCommand(NAME);
        cmd.setTabCompleter(this); cmd.setExecutor(this);
        plugin.getServer().getPluginManager().registerEvents(this,plugin);
    }

    public List<String> onTabComplete(CommandSender sender,
                                      Command command,
                                      String alias,
                                      String[] args) {
        try {
            return new ArrayList<>();
        } catch (Exception e) {}
        return new ArrayList<>();
    }

    public boolean onCommand(CommandSender sender,
                             Command command,
                             String alias,
                             String[] args) {
        try {
            if (sender instanceof Player) {
                Player player = (Player) sender;
                if (backs.containsKey(player.getName())) {
                    if (backs.get(player.getName()).containsKey(player.getWorld().getName())) {
                        Vector l = backs.get(player.getName()).get(player.getWorld().getName());
                        sendSuccess(player,"Прошлая смерть: "+focus("("+l.getBlockX()+", "+l.getBlockY()+", "+l.getBlockZ()+")"));
                        return true;
                    }
                }
            }
        } catch (Exception e) {}
        return errorUsage.send(command,sender);
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent e) {
        Player player = e.getPlayer();
        if (player.hasPermission("mainplugin.cmd_back")) {
            Location loc = player.getLocation();
            if (backs.containsKey(player.getName())) {
                backs.get(player.getName()).put(loc.getWorld().getName(), loc.toVector());
            } else {
                Map<String, Vector> m = new HashMap<>();
                m.put(loc.getWorld().getName(), loc.toVector());
                backs.put(player.getName(), m);
            }
        }
    }
}
