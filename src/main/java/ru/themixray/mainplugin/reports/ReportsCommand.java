package ru.themixray.mainplugin.reports;

import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import ru.themixray.mainplugin.util.errorUsage;

import java.util.ArrayList;
import java.util.List;

public class ReportsCommand implements CommandExecutor, TabCompleter {
    public static String NAME = "reports";
    public JavaPlugin plugin;
    public ReportManager main;

    public ReportsCommand(JavaPlugin plugin, ReportManager main) {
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
                main.genReportsMenu(player,main.getTodayReports(),true);
                return true;
            }
        } catch (Exception e) {}
        return errorUsage.send(command,sender);
    }
}
