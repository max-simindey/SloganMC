package ru.themixray.mainplugin.messenger;

import org.bukkit.Bukkit;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.util.LegacyColor;
import ru.themixray.mainplugin.util.errorUsage;

import java.util.ArrayList;
import java.util.List;

public class IgnoreCommand implements CommandExecutor, TabCompleter {
    private JavaPlugin plugin;
    private Messenger msg;

    public boolean onCommand(CommandSender sender,
                             Command command,
                             String alias,
                             String[] args) {
        try {
            if (sender instanceof Player) {
                Player player = ((Player)sender);
                if (args.length == 1) {
                    Player ignored = Bukkit.getPlayer(args[0]);
                    if (!player.getName().equals(args[0])) {
                        if (msg.addIgnore(player, ignored)) {
                            player.sendMessage(LegacyColor.GRAY + "[" + LegacyColor.GREEN + "✔" + LegacyColor.GRAY + "] " + LegacyColor.GREEN + args[0] + LegacyColor.DARK_GREEN + " добавлен в чс");
                            return true;
                        } else if (msg.removeIgnore(player, ignored)) {
                            player.sendMessage(LegacyColor.GRAY + "[" + LegacyColor.GREEN + "✔" + LegacyColor.GRAY + "] " + LegacyColor.GREEN + args[0] + LegacyColor.DARK_GREEN + " убран из чс");
                            return true;
                        }
                    }
                } else {
                    player.sendMessage(LegacyColor.GRAY + "[" + LegacyColor.GREEN + "✔" + LegacyColor.GRAY + "] " + LegacyColor.GREEN + "Черный список:");
                    List<Integer> ignored = msg.getIgnore(player.getName());
                    if (!ignored.isEmpty())
                        for (Integer i:ignored)
                            player.sendMessage(LegacyColor.GRAY + "[" + LegacyColor.WHITE + "-" + LegacyColor.GRAY + "] " +
                                    LegacyColor.WHITE + MainPlugin.me.player.getPlayer(i).getName());
                    else player.sendMessage(LegacyColor.GRAY + "[" + LegacyColor.WHITE + "-" + LegacyColor.GRAY + "] " + LegacyColor.WHITE + "Пусто...");
                    return true;
                }
            }
        } catch (Exception e) {e.printStackTrace();}
        errorUsage.send(command,sender);
        return true;
    }

    public IgnoreCommand(JavaPlugin plugin,Messenger msg) {
        this.msg = msg;
        this.plugin = plugin;
        PluginCommand cmd = plugin.getCommand("ignore");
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
}
