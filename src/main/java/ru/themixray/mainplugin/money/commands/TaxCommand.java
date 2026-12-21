package ru.themixray.mainplugin.money.commands;

import org.bukkit.Bukkit;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import ru.themixray.mainplugin.money.MoneyBalance;
import ru.themixray.mainplugin.money.MoneyManager;
import ru.themixray.mainplugin.util.LegacyColor;
import ru.themixray.mainplugin.util.errorUsage;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static ru.themixray.mainplugin.util.Icons.money;
import static ru.themixray.mainplugin.util.SendLog.*;

public class TaxCommand implements CommandExecutor, TabCompleter {
    private MoneyManager main;

    public boolean onCommand(CommandSender sender,
                             Command command,
                             String alias,
                             String[] args) {
        try {
            if (sender instanceof Player) {
                Player player = (Player) sender;
                if (args.length == 1) {
                    int count = Integer.parseInt(args[0]);
                    if (count < 1) {
                        sendError(player,"Серьезно?");
                        return true;
                    }
                    MoneyBalance pb = main.getBalance(player.getName());
                    if (pb.count - count < 0) {
                        sendError(player,"У вас нету столько денег!");
                        return true;
                    }
                    pb.minus(count);
                    main.bankPlus(count);
                    sendSuccess(player,"Ваши кровные "+focus(LegacyColor.GOLD + LegacyColor.BOLD +args[0]+money(player))+" забрал местный депутат!");
                    return true;
                }
            }
        } catch (Exception e) {}
        errorUsage.send(command,sender);
        return true;
    }

    private void init(JavaPlugin plugin) {
        PluginCommand cmd = plugin.getCommand("tax");
        cmd.setTabCompleter(this); cmd.setExecutor(this);
    }
    public TaxCommand(MoneyManager main, JavaPlugin plugin) {
        this.main = main;
        init(plugin);
    }
    public TaxCommand(MoneyManager main) {
        this.main = main;
        init((JavaPlugin)Bukkit.getPluginManager().getPlugins()[0]);
    }
    public boolean iee(String[] l,int i,String v) {
        if (l.length >= i+1) {
            return Objects.equals(l[i],v);
        } else {
            return false;
        }
    }
    public List<String> onTabComplete(CommandSender sender,
                                      Command command,
                                      String alias,
                                      String[] args) {
        try {
            List<String> completers = new ArrayList<>();
            if (iee(args,0,"")) {
                completers.add("5");
                completers.add("25");
                completers.add("50");
                completers.add("75");
                completers.add("100");
            }
            return completers;
        } catch (Exception e) {}
        return new ArrayList<>();
    }
}
