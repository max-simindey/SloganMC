
package ru.themixray.mainplugin.commands;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.CommandExecutor;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.util.LegacyColor;

import java.util.concurrent.TimeUnit;

import static ru.themixray.mainplugin.util.SendLog.sendError;

public class RSCommand implements CommandExecutor
{
    public JavaPlugin plugin;

    public void sleep(int s) {
        try {
            TimeUnit.SECONDS.sleep(s);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
    public boolean onCommand(CommandSender sender,
                             Command command,
                             String label,
                             String[] args) {
        if (sender.isOp()) {
            final int[] timer;
            if (args.length == 1) {
                timer = new int[]{Integer.parseInt(args[0])};
            } else {
                timer = new int[]{10};
            }
            new BukkitRunnable() {
                @Override
                public void run() {
                    if (timer[0] == 0) {
                        MainPlugin.me.disable("Server is restarting");
                        Bukkit.getServer().reload();
                        this.cancel();
                        return;
                    }
                    try {
                        Bukkit.broadcastMessage(LegacyColor.GRAY +"До перезагрузки "+timer[0]+" сек");
                    } catch (Throwable ignored) {}
                    timer[0]--;
                }
            }.runTaskTimer(plugin,20,20);
        } else {
            sendError(sender,"У вас нету прав на использование этой команды!");
        }
        return true;
    }

    public RSCommand(JavaPlugin plugin) {
        this.plugin = plugin;
        plugin.getCommand("rs").setExecutor(this);
    }
}
