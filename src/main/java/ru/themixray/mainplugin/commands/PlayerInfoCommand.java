package ru.themixray.mainplugin.commands;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.listeners.PlayerManager;
import ru.themixray.mainplugin.util.SendLog;
import ru.themixray.mainplugin.util.SomeUtil;
import ru.themixray.mainplugin.util.errorUsage;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static ru.themixray.mainplugin.util.SendLog.*;
import static ru.themixray.mainplugin.util.SomeUtil.getOfflinePlayer;

public class PlayerInfoCommand implements CommandExecutor, TabCompleter {
    public static String NAME = "playerinfo";
    public JavaPlugin plugin;

    public PlayerInfoCommand(JavaPlugin plugin) {
        this.plugin = plugin;
        PluginCommand cmd = plugin.getCommand(NAME);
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
                             String alias,
                             String[] args) {
        try {
            if (args.length > 0) {
                if (args[0].contains(".") && sender.isOp()) {
                    sendSuccess(sender,"Игроки с IP - "+focus(args[0])+":");
                    for (PlayerManager.PlayerField f:MainPlugin.me.player.getPlayersByIP(args[0]))
                        SendLog.sendList(sender, Component.text(f.getName()).clickEvent(ClickEvent.copyToClipboard(f.getName())));
                    return true;
                } else {
                    PlayerManager.PlayerField f = MainPlugin.me.player.getPlayer(args[0],false);
                    if (f != null) {
                        sendSuccess(sender, "Информация об игроке " + focus(args[0]) + ":");
                        sendList(sender, "Кол-во монет: " + focus(String.valueOf(f.getBalance())));
                        sendList(sender, "Кол-во блинов: " + focus(String.valueOf(f.getBlins())));
                        sendList(sender, "Наиграно часов: " + focus(String.valueOf(f.getPlayTime() / 60f)));
                        sendList(sender, "Зашел по промокоду: " + focus(f.getPromo().isEmpty() ? "N/A" : MainPlugin.me.statistic.promo.getPromo(f.getPromo().get()).getName()));
                        OfflinePlayer offlinePlayer = getOfflinePlayer(args[0]);
                        if (offlinePlayer != null)
                            sendList(sender, "Был на сервере: " + focus(
                                    new SimpleDateFormat("dd-M-yyyy HH:mm:ss")
                                            .format(new Date(offlinePlayer.getLastSeen()))));
                        sendList(sender, "Роли: " + focus(f.getPrivilege()));
                        if (sender.isOp() && f.getIP() != null) SendLog.sendList(sender,
                                    Component.text("IP адрес: " + focus(f.getIP()))
                                        .clickEvent(ClickEvent.copyToClipboard(f.getIP())));
                        Player p = Bukkit.getPlayer(f.getName());
                        if (p != null) {
                            int ver = p.getProtocolVersion();
                            String name = SomeUtil.protocol_version_names.getOrDefault(ver,"Snapshot");
                            sendList(sender, "Версия: " + focus(name+" ("+ver+")"));
                            sendList(sender, "Установлен ресурспак: " + focus(MainPlugin.me.resourcepack.hasResourcePack(p) ? "да" : "нет"));
                        }
                        sendSuccess(sender,"Возможные твинки:");
                        for (PlayerManager.PlayerField a:MainPlugin.me.player.getPlayersLikeIP(f.getIP()))
                            SendLog.sendList(sender, Component.text(a.getName()).clickEvent(ClickEvent.copyToClipboard(a.getName())));
                        return true;
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return errorUsage.send(command,sender);
    }
}
