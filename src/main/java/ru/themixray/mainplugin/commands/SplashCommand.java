package ru.themixray.mainplugin.commands;

import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.util.SomeUtil;
import ru.themixray.mainplugin.util.errorUsage;

import java.util.ArrayList;
import java.util.List;

public class SplashCommand implements CommandExecutor, TabCompleter {
    public JavaPlugin plugin;

    public boolean onCommand(CommandSender sender,
                             Command command,
                             String alias,
                             String[] args) {
        try {
            if (sender instanceof Player) {
                Player player = (Player) sender;
                if (args[0].equals("set")) {
                    MainPlugin.me.scoreboard.splash_now = String.join(" ",List.of(args).subList(1,args.length));
                    player.sendMessage("Установлен сплеш \""+MainPlugin.me.scoreboard.splash_now+"\"");
                    return true;
                } else if (args[0].equals("roll")) {
                    MainPlugin.me.scoreboard.splash_now = MainPlugin.me.scoreboard.splashes.get(SomeUtil.randint(0,MainPlugin.me.scoreboard.splashes.size()-1));
                    player.sendMessage("Установлен сплеш \""+MainPlugin.me.scoreboard.splash_now+"\"");
                    return true;
                }
            }
        } catch (Exception e) {}
        errorUsage.send(command,sender);
        return true;
    }

    public SplashCommand(JavaPlugin plugin) {
        this.plugin = plugin;
        PluginCommand cmd = plugin.getCommand("splash");
        cmd.setTabCompleter(this); cmd.setExecutor(this);
    }

    public List<String> onTabComplete(CommandSender sender,
                                      Command command,
                                      String alias,
                                      String[] args) {
        try {
            List<String> completers = new ArrayList<>();

            if (args.length == 1) {
                completers.add("set");
                completers.add("roll");
            }

            return completers;
        } catch (Exception e) {}
        return new ArrayList<>();
    }
}
