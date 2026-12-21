package ru.themixray.mainplugin.commands;

import org.bukkit.Bukkit;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.util.errorUsage;

import java.util.ArrayList;
import java.util.List;

public class RPCommand implements CommandExecutor, TabCompleter {
    public JavaPlugin plugin;

    public boolean onCommand(CommandSender sender,
                             Command command,
                             String alias,
                             String[] args) {
        try {
            if (sender.isOp()) {
                if (args.length == 2) {
                    Player p = Bukkit.getPlayer(args[1]);
                    if (p != null) {
                        if (args[0].equals("send")) {
                            MainPlugin.me.resourcepack.sendResourcePack(p);
                            sender.sendMessage(p.getName()+" получил ресурспак");
                            return true;
                        } else if (args[0].equals("has")) {
                            sender.sendMessage("У "+p.getName()+" ресурспак как "+
                                    MainPlugin.me.resourcepack.hasResourcePack(p));
                            return true;
                        }
                    }
                }
                if (args[0].equals("reload")) {
                    sender.sendMessage("ресурспак перезагружен");
                    MainPlugin.me.resourcepack.reload();
                    return true;
                }
            }
        } catch (Exception e) {}
        errorUsage.send(command,sender);
        return true;
    }

    public RPCommand(JavaPlugin plugin) {
        this.plugin = plugin;
        PluginCommand cmd = plugin.getCommand("rp");
        cmd.setTabCompleter(this); cmd.setExecutor(this);
    }

    public List<String> onTabComplete(CommandSender sender,
                                      Command command,
                                      String alias,
                                      String[] args) {
        try {
            List<String> completers = new ArrayList<>();
            if (args.length == 1) {
                completers.add("has");
                completers.add("send");
                completers.add("reload");
            } else if (args.length == 2) {
                if (sender.isOp() && List.of("has","send").contains(args[0])) {
                    for (Player p : Bukkit.getOnlinePlayers()) {
                        completers.add(p.getName());
                    }
                }
            }
            return completers;
        } catch (Exception e) {}
        return new ArrayList<>();
    }
}
