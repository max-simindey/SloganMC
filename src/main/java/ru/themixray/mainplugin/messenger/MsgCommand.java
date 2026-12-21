package ru.themixray.mainplugin.messenger;

import org.bukkit.Bukkit;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import ru.themixray.mainplugin.util.errorUsage;

import java.util.ArrayList;
import java.util.List;

public class MsgCommand implements CommandExecutor, TabCompleter {
    private JavaPlugin plugin;
    private Messenger msg;

    public boolean onCommand(CommandSender sender,
                             Command command,
                             String alias,
                             String[] args) {
        try {
            if (sender instanceof Player) {
                Player player = ((Player)sender);
                if (args.length > 1) {
                    msg.sendMessage(player,Bukkit.getPlayer(args[0]),
                            String.join(" ",List.of(args).subList(1,args.length)));
                    return true;
                }
            }
        } catch (Exception e) {}
        errorUsage.send(command,sender);
        return true;
    }

    public MsgCommand(JavaPlugin plugin,Messenger msg) {
        this.msg = msg;
        this.plugin = plugin;
        PluginCommand cmd = plugin.getCommand("msg");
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
