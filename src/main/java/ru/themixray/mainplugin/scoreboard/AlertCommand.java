package ru.themixray.mainplugin.scoreboard;

import org.bukkit.Bukkit;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import ru.themixray.mainplugin.util.errorUsage;

import java.util.ArrayList;
import java.util.List;

public class AlertCommand implements CommandExecutor, TabCompleter {
    private ScoreboardManager main;

    public boolean onCommand(CommandSender sender,
                             Command command,
                             String alias,
                             String[] args) {
        try {
            if (sender instanceof Player) {
                this.main.setAlert(String.join(" ",args));
                return true;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        errorUsage.send(command,sender);
        return true;
    }

    private void init(JavaPlugin plugin) {
        PluginCommand cmd = plugin.getCommand("alert");
        cmd.setTabCompleter(this); cmd.setExecutor(this);
    }
    public AlertCommand(ScoreboardManager main, JavaPlugin plugin) {
        this.main = main;
        init(plugin);
    }
    public AlertCommand(ScoreboardManager main) {
        this.main = main;
        init((JavaPlugin)Bukkit.getPluginManager().getPlugins()[0]);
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
}
