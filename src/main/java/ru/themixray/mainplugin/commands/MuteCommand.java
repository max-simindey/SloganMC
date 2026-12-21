package ru.themixray.mainplugin.commands;

import org.bukkit.Bukkit;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.plugin.java.JavaPlugin;
import ru.themixray.mainplugin.event.PlayerChatEvent;
import ru.themixray.mainplugin.util.LegacyColor;
import ru.themixray.mainplugin.util.errorUsage;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class MuteCommand implements CommandExecutor, TabCompleter, Listener {
    public static String NAME = "mute";
    public JavaPlugin plugin;
    public static List<String> muted = new ArrayList<>();

    public MuteCommand(JavaPlugin plugin) {
        this.plugin = plugin;
        PluginCommand cmd = plugin.getCommand(NAME);
        cmd.setTabCompleter(this); cmd.setExecutor(this);
        plugin.getServer().getPluginManager()
            .registerEvents(this,plugin);
    }

    @EventHandler
    public void onChat(PlayerChatEvent e) {
        if (muted.contains(e.getPlayer().getName())) {
            e.getPlayer().sendMessage(LegacyColor.GRAY + "[" + LegacyColor.RED + "✖" + LegacyColor.GRAY + "] " + LegacyColor.RED + "Ты замучен!");
            e.setCancelled(true);
        }
    }

    @EventHandler
    public void onCommand(PlayerCommandPreprocessEvent e) {
        String cmd = e.getMessage().split(" ")[0];
        if (cmd.startsWith("/")) cmd = cmd.substring(1);

        PluginCommand cdd = Bukkit.getPluginCommand(cmd);
        if (cdd == null) return;
        List<String> names = Objects.requireNonNullElse(cdd.getAliases(),new ArrayList<>());
        names.add(cdd.getName());

        boolean contains = false;

        for (String j:names) {
            if (List.of("me","shrug","tableflip","unflip","msg").contains(j)) {
                contains = true;
                break;
            }
        }

        if (contains) {
            if (muted.contains(e.getPlayer().getName())) {
                e.getPlayer().sendMessage(LegacyColor.GRAY + "[" + LegacyColor.RED + "✖" + LegacyColor.GRAY + "] " + LegacyColor.RED + "Ты замучен!");
                e.setCancelled(true);
            }
        }
    }

    public List<String> onTabComplete(CommandSender sender,
                                      Command command,
                                      String alias,
                                      String[] args) {
        try {
            List<String> completers = new ArrayList<>();
            if (args.length == 1)
                for (Player p: Bukkit.getOnlinePlayers())
                    completers.add(p.getName());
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
                if (muted.contains(args[0])) {
                    muted.remove(args[0]);
                    player.sendMessage(LegacyColor.GRAY +"["+ LegacyColor.GREEN +"✔"+ LegacyColor.GRAY +"] "+ LegacyColor.GREEN +args[0]+ LegacyColor.DARK_GREEN +" размучен");
                    return true;
                } else {
                    muted.add(args[0]);
                    player.sendMessage(LegacyColor.GRAY +"["+ LegacyColor.GREEN +"✔"+ LegacyColor.GRAY +"] "+ LegacyColor.GREEN +args[0]+ LegacyColor.DARK_GREEN +" замучен");
                    return true;
                }
            } else if (sender instanceof ConsoleCommandSender) {
                if (muted.contains(args[0])) {
                    muted.remove(args[0]);
                    sender.sendMessage(LegacyColor.GRAY +"["+ LegacyColor.GREEN +"✔"+ LegacyColor.GRAY +"] "+ LegacyColor.GREEN +args[0]+ LegacyColor.DARK_GREEN +" размучен");
                    return true;
                } else {
                    muted.add(args[0]);
                    sender.sendMessage(LegacyColor.GRAY +"["+ LegacyColor.GREEN +"✔"+ LegacyColor.GRAY +"] "+ LegacyColor.GREEN +args[0]+ LegacyColor.DARK_GREEN +" замучен");
                    return true;
                }
            }
        } catch (Exception e) {}
        return errorUsage.send(command,sender);
    }
}
