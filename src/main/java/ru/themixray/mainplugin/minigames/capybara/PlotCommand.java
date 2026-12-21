package ru.themixray.mainplugin.minigames.capybara;

import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.util.errorUsage;

import java.util.ArrayList;
import java.util.List;

public class PlotCommand implements CommandExecutor, TabCompleter {
    public JavaPlugin plugin;

    public boolean onCommand(CommandSender sender,
                             Command command,
                             String alias,
                             String[] args) {
        try {
            if (sender instanceof Player) {
                Player player = (Player) sender;
                if (player.getWorld().getName().equals(
                        MainPlugin.me.capybara.world.getName())) {
                    if (args[0].equals("tp")) {
                        MainPlugin.me.capybara.teleportToPlot(player,
                            MainPlugin.me.capybara.getPlotFromPlayer(args[1]));
                        return true;
                    } else if (args[0].equals("home")) {
                        MainPlugin.me.capybara.teleportToPlot(player);
                        return true;
                    }
                }
            }
        } catch (Exception e) {}
        errorUsage.send(command,sender);
        return true;
    }

    public PlotCommand(JavaPlugin plugin) {
        this.plugin = plugin;
        PluginCommand cmd = plugin.getCommand("plot");
        cmd.setTabCompleter(this); cmd.setExecutor(this);
    }

    public List<String> onTabComplete(CommandSender sender,
                                      Command command,
                                      String alias,
                                      String[] args) {
        try {
            List<String> completers = new ArrayList<>();

            if (args.length == 1) {
                completers.add("tp");
                completers.add("home");
            } else if (args.length == 2) {
                if (args[0].equals("tp"))
                    for (Player p : ((Player) sender)
                            .getWorld().getPlayers())
                        completers.add(p.getName());
            }

            return completers;
        } catch (Exception e) {}
        return new ArrayList<>();
    }
}
