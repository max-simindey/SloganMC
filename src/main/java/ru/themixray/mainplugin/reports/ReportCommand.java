package ru.themixray.mainplugin.reports;

import org.bukkit.Bukkit;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.util.errorUsage;

import java.util.ArrayList;
import java.util.List;

import static ru.themixray.mainplugin.util.SendLog.sendError;

public class ReportCommand implements CommandExecutor, TabCompleter {
    public static String NAME = "report";
    public JavaPlugin plugin;
    public ReportManager main;

    public ReportCommand(JavaPlugin plugin, ReportManager main) {
        this.plugin = plugin;
        this.main = main;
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
                for (Player p : Bukkit.getOnlinePlayers()) {
                    if (!p.getName().equals(sender.getName())) {
                        completers.add(p.getName());
                    }
                }
            }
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
                if (args.length > 0) {
                    String rep = args[0];
                    if (!rep.equals(player.getName())) {
                        if (MainPlugin.me.player.getPlayer(player).getPlayTime() > 20) {
                            main.genMainMenu(player, rep);
                            return true;
                        } else {
                            sendError(player,"Вы слишком мало играете на сервере, чтобы отправлять репорты");
                            return true;
                        }
                    }
                }
            }
        } catch (Exception e) {}
        return errorUsage.send(command,sender);
    }
}
