package ru.themixray.mainplugin.commands;

import org.bukkit.Bukkit;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import ru.themixray.mainplugin.util.errorUsage;

import java.util.ArrayList;
import java.util.List;

import static org.bukkit.Bukkit.getServer;
import static ru.themixray.mainplugin.util.SendLog.focus;
import static ru.themixray.mainplugin.util.SendLog.sendSuccess;

public class EzhikCommand implements CommandExecutor, TabCompleter {
    public static String NAME = "ezhik";
    public JavaPlugin plugin;

    public EzhikCommand(JavaPlugin plugin) {
        this.plugin = plugin;
        PluginCommand cmd = plugin.getCommand(NAME);
        cmd.setTabCompleter(this); cmd.setExecutor(this);
    }

    public List<String> onTabComplete(CommandSender sender,
                                      Command command,
                                      String alias,
                                      String[] args) {
        try {
            List<String> completers = new ArrayList<>();

            if (args.length == 1) {
                for (Player p : Bukkit.getOnlinePlayers())
                    completers.add(p.getName());
            } else if (args.length == 2) {
                completers.add("100");
                completers.add("500");
                completers.add("1000");
            }

            return completers;
        } catch (Exception e) {}
        return new ArrayList<>();
    }

    public boolean onCommand(CommandSender sender,
                             Command command,
                             String label,
                             String[] args) {
        try {
            if (sender instanceof Player) {
                if (args.length > 0) {
                    int arrows = 1000;
                    if (args.length == 2) {
                        arrows = Integer.parseInt(args[1]);
                        if (arrows > 5000) {
                            arrows = 5000;
                        }
                    }
                    Player player = getServer().getPlayer(args[0]);
                    player.setArrowsInBody(arrows);
                    sendSuccess(sender, focus(player.getName()) + " ежик");
                } else {
                    Player player = (Player) sender;
                    player.setArrowsInBody(1000);
                    sendSuccess(sender, focus("Ты") + " ежик");
                }
                return true;
            }
        } catch (Exception e) {}
        errorUsage.send(command,sender);
        return true;
    }
}