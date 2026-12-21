package ru.themixray.mainplugin.commands;

import org.bukkit.Bukkit;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import ru.themixray.mainplugin.util.CustomTextures;
import ru.themixray.mainplugin.util.errorUsage;

import java.util.ArrayList;
import java.util.List;

import static ru.themixray.mainplugin.util.SendLog.focus;
import static ru.themixray.mainplugin.util.SendLog.sendSuccess;

public class BumpCommand implements CommandExecutor, TabCompleter {
    public JavaPlugin plugin;

    public boolean onCommand(CommandSender sender,
                             Command command,
                             String alias,
                             String[] args) {
        try {
            Player player;

            if (args.length == 0) {
                player = (Player) sender;
                sendSuccess(sender,focus("Ты") + " бампнут!");
            } else {
                player = Bukkit.getPlayer(args[0]);
                sendSuccess(sender,focus(player.getName()) + " бампнут!");
            }

            Player finalPlayer = player;

            String bump_type = "bump";
            if (args.length >= 2) bump_type = args[1];

            if (bump_type.equals("bump")) {
                player.sendTitle(CustomTextures.me.getCustomChar("memes/borzoi"), "", 6, 5, 15);
                player.playSound(player.getLocation(), "custom:custom.bump", 1, 1);
                return true;
            } else if (bump_type.equals("alarm")) {
                player.sendTitle(CustomTextures.me.getCustomChar("memes/alarm-1"), "", 6, 15, 20);
                new BukkitRunnable() {
                    public void run() {
                        finalPlayer.sendTitle(CustomTextures.me.getCustomChar("memes/alarm-2"), "", 6, 15, 20);
                        new BukkitRunnable() {
                            public void run() {
                                finalPlayer.sendTitle(CustomTextures.me.getCustomChar("memes/alarm-3"), "", 6, 15, 20);
                            }
                        }.runTaskLater(plugin,40);
                    }
                }.runTaskLater(plugin,40);
                player.playSound(player.getLocation(), "custom:custom.alarm", 1, 1);
                return true;
            } else if (bump_type.equals("amongus")) {
                player.sendTitle(CustomTextures.me.getCustomChar("memes/amongus"), "", 6, 5, 15);
                player.playSound(player.getLocation(), "custom:custom.amongus", 1, 1);
                return true;
            } else if (bump_type.equals("fart")) {
                player.sendTitle(CustomTextures.me.getCustomChar("memes/fart"), "", 6, 5, 15);
                player.playSound(player.getLocation(), "custom:custom.fart", 1, 1);
                return true;
            } else if (bump_type.equals("fnaf")) {
                player.sendTitle(CustomTextures.me.getCustomChar("memes/fnaf-1"), "", 15, 10, 30);
                new BukkitRunnable() {
                    public void run() {
                        finalPlayer.sendTitle(CustomTextures.me.getCustomChar("memes/fnaf-2"), "", 15, 10, 30);
                    }
                }.runTaskLater(plugin,50);
                player.playSound(player.getLocation(), "custom:custom.fnaf", 1, 1);
                return true;
            } else if (bump_type.equals("reverb")) {
                player.sendTitle(CustomTextures.me.getCustomChar("memes/reverb"), "", 6, 5, 15);
                player.playSound(player.getLocation(), "custom:custom.reverb", 1, 1);
                return true;
            } else if (bump_type.equals("vineboom")) {
                player.sendTitle(CustomTextures.me.getCustomChar("memes/vineboom"), "", 6, 5, 15);
                player.playSound(player.getLocation(), "custom:custom.vineboom", 1, 1);
                return true;
            } else if (bump_type.equals("zabanen")) {
                player.sendTitle(CustomTextures.me.getCustomChar("memes/zabanen"), "", 6, 5, 15);
                player.playSound(player.getLocation(), "custom:custom.zabanen", 1, 1);
                return true;
            } else if (bump_type.equals("bsod")) {
                player.sendTitle(CustomTextures.me.getCustomChar("memes/bsod"), "", 0, 20, 15);
                return true;
            }
        } catch (Exception e) {}
        errorUsage.send(command,sender);
        return true;
    }

    public BumpCommand(JavaPlugin plugin) {
        this.plugin = plugin;
        PluginCommand cmd = plugin.getCommand("bump");
        cmd.setTabCompleter(this); cmd.setExecutor(this);
    }

    public List<String> onTabComplete(CommandSender sender,
                                      Command command,
                                      String alias,
                                      String[] args) {
        try {
            List<String> completers = new ArrayList<>();

            if (args.length == 1) {
                for (Player p:Bukkit.getOnlinePlayers()) {
                    completers.add(p.getName());
                }
            } else if (args.length == 2) {
                completers.add("bump");
                completers.add("alarm");
                completers.add("amongus");
                completers.add("fart");
                completers.add("fnaf");
                completers.add("reverb");
                completers.add("vineboom");
                completers.add("zabanen");
                completers.add("bsod");
            }

            return completers;
        } catch (Exception e) {}
        return new ArrayList<>();
    }
}
