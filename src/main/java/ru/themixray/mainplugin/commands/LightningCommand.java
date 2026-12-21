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

public class LightningCommand implements CommandExecutor, TabCompleter {
    public static String NAME = "lighting";
    public JavaPlugin plugin;

    public LightningCommand(JavaPlugin plugin) {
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
            if (args.length == 1)
                for (Player p:Bukkit.getOnlinePlayers())
                    completers.add(p.getName());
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
                Player player = (Player) sender;
                if (args.length > 0) player = getServer().getPlayer(args[0]);
                player.getWorld().strikeLightning(player.getLocation());

                if (args.length > 0) {
                    sendSuccess(sender,"Теперь у " + focus(player.getName() + " " + player.getHealth()) + " хп");
                } else {
                    sendSuccess(sender,"Теперь у " + focus("тебя " + player.getHealth()) + " хп");
                }
                return true;
            }
        } catch (Exception e) {}
        errorUsage.send(command,sender);
        return true;
    }
}