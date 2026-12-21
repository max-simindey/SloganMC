package ru.themixray.mainplugin.commands;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.util.SomeUtil;
import ru.themixray.mainplugin.util.errorUsage;

import java.util.ArrayList;
import java.util.List;

import static ru.themixray.mainplugin.util.SendLog.focus;
import static ru.themixray.mainplugin.util.SendLog.sendSuccess;

public class RTPCommand implements CommandExecutor, TabCompleter {
    public boolean onCommand(CommandSender sender,
                             Command command,
                             String label,
                             String[] args) {
        try {
            if (sender instanceof Player) {
                Player player = (Player) sender;
                int[] cords = SomeUtil.randints(2,0,200);
                int x = MainPlugin.me.spawnProtection.lszv.get(0).getBlockX() + ((cords[0] - 100) * 100);
                int z = MainPlugin.me.spawnProtection.lszv.get(1).getBlockZ() + ((cords[1] - 100) * 100);
                int y = player.getLocation().getWorld().getHighestBlockYAt(x, z) + 1;
                player.teleport(new Location(Bukkit.getWorld("world"), x, y, z));
                sendSuccess(player,"Вы были телепортированы в " + focus("("+x+","+y+","+z+")"));
                return true;
            }
        } catch (Exception e) {}
        errorUsage.send(command,sender);
        return true;
    }
    private void init(JavaPlugin plugin) {
        PluginCommand cmd = plugin.getCommand("rtp");
        cmd.setTabCompleter(this); cmd.setExecutor(this);
    }
    public RTPCommand(JavaPlugin plugin) {
        init(plugin);
    }
    public RTPCommand() {
        init((JavaPlugin)Bukkit.getPluginManager().getPlugins()[0]);
    }
    public List<String> onTabComplete(CommandSender sender,
                                      Command command,
                                      String alias,
                                      String[] args) {
        return new ArrayList<>();
    }
}

