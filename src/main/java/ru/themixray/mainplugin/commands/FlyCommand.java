package ru.themixray.mainplugin.commands;

import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import ru.themixray.mainplugin.util.errorUsage;

import java.util.ArrayList;
import java.util.List;

import static ru.themixray.mainplugin.util.SendLog.focus;
import static ru.themixray.mainplugin.util.SendLog.sendSuccess;

public class FlyCommand implements CommandExecutor, TabCompleter {
    public static String NAME = "fly";
    public JavaPlugin plugin;

    public FlyCommand(JavaPlugin plugin) {
        this.plugin = plugin;
        PluginCommand cmd = plugin.getCommand(NAME);
        cmd.setTabCompleter(this); cmd.setExecutor(this);
    }

    public List<String> onTabComplete(CommandSender sender,
                                      Command command,
                                      String alias,
                                      String[] args) {
        return new ArrayList<>();
    }

    public boolean onCommand(CommandSender sender,
                             Command command,
                             String label,
                             String[] args) {
        try {
            if (sender instanceof Player) {
                Player player = (Player) sender;
                if (player.getAllowFlight()) {
                    player.setAllowFlight(false);
                    sendSuccess(sender,focus("Ты") + " теперь не можешь летать");
                    return true;
                }
                player.setAllowFlight(true);
                sendSuccess(sender,focus("Ты") + " теперь можешь летать");
                return true;
            }

        } catch (Exception e) {}
        errorUsage.send(command,sender);
        return true;
    }
}