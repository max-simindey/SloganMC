package ru.themixray.mainplugin.commands;

import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import ru.themixray.mainplugin.util.errorUsage;

import java.util.ArrayList;
import java.util.List;

import static ru.themixray.mainplugin.util.SendLog.focus;
import static ru.themixray.mainplugin.util.SendLog.sendSuccess;

public class BGMCommand implements CommandExecutor, TabCompleter {
    public static String NAME = "bgm";
    public JavaPlugin plugin;

    public BGMCommand(JavaPlugin plugin) {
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
            Player sp = ((Player)sender);
            if (BuildersCommand.main_builders.contains(sp.getName()) &&
                sp.getWorld().getName().equals("building")) {
                if (args.length == 1) {
                    completers.add("survival");
                    completers.add("creative");
                    completers.add("adventure");
                    completers.add("spectator");
                } else if (args.length == 2) {
                    for (Player p : sp.getWorld().getPlayers()){
                        completers.add(p.getName());
                    }
                }
                return completers;
            }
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
                if (BuildersCommand.main_builders.contains(player.getName()) &&
                        player.getWorld().getName().equals("building")) {
                    GameMode gm = null;
                    if (List.of("0","survival").contains(args[0])) gm = GameMode.SURVIVAL;
                    else if (List.of("1","creative").contains(args[0])) gm = GameMode.CREATIVE;
                    else if (List.of("2","adventure").contains(args[0])) gm = GameMode.ADVENTURE;
                    else if (List.of("3","spectator").contains(args[0])) gm = GameMode.SPECTATOR;
                    if (gm != null) {
                        if (args.length == 2) player = Bukkit.getPlayer(args[1]);
                        if (player.getWorld().getName().equals("building")) {
                            player.setGameMode(gm);
                            if (player.getName().equals(sender.getName())) {
                                sendSuccess(sender,"У " + focus("вас") + " изменился режим игры.");
                            } else {
                                sendSuccess(sender,"У " + focus(player.getName()) + " изменился режим игры.");
                            }
                            return true;
                        }
                    }
                }
            }
        } catch (Exception e) {}
        return errorUsage.send(command,sender);
    }
}
