package ru.themixray.mainplugin.commands;

import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import ru.themixray.mainplugin.util.errorUsage;

import java.util.ArrayList;
import java.util.List;

public class TableflipCommand implements CommandExecutor, TabCompleter {
    public static String NAME = "tableflip";
    public JavaPlugin plugin;

    public TableflipCommand(JavaPlugin plugin) {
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
                player.chat(String.join(" ",args)+" (╯°□°)╯︵ ┻━┻");
                return true;
            }
        } catch (Exception e) {}
        return errorUsage.send(command,sender);
    }
}
