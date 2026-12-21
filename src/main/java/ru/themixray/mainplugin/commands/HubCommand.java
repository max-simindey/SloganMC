package ru.themixray.mainplugin.commands;

import org.bukkit.Bukkit;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.minigames.abc.Minigame;
import ru.themixray.mainplugin.minigames.abc.Minigames;
import ru.themixray.mainplugin.minigames.abc.Process;
import ru.themixray.mainplugin.minigames.abc.ProcessPlayer;
import ru.themixray.mainplugin.util.SendLog;
import ru.themixray.mainplugin.util.errorUsage;

import java.util.ArrayList;
import java.util.List;

public class HubCommand implements CommandExecutor, TabCompleter {
    private JavaPlugin plugin;

    public boolean onCommand(CommandSender sender,
                             Command command,
                             String alias,
                             String[] args) {
        try {
            if (sender instanceof Player) {
                Player player = (Player) sender;
                Minigame minigame = Minigames.getMinigame(player);
                if (minigame != null) {
                    Process process = minigame.getProcess(player);
                    if ((process == null || (!process.isStarted() || process.isFinished()) || process.getPlayer(player).isDead()) && minigame.quitToHub(player)) {
                        if (process != null) {
                            ProcessPlayer prplayer = process.getPlayer(player);
                            if (prplayer.isDead()) {
                                process.quitPlayer(player);
                            }
                        }
                        SendLog.sendSuccess(player, "Вы телепортированы в хаб");
                        return true;
                    }
                } else if (!player.getWorld().getName().equals("hub")) {
                    MainPlugin.me.worlds.teleport(player, "hub");
                    SendLog.sendSuccess(player, "Вы телепортированы в хаб");
                    return true;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        errorUsage.send(command,sender);
        return true;
    }

    private void init(JavaPlugin plugin) {
        this.plugin = plugin;
        PluginCommand cmd = plugin.getCommand("hub");
        cmd.setTabCompleter(this); cmd.setExecutor(this);
    }
    public HubCommand(JavaPlugin plugin) {
        init(plugin);
    }
    public HubCommand() {
        init((JavaPlugin)Bukkit.getPluginManager().getPlugins()[0]);
    }
    public List<String> onTabComplete(CommandSender sender,
                                      Command command,
                                      String alias,
                                      String[] args) {
        try {
            List<String> completers = new ArrayList<>();
            return completers;
        } catch (Exception e) {}
        return new ArrayList<>();
    }
}
