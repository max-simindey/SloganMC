package ru.themixray.mainplugin.stats.commands;

import org.bukkit.command.*;
import org.bukkit.plugin.java.JavaPlugin;
import ru.themixray.mainplugin.stats.Promo;
import ru.themixray.mainplugin.stats.PromoManager;
import ru.themixray.mainplugin.util.errorUsage;

import java.util.ArrayList;
import java.util.List;

import static ru.themixray.mainplugin.util.SendLog.*;

public class PromoCommand implements CommandExecutor, TabCompleter {
    public static String NAME = "promo";
    public PromoManager promo;
    public JavaPlugin plugin;

    public PromoCommand(PromoManager promo,
                        JavaPlugin plugin) {
        this.plugin = plugin;
        this.promo = promo;
        PluginCommand cmd = plugin.getCommand(NAME);
        cmd.setTabCompleter(this); cmd.setExecutor(this);
    }

    public List<String> onTabComplete(CommandSender sender,
                                      Command command,
                                      String alias,
                                      String[] args) {
        try {
            List<String> completers = new ArrayList<>();

            if (args.length == 1) {
                completers.add("create");
                completers.add("info");
                completers.add("remove");
            } else if (args.length == 2) {
                if (args[0].equals("info") || args[0].equals("remove"))
                    for (Promo p:promo.promos)
                        completers.add(p.getName());
            }

            return completers;
        } catch (Exception e) {}
        return new ArrayList<>();
    }

    public boolean onCommand(CommandSender sender,
                             Command command,
                             String alias,
                             String[] args) {
        try {
            if (args[0].equals("create")) {
                promo.createPromo(args[1]);
                sendSuccess(sender,"Промокод "+focus(args[1])+" создан");
                return true;
            } else if (args[0].equals("info")) {
                Promo p = promo.getPromo(args[1]);
                sendAlert(sender,"Промокод "+focus(args[1]+":"));
                sendList(sender,"Использовано: "+focus(String.valueOf(p.getUsed())));
                sendList(sender,"Донаты: "+focus(String.valueOf(p.getDonates())));
                return true;
            } else if (args[0].equals("remove")) {
                promo.getPromo(args[1]).remove();
                sendSuccess(sender,"Промокод "+focus(args[1])+" удален");
                return true;
            }
        } catch (Exception e) {}
        return errorUsage.send(command,sender);
    }
}
