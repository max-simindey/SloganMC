package ru.themixray.mainplugin.commands;

import org.bukkit.Bukkit;
import org.bukkit.command.*;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import ru.themixray.mainplugin.util.errorUsage;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.bukkit.Bukkit.getEntity;
import static org.bukkit.Bukkit.getPlayer;

public class PassengerCommand implements CommandExecutor, TabCompleter {
    public boolean onCommand(CommandSender sender,
                             Command command,
                             String alias,
                             String[] args) {
        try {
            if (sender instanceof Player) {
                Player player = (Player) sender;
                if (args.length == 2) {
                    Entity first;
                    if (args[0].length() < 17) first = getPlayer(args[0]);
                    else first = getEntity(UUID.fromString(args[0]));

                    Entity second;
                    if (args[1].length() < 17) second = getPlayer(args[1]);
                    else second = getEntity(UUID.fromString(args[1]));

                    if (second != null && first != null && !second.getUniqueId().toString().equals(first.getUniqueId().toString())) {
                        first.addPassenger(second);
                    }

                    return true;
                }
            }
        } catch (Exception e) {}
        errorUsage.send(command,sender);
        return true;
    }

    private void init(JavaPlugin plugin) {
        PluginCommand cmd = plugin.getCommand("passenger");
        cmd.setTabCompleter(this); cmd.setExecutor(this);
    }
    public PassengerCommand(JavaPlugin plugin) {
        init(plugin);
    }
    public PassengerCommand() {
        init((JavaPlugin)Bukkit.getPluginManager().getPlugins()[0]);
    }
    public List<String> onTabComplete(CommandSender sender,
                                      Command command,
                                      String alias,
                                      String[] args) {
        try {
            List<String> completers = new ArrayList<>();
            for (Entity e:((Player)sender).getNearbyEntities(3,3,3)) {
                if (!e.getUniqueId().equals(((Player)sender).getUniqueId())) {
                    completers.add(e.getUniqueId().toString());
                }
            }
            return completers;
        } catch (Exception e) {}
        return new ArrayList<>();
    }
}