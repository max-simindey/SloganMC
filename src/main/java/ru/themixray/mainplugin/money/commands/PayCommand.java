package ru.themixray.mainplugin.money.commands;

import org.bukkit.Bukkit;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.money.MoneyBalance;
import ru.themixray.mainplugin.money.MoneyManager;
import ru.themixray.mainplugin.util.LegacyColor;
import ru.themixray.mainplugin.util.SomeUtil;
import ru.themixray.mainplugin.util.errorUsage;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static org.bukkit.Bukkit.getServer;
import static ru.themixray.mainplugin.util.Icons.money;
import static ru.themixray.mainplugin.util.SendLog.*;

public class PayCommand implements CommandExecutor, TabCompleter {
    private MoneyManager main;

    public boolean onCommand(CommandSender sender,
                             Command command,
                             String alias,
                             String[] args) {
        try {
            if (sender instanceof Player) {
                Player player = (Player) sender;
                if (args.length == 2) {
                    String name_to = args[0];

                    MoneyBalance sb = main.getBalance(player.getName());
                    MoneyBalance gb = main.getBalance(name_to);

                    if (name_to.equals(player.getName())) {
                        sendError(player,"Вы не можете отправить монеты самому себе");
                        return true;
                    }

                    int count = Integer.parseInt(args[1]);
                    int commission = (count/10);
                    if (player.hasPermission("mainplugin.comission_bypass")) commission = 0;

                    if (count <= 0) {
                        sendError(player,"Укажите сумму больше 0");
                        return true;
                    }

                    if (sb.count - (count+commission) < 0) {
                        sendError(player,"У вас нету столько денег!");
                        return true;
                    }
                    sb.minus(count+commission);
                    gb.plus(count);
                    if (commission == 0) {
                        sendSuccess(player,"Вы успешно заплатили " +
                                focus(name_to) + " " + LegacyColor.GOLD + LegacyColor.BOLD + count+money(player));
                    } else {
                        sendSuccess(player,"Вы успешно заплатили " +
                                focus(name_to) + " " + LegacyColor.GOLD + LegacyColor.BOLD +
                                (count + commission)+money(player) + LegacyColor.GRAY + "(Комиссия 10%)");

                        if (SomeUtil.randint(0, 2) == 2) {
                            new BukkitRunnable() {
                                public void run() {
                                    MainPlugin.sendSgAD(player, "Комиссии на переводы нету для ");
                                }
                            }.runTaskLater(MainPlugin.me, 20);
                        }
                    }
                    return true;
                }
            }
        } catch (Exception e) {}
        errorUsage.send(command,sender);
        return true;
    }

    private void init(JavaPlugin plugin) {
        PluginCommand cmd = plugin.getCommand("pay");
        cmd.setTabCompleter(this); cmd.setExecutor(this);
    }
    public PayCommand(MoneyManager main, JavaPlugin plugin) {
        this.main = main;
        init(plugin);
    }
    public PayCommand(MoneyManager main) {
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
                for (Player p:getServer().getOnlinePlayers()) {
                    completers.add(p.getName());
                }
            } else if (iee(args,1,"")) {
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
