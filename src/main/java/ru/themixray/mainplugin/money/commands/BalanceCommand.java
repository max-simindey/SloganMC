package ru.themixray.mainplugin.money.commands;

import org.bukkit.Bukkit;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import ru.themixray.mainplugin.money.MoneyManager;
import ru.themixray.mainplugin.util.LegacyColor;
import ru.themixray.mainplugin.util.errorUsage;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static org.bukkit.Bukkit.getServer;
import static ru.themixray.mainplugin.util.Icons.money;
import static ru.themixray.mainplugin.util.SendLog.*;

public class BalanceCommand implements CommandExecutor, TabCompleter {
    private MoneyManager main;

    public boolean onCommand(CommandSender sender,
                             Command command,
                             String alias,
                             String[] args) {
        try {
            if (sender instanceof Player) {
                Player player = (Player) sender;
                if (args.length == 0) {
                    String count = Integer.toString(this.main.getBalance(player.getName()).count);
                    sendAlert(player,"Ваш баланс: " + LegacyColor.GOLD + LegacyColor.BOLD +count+money(player));
                    return true;
                } else if (args.length == 1) {
                    String count = Integer.toString(this.main.getBalance(args[0]).count);
                    sendAlert(player,"Баланс " + focus(args[0]) + ": " + LegacyColor.GOLD + LegacyColor.BOLD +count+money(player));
                    return true;
                }
            }
        } catch (Exception e) {}
        errorUsage.send(command,sender);
        return true;
    }

    private void init(JavaPlugin plugin) {
        PluginCommand cmd = plugin.getCommand("balance");
        cmd.setTabCompleter(this); cmd.setExecutor(this);
    }
    public BalanceCommand(MoneyManager main, JavaPlugin plugin) {
        this.main = main;
        init(plugin);
    }
    public BalanceCommand(MoneyManager main) {
        this.main = main;
        init((JavaPlugin)Bukkit.getPluginManager().getPlugins()[0]);
    }
    public List<String> onTabComplete(CommandSender sender,
                                      Command command,
                                      String alias,
                                      String[] args) {
        try {
            List<String> completers = new ArrayList<>();
            if (Objects.equals(args[0],"")) {
                for (Player p:getServer().getOnlinePlayers()) {
                    completers.add(p.getName());
                }
            }
            return completers;
        } catch (Exception e) {}
        return new ArrayList<>();
    }
}
