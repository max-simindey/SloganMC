package ru.themixray.mainplugin.privileges;

import org.bukkit.Bukkit;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.util.errorUsage;

import java.util.ArrayList;
import java.util.List;

import static org.bukkit.Bukkit.getPlayer;

public class PrivilegeCommand implements CommandExecutor, TabCompleter {
    public RolesManager main;

    public boolean onCommand(CommandSender sender,
                             Command command,
                             String alias,
                             String[] args) {
        try {
            if (sender instanceof ConsoleCommandSender || sender.isOp()) {
                if (args.length == 2) {
                    MainPlugin.me.player.getPlayer(args[0]).setPrivilege(args[1]);
                    Player player = Bukkit.getPlayer(args[0]);
                    if (player != null) {
                        RolesManager.updatePermissions(player, main.getRoles(player));
                        main.sendPrefix(player);
                    }
                    sender.sendMessage(args[0] + " установлена привилегия " + args[1]);
                    return true;
                } else if (args.length == 1) {
                    sender.sendMessage(args[0] + " привилегия " + MainPlugin.me.player.getPlayer(args[0]).getPrivilege());
                    return true;
                }

            }
        } catch (Exception e) {}
        errorUsage.send(command,sender);
        return true;
    }

    public PrivilegeCommand(JavaPlugin plugin, RolesManager main) {
        PluginCommand cmd = plugin.getCommand("privilege");
        cmd.setTabCompleter(this); cmd.setExecutor(this);
        this.main = main;
    }

    public List<String> onTabComplete(CommandSender sender,
                                      Command command,
                                      String alias,
                                      String[] args) {
        try {
            List<String> completers = new ArrayList<>();
            if (args.length == 1) {
                for (Player p:Bukkit.getOnlinePlayers())
                    completers.add(p.getName());
            }
            return completers;
        } catch (Exception e) {}
        return new ArrayList<>();
    }
}
