package ru.themixray.mainplugin.stats.commands;

import org.bukkit.Bukkit;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.stats.DayStatistic;
import ru.themixray.mainplugin.util.errorUsage;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import static ru.themixray.mainplugin.util.SendLog.*;

public class StatisticCommand implements CommandExecutor, TabCompleter {
    public JavaPlugin plugin;

    public boolean onCommand(CommandSender sender,
                             Command command,
                             String alias,
                             String[] args) {
        try {
            if ((sender instanceof Player && sender.isOp()) || sender instanceof ConsoleCommandSender) {
                if (args.length == 0) {
                    DayStatistic s = MainPlugin.me.statistic.getStatistic();
                    sendSuccess(sender,"Статистика на " + focus(s.getDate()));
                    sendList(sender,"Новые игроки: " + focus(String.valueOf(s.getNewPlayers())));
                    sendList(sender,"Максимум игроков: " + focus(String.valueOf(s.getMaxPlayers())));
                    sendList(sender,"Задонатили: " + focus(String.valueOf(s.getDonates())));
                    return true;
                } else if (args.length == 1) {
                    DayStatistic s = MainPlugin.me.statistic.getStatistic(args[0]);
                    sendSuccess(sender,"Статистика на " + focus(s.getDate()));
                    sendList(sender,"Новые игроки: " + focus(String.valueOf(s.getNewPlayers())));
                    sendList(sender,"Максимум игроков: " + focus(String.valueOf(s.getMaxPlayers())));
                    sendList(sender,"Задонатили: " + focus(String.valueOf(s.getDonates())));
                    return true;
                }
            }
        } catch (Exception e) {}
        errorUsage.send(command,sender);
        return true;
    }

    public StatisticCommand(JavaPlugin plugin) {
        this.plugin = plugin;
        PluginCommand cmd = plugin.getCommand("stats");
        cmd.setTabCompleter(this); cmd.setExecutor(this);
    }
    public StatisticCommand() {
        this((JavaPlugin) Bukkit.getPluginManager().getPlugins()[0]);
    }

    public List<String> onTabComplete(CommandSender sender,
                                      Command command,
                                      String alias,
                                      String[] args) {
        try {
            List<String> completers = new ArrayList<>();
            if (args.length == 1 && args[0].equals("")) {
                Calendar cal = Calendar.getInstance();
                cal.setTime(new Date());
                for (int i = 0; i < 8; i++) {
                    completers.add(new SimpleDateFormat("yyyy-MM-dd").format(cal.getTime()));
                    cal.add(Calendar.DATE,-1);
                }
            }
            return completers;
        } catch (Exception e) {}
        return new ArrayList<>();
    }
}