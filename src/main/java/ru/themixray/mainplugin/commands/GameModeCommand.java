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

public class GameModeCommand implements CommandExecutor, TabCompleter {
    public boolean onCommand(CommandSender sender,
                             Command command,
                             String alias,
                             String[] args) {
        try {
            if (sender instanceof Player) {
                Player player = (Player) sender;
                GameMode gm = null;
                if (List.of("0","survival").contains(args[0])) gm = GameMode.SURVIVAL;
                else if (List.of("1","creative").contains(args[0])) gm = GameMode.CREATIVE;
                else if (List.of("2","adventure").contains(args[0])) gm = GameMode.ADVENTURE;
                else if (List.of("3","spectator").contains(args[0])) gm = GameMode.SPECTATOR;
                if (gm != null) {
                    if (args.length == 2 && (sender.isOp() || ((Player) sender).getWorld()
                            .getName().equals(Bukkit.getPlayer(args[1]).getWorld().getName())))
                        player = Bukkit.getPlayer(args[1]);
                    player.setGameMode(gm);
                    if (player.getName().equals(sender.getName())) {
                        sendSuccess(sender,"У " +focus("вас") + " изменился режим игры.");
                    } else {
                        sendSuccess(sender,"У " +focus(player.getName()) + " изменился режим игры.");
                    }
                    return true;
                }
            }
        } catch (Exception e) {}
        errorUsage.send(command,sender);
        return true;
    }

    private void init(JavaPlugin plugin) {
        PluginCommand cmd = plugin.getCommand("gamemode");
        cmd.setTabCompleter(this); cmd.setExecutor(this);
    }
    public GameModeCommand(JavaPlugin plugin) {
        init(plugin);
    }
    public GameModeCommand() {
        init((JavaPlugin)Bukkit.getPluginManager().getPlugins()[0]);
    }
    public List<String> onTabComplete(CommandSender sender,
                                      Command command,
                                      String alias,
                                      String[] args) {
        try {
            List<String> completers = new ArrayList<>();
            if (args.length == 1) {
                completers.add("survival");
                completers.add("creative");
                completers.add("adventure");
                completers.add("spectator");
            } else if (args.length == 2) {
                for (Player p:Bukkit.getOnlinePlayers()) {
                    completers.add(p.getName());
                }
            }
            return completers;
        } catch (Exception e) {}
        return new ArrayList<>();
    }
}
