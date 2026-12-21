package ru.themixray.mainplugin.commands;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.util.errorUsage;

import java.util.ArrayList;
import java.util.List;

import static ru.themixray.mainplugin.util.SendLog.*;

public class GetLocationCommand implements CommandExecutor, TabCompleter {
    public JavaPlugin plugin;

    public boolean onCommand(CommandSender sender,
                             Command command,
                             String alias,
                             String[] args) {
        try {
            if (sender instanceof Player) {
                Player player = (Player) sender;
                Player p = Bukkit.getPlayer(args[0]);
                Location l;
                if (p != null) l = p.getLocation();
                else l = MainPlugin.me.saves.getSection(args[0])
                    .getLocation(player.getWorld().getName()).getLoc();

                sendSuccess(player,"Позиция " + focus(args[0]));
                sendList(player,"X: " + focus(String.valueOf(l.getX())));
                sendList(player,"Y: " + focus(String.valueOf(l.getY())));
                sendList(player,"Z: " + focus(String.valueOf(l.getZ())));
                sendList(player,"Yaw: " + focus(String.valueOf(l.getYaw())));
                sendList(player,"Pitch: " + focus(String.valueOf(l.getPitch())));
                sendList(player,"World: " + focus(l.getWorld().getName()));
                return true;
            }
        } catch (Exception e) {e.printStackTrace();}
        errorUsage.send(command,sender);
        return true;
    }

    private void init(JavaPlugin plugin) {
        this.plugin = plugin;
        PluginCommand cmd = plugin.getCommand("gloc");
        cmd.setTabCompleter(this); cmd.setExecutor(this);
    }
    public GetLocationCommand(JavaPlugin plugin) {
        init(plugin);
    }
    public GetLocationCommand() {
        init((JavaPlugin)Bukkit.getPluginManager().getPlugins()[0]);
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
