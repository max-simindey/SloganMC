package ru.themixray.mainplugin.commands;

import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import ru.themixray.mainplugin.util.errorUsage;

import java.util.ArrayList;
import java.util.List;

public class _TemplateCommand implements CommandExecutor, TabCompleter {
    public static String NAME = "commandTemplate";
    public JavaPlugin plugin;

    public _TemplateCommand(JavaPlugin plugin) {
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
            /*
            if (args.length == 1)
                for (Player p:Bukkit.getOnlinePlayers())
                    completers.add(p.getName());
            */
            return completers;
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
                // Code
                return true;
            } else if (sender instanceof ConsoleCommandSender) {
                // Code
                return true;
            }
        } catch (Exception e) {}
        return errorUsage.send(command,sender);
    }
}
