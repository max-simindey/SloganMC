package ru.themixray.mainplugin.commands;

import org.bukkit.Bukkit;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import ru.themixray.mainplugin.util.errorUsage;

import java.util.ArrayList;
import java.util.List;

import static ru.themixray.mainplugin.util.SendLog.sendSuccess;

public class AdvsCommand implements CommandExecutor, TabCompleter {
    public JavaPlugin plugin;

    public boolean onCommand(CommandSender sender,
                             Command command,
                             String alias,
                             String[] args) {
        try {
            Player p = Bukkit.getPlayer(args[1]);
            if (args[0].equals("grant")) {
                sendSuccess(sender,"У него далась ачивка");
            } else if (args[0].equals("revoke")) {
                sendSuccess(sender,"У него убралась ачивка");
            }
            return true;
        } catch (Exception e) {}
        errorUsage.send(command,sender);
        return true;
    }

    public AdvsCommand(JavaPlugin plugin) {
        this.plugin = plugin;
        PluginCommand cmd = plugin.getCommand("advs");
        cmd.setTabCompleter(this); cmd.setExecutor(this);
    }

    public List<String> onTabComplete(CommandSender sender,
                                      Command command,
                                      String alias,
                                      String[] args) {
        try {
            List<String> completers = new ArrayList<>();

            if (args.length == 1) {
                completers.add("grant");
                completers.add("revoke");
            } else if (args.length == 2) {
                for (Player p:Bukkit.getOnlinePlayers())
                    completers.add(p.getName());
            } else if (args.length == 3) {
            }

            return completers;
        } catch (Exception e) {}
        return new ArrayList<>();
    }
}
