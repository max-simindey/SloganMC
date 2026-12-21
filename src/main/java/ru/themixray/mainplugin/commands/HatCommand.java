package ru.themixray.mainplugin.commands;

import org.bukkit.Bukkit;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.util.SomeUtil;
import ru.themixray.mainplugin.util.LegacyColor;
import ru.themixray.mainplugin.util.errorUsage;

import java.util.ArrayList;
import java.util.List;

public class HatCommand implements CommandExecutor, TabCompleter {
    public JavaPlugin plugin;

    public boolean onCommand(CommandSender sender,
                             Command command,
                             String alias,
                             String[] args) {
        try {
            if (sender instanceof Player) {
                Player player = (Player) sender;
                if (args[0].equals("reset")) {
                    if (player.getWorld().getName().endsWith("hub")) {
                        MainPlugin.me.sgplus.getElement(player.getName()).setHatNow("");
                        player.getInventory().setHelmet(null);
                        SomeUtil.sendActionBar(player, LegacyColor.RED + "С вас снята шляпа!");
                        return true;
                    }
                }
            }
        } catch (Exception e) {}
        errorUsage.send(command,sender);
        return true;
    }

    public HatCommand(JavaPlugin plugin) {
        this.plugin = plugin;
        PluginCommand cmd = plugin.getCommand("hat");
        cmd.setTabCompleter(this); cmd.setExecutor(this);
    }
    public HatCommand() {
        this((JavaPlugin) Bukkit.getPluginManager().getPlugins()[0]);
    }

    public List<String> onTabComplete(CommandSender sender,
                                      Command command,
                                      String alias,
                                      String[] args) {
        try {
            List<String> completers = new ArrayList<>();
            if (args.length == 1 && args[0].equals("")) {
                completers.add("reset");
            }
            return completers;
        } catch (Exception e) {}
        return new ArrayList<>();
    }
}