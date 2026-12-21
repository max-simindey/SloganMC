package ru.themixray.mainplugin.commands;

import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.util.errorUsage;

import java.util.ArrayList;
import java.util.List;

import static ru.themixray.mainplugin.util.SendLog.focus;
import static ru.themixray.mainplugin.util.SendLog.sendSuccess;

public class WorldTPCommand implements CommandExecutor, TabCompleter {
    private JavaPlugin plugin;

    public boolean onCommand(CommandSender sender,
                             Command command,
                             String alias,
                             String[] args) {
        try {
            if (sender instanceof Player && sender.hasPermission("mainplugin.cmd_world_teleport")) {
                Player player = (Player) sender;
                if (args.length == 2) player = Bukkit.getPlayer(args[1]);
                MainPlugin.me.worlds.teleport(player,args[0]);
                if (args.length == 2) sendSuccess(player,focus(args[1])+" телепортирован!");
                else sendSuccess(player,focus("Вы")+" телепортированы!");
                return true;
            } else if (sender instanceof ConsoleCommandSender) {
                if (args.length == 2) {
                    Player player = Bukkit.getPlayer(args[1]);
                    MainPlugin.me.worlds.teleport(player, args[0]);
                    sendSuccess(sender,focus(args[1])+" телепортирован!");
                    return true;
                }
            }
        } catch (Exception e) {}
        errorUsage.send(command,sender);
        return true;
    }

    private void init(JavaPlugin plugin) {
        this.plugin = plugin;
        PluginCommand cmd = plugin.getCommand("worldtp");
        cmd.setTabCompleter(this); cmd.setExecutor(this);
    }
    public WorldTPCommand(JavaPlugin plugin) {
        init(plugin);
    }
    public WorldTPCommand() {
        init((JavaPlugin)Bukkit.getPluginManager().getPlugins()[0]);
    }
    public List<String> onTabComplete(CommandSender sender,
                                      Command command,
                                      String alias,
                                      String[] args) {
        try {
            List<String> completers = new ArrayList<>();
            if (sender.isOp()) {
                if (args.length == 1) {
                    for (World w : Bukkit.getWorlds())
                        completers.add(w.getName());
                } else if (args.length == 2) {
                    for (Player w : Bukkit.getOnlinePlayers())
                        completers.add(w.getName());
                }
            }
            return completers;
        } catch (Exception e) {}
        return new ArrayList<>();
    }
}
