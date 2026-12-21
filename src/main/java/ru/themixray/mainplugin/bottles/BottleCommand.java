package ru.themixray.mainplugin.bottles;

import org.bukkit.Location;
import org.bukkit.command.*;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import ru.themixray.mainplugin.util.errorUsage;

import java.util.ArrayList;
import java.util.List;

import static ru.themixray.mainplugin.util.SomeUtil.fmt;

public class BottleCommand implements CommandExecutor, TabCompleter {
    private JavaPlugin plugin;
    private BottlesManager manager;

    public BottleCommand(JavaPlugin plugin, BottlesManager manager) {
        this.plugin = plugin;
        this.manager = manager;

        PluginCommand cmd = plugin.getCommand("bottle");
        cmd.setTabCompleter(this);
        cmd.setExecutor(this);
    }

    public boolean onCommand(CommandSender sender,
                             Command command,
                             String alias,
                             String[] args) {
        try {
            if (sender instanceof Player player) {
                if (args.length >= 1) {
                    if (args[0].equals("add")) {
                        if (args.length >= 2) {
                            Location loc = player.getLocation();
                            BottleType type = BottleType.getByModel(args[1]);

                            if (type != null) {
                                BottlePosition pos = manager.createPosition(loc, type);
                                ArmorStand armor = manager.spawnBottle(pos);

                                player.sendMessage(fmt(
                                    "ваш бутыль \"{}\" ну типа заспавнен кеек на кордах \"{},{},{}\"",
                                    type.getModel(), armor.getX(), armor.getY(), armor.getZ()));
                                return true;
                            }
                        }
                    } else if (args[0].equals("remove")) {
                        Location loc = player.getLocation();

                        Entity nearest = null;
                        double nearest_distance = -1;

                        for (Entity entity : loc.getNearbyEntities(3, 3, 3)) {
                            if (manager.isBottle(entity)) {
                                double distance = entity.getLocation().distance(loc);
                                if (distance < nearest_distance || nearest_distance == -1) {
                                    nearest_distance = distance;
                                    nearest = entity;
                                }
                            }
                        }

                        if (nearest != null) {
                            manager.removePosition(manager.getPosition(nearest.getUniqueId()));
                            nearest.remove();

                            player.sendMessage("ваш бутыль ну типа УДАЛЕН");
                            return true;
                        }
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        errorUsage.send(command,sender);
        return true;
    }

    public List<String> onTabComplete(CommandSender sender,
                                      Command command,
                                      String alias,
                                      String[] args) {
        try {
            List<String> completers = new ArrayList<>();
            if (args.length == 1) {
                completers.add("add");
                completers.add("remove");
            } else if (args.length == 2) {
                if (args[0].equals("add")) {
                    completers.add("red_bottle");
                    completers.add("green_bottle");
                    completers.add("blue_bottle");
                    completers.add("can_bottle");
                }
            }
            return completers;
        } catch (Exception e) {}
        return new ArrayList<>();
    }
}
