package ru.themixray.mainplugin.commands;

import org.bukkit.Bukkit;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.money.MoneyBalance;
import ru.themixray.mainplugin.util.LegacyColor;
import ru.themixray.mainplugin.util.errorUsage;

import java.util.ArrayList;
import java.util.List;

import static org.bukkit.Bukkit.getServer;
import static ru.themixray.mainplugin.util.Icons.money;
import static ru.themixray.mainplugin.util.SendLog.*;

public class HealCommand implements CommandExecutor, TabCompleter {
    public static String NAME = "heal";
    public MainPlugin main;

    public HealCommand(MainPlugin main) {
        this.main = main;
        PluginCommand cmd = main.getCommand(NAME);
        cmd.setTabCompleter(this); cmd.setExecutor(this);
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
    public boolean onCommand(CommandSender sender,
                             Command command,
                             String label,
                             String[] args) {
        try {
            if (sender instanceof Player) {
                MoneyBalance b = this.main.money.getBalance(sender.getName());
                if (sender.isOp() || b.count >= 50) {
                    b.minus(50);
                    if (args.length == 1) {
                        Player player = getServer().getPlayer(args[0]);
                        if (player.getHealth() < 20) {
                            player.setHealth(20);
                        }
                        player.setFoodLevel(20);
                        sendSuccess(sender,focus(player.getName()) + " похилен!");
                    } else {
                        Player player = (Player) sender;
                        if (player.getHealth() < 20) {
                            player.setHealth(20);
                        }
                        player.setFoodLevel(20);
                        sendSuccess(sender,focus("Ты") + " похилен!");
                    }
                    return true;
                } else {
                    sendError(sender,"У вас недостаточно монет для хилки! ("+ LegacyColor.GOLD + LegacyColor.BOLD +"50"+money((Player)sender)+ LegacyColor.RED +")");
                    return true;
                }
            }
        } catch (Exception e) {}
        errorUsage.send(command,sender);
        return true;
    }
}