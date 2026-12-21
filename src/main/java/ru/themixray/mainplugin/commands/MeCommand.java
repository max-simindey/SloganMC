package ru.themixray.mainplugin.commands;

import net.kyori.adventure.text.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.util.LegacyColor;
import ru.themixray.mainplugin.util.errorUsage;

import java.util.ArrayList;
import java.util.List;

public class MeCommand implements CommandExecutor, TabCompleter {
    private JavaPlugin plugin;

    public boolean onCommand(CommandSender sender,
                             Command command,
                             String alias,
                             String[] args) {
        try {
            if (sender instanceof Player) {
                Player player = ((Player)sender);
                if (args.length > 0) {
                    String m = LegacyColor.YELLOW + "* " + LegacyColor.GOLD + player.getName() + " " +
                            LegacyColor.YELLOW + LegacyColor.ITALIC + String.join(" ", args);
                    TextComponent tc = MainPlugin.me.look_for_emojis(m);
                    for (Player p : Bukkit.getOnlinePlayers()) {
                        if (p.getWorld().getUID().equals(player.getWorld().getUID())
                                && p.getLocation().distance(player.getLocation()) < 25) {
                            p.sendMessage(tc);
                        }
                    }
                    return true;
                }
            }
        } catch (Exception e) {}
        errorUsage.send(command,sender);
        return true;
    }

    public MeCommand(JavaPlugin plugin) {
        this.plugin = plugin;
        PluginCommand cmd = plugin.getCommand("me");
        cmd.setTabCompleter(this); cmd.setExecutor(this);
    }
    public List<String> onTabComplete(CommandSender sender,
                                      Command command,
                                      String alias,
                                      String[] args) {
        try {
            List<String> completers = new ArrayList<>();
            if (args.length == 1 && args[1].equals("")) completers.add("гений");
            else if (args.length == 2 && args[2].equals("")) completers.add("без");
            else if (args.length == 3 && args[3].equals("")) completers.add("ни");
            return completers;
        } catch (Exception e) {}
        return new ArrayList<>();
    }
}
