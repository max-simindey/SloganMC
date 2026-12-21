

package ru.themixray.mainplugin.commands;

import java.util.*;

import org.bukkit.Bukkit;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.plugin.java.JavaPlugin;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.util.LegacyColor;
import ru.themixray.mainplugin.util.errorUsage;

import static ru.themixray.mainplugin.util.SendLog.*;

public class ColorCommand implements CommandExecutor, TabCompleter {
    public boolean onCommand(CommandSender sender,
                             Command command,
                             String label,
                             String[] args) {
        try {
            if (sender instanceof Player) {
                Player player = (Player) sender;
                if (args.length >= 2) {
                    MainPlugin.me.onRawChat(
                        new AsyncPlayerChatEvent(
                                false,
                                player,
                                LegacyColor.colored(String.join(" ",Arrays.copyOfRange(args,1,args.length)),args[0]),
                                new HashSet<>(player.getWorld().getPlayers())
                        )
                    );
                    return true;
                }
                if (args.length == 1 && Objects.equals(args[0], "all")) {
                    sendSuccess(sender,"Все цвета: ");
                    Map<String, String> colors = LegacyColor.dict();
                    for (Map.Entry<String,String> e : colors.entrySet())
                        sendList(sender,focus(e.getKey()+" ")+e.getValue());
                    return true;
                }
            }
        } catch (Exception e) {}
        errorUsage.send(command,sender);
        return true;
    }
    private void init(JavaPlugin plugin) {
        PluginCommand cmd = plugin.getCommand("color");
        cmd.setTabCompleter(this); cmd.setExecutor(this);
    }
    public ColorCommand(JavaPlugin plugin) {
        init(plugin);
    }
    public ColorCommand() {
        init((JavaPlugin) Bukkit.getPluginManager().getPlugins()[0]);
    }
    public List<String> onTabComplete(CommandSender sender,
                                      Command command,
                                      String alias,
                                      String[] args) {
        List<String> completers = new ArrayList<>();
        if (Objects.equals(args[0],"")) {
            for (Object k: LegacyColor.dict().keySet()) {
                completers.add((String)k);
            }
            completers.add("all");
        }
        return completers;
    }
}
