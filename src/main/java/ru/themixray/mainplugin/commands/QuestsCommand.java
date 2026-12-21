package ru.themixray.mainplugin.commands;

import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.util.errorUsage;

import java.util.ArrayList;
import java.util.List;

public class QuestsCommand implements CommandExecutor, TabCompleter {
    public static String NAME = "quests";
    public JavaPlugin plugin;

    public QuestsCommand(JavaPlugin plugin) {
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
                if (sender.isOp())
                    completers.add("update");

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
                if (args.length == 0) {
                    MainPlugin.me.quests.genMenu(player);
                    return true;
                } else if (player.isOp()) {
                    if (args[0].equals("update")) {
                        if (args.length == 1) {
                            MainPlugin.me.quests.setQuests(player.getName(), MainPlugin.me.quests.randomQuests(), false);
                            player.sendMessage("ваши квесты обновлены");
                            return true;
                        } else if (args.length == 2) {
                            MainPlugin.me.quests.setQuests(args[1], MainPlugin.me.quests.randomQuests(), false);
                            player.sendMessage("квесты " +args[1]+ " обновлены");
                            return true;
                        }
                    }
                }
            }
        } catch (Exception e) {e.printStackTrace();}
        return errorUsage.send(command,sender);
    }
}
