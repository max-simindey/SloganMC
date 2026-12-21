package ru.themixray.mainplugin.commands;

import org.bukkit.Bukkit;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.java.JavaPlugin;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.util.errorUsage;

import java.util.*;

import static ru.themixray.mainplugin.util.SendLog.focus;
import static ru.themixray.mainplugin.util.SendLog.sendSuccess;

public class VanishCommand implements CommandExecutor, TabCompleter, Listener {
    public Map<UUID,List<String>> vanished = new HashMap<>();
    public JavaPlugin plugin;

    public boolean onCommand(CommandSender sender,
                             Command command,
                             String alias,
                             String[] args) {
        try {
            if (sender instanceof Player) {
                Player player = (Player) sender;

                Player p;
                if (args.length == 0) p = player;
                else p = Bukkit.getPlayer(args[0]);

                if (vanished.containsKey(p.getUniqueId())) {
                    List<String> m = vanished.get(p.getUniqueId());
                    p.setDisplayName(m.get(0));
                    p.setPlayerListName(m.get(1));
                    for (Player pl:Bukkit.getOnlinePlayers())
                        pl.showPlayer(plugin, p);
                    vanished.remove(p.getUniqueId());
                    sendSuccess(sender,focus(p.getName())+" отванишен");
                    MainPlugin.me.sendPlayerJoin(p);
                    //MainPlugin.me.holo.ph.addPlayer(p);
                } else {
                    MainPlugin.me.sendPlayerQuit(p);
                    vanished.put(p.getUniqueId(),List.of(
                        p.getDisplayName(),p.getPlayerListName()));
                    p.setDisplayName("§§§§");
                    p.setPlayerListName("§§§§");
                    for (Player pl:Bukkit.getOnlinePlayers())
                        pl.hidePlayer(plugin, p);
                    sendSuccess(sender,focus(p.getName())+" в ванише");
                    //MainPlugin.me.holo.ph.removePlayer(p);
                }

                return true;
            }
        } catch (Exception e) {}
        errorUsage.send(command,sender);
        return true;
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent e) {
        for (UUID k : vanished.keySet()) e.getPlayer().hidePlayer(plugin, Bukkit.getPlayer(k));
    }

    private void init(JavaPlugin plugin) {
        this.plugin = plugin;
        PluginCommand cmd = plugin.getCommand("vanish");
        cmd.setTabCompleter(this);
        cmd.setExecutor(this);
        plugin.getServer().getPluginManager()
            .registerEvents(this,plugin);
    }
    public VanishCommand(JavaPlugin plugin) {
        init(plugin);
    }
    public VanishCommand() {
        init((JavaPlugin)Bukkit.getPluginManager().getPlugins()[0]);
    }
    public List<String> onTabComplete(CommandSender sender,
                                      Command command,
                                      String alias,
                                      String[] args) {
        try {
            List<String> completers = new ArrayList<>();
            if (args.length == 0)
                for (Player p:Bukkit.getOnlinePlayers())
                    completers.add(p.getName());
            return completers;
        } catch (Exception e) {}
        return new ArrayList<>();
    }
}
