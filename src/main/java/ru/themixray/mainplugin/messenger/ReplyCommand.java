package ru.themixray.mainplugin.messenger;

import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import ru.themixray.mainplugin.util.errorUsage;

import java.util.ArrayList;
import java.util.List;

public class ReplyCommand implements CommandExecutor, TabCompleter {
    private JavaPlugin plugin;
    private Messenger msg;

    public boolean onCommand(CommandSender sender,
                             Command command,
                             String alias,
                             String[] args) {
        try {
            if (sender instanceof Player) {
                Player player = ((Player)sender);
                if (args.length > 0) {
                    msg.replyMessage(player,String.join(" ",List.of(args)));
                    return true;
                }
            }
        } catch (Exception e) {}
        errorUsage.send(command,sender);
        return true;
    }

    public ReplyCommand(JavaPlugin plugin,Messenger msg) {
        this.msg = msg;
        this.plugin = plugin;
        PluginCommand cmd = plugin.getCommand("reply");
        cmd.setTabCompleter(this); cmd.setExecutor(this);
    }
    public List<String> onTabComplete(CommandSender sender,
                                      Command command,
                                      String alias,
                                      String[] args) {
        try {
            return new ArrayList<>();
        } catch (Exception e) {}
        return new ArrayList<>();
    }
}
