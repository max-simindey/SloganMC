package ru.themixray.mainplugin.commands;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.event.ClickEvent;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.util.SendLog;
import ru.themixray.mainplugin.util.LegacyColor;
import ru.themixray.mainplugin.util.errorUsage;
import ru.themixray.mainplugin.worlds.WorldSection;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static ru.themixray.mainplugin.util.SendLog.focus;

public class CallCommand implements CommandExecutor, TabCompleter {
    public Map<Player,Player> calls = new HashMap<>();
    public JavaPlugin plugin;

    public boolean onCommand(CommandSender sender,
                             Command command,
                             String alias,
                             String[] args) {
        try {
            if (sender instanceof Player) {
                Player player = (Player) sender;
                if (args.length == 1) {
                    Player to = Bukkit.getPlayer(args[0]);
                    WorldSection wsp = MainPlugin.me.worlds.getSection(player.getWorld().getName());
                    WorldSection wst = MainPlugin.me.worlds.getSection(to.getWorld().getName());
                    if (wsp != null
                            && wsp.getName().equals("survival")
                            && wst != null
                            && wst.getName().equals("survival")
                            && !(args[0].equals(player.getName()))
                            && !calls.containsKey(player)) {
                        SendLog.sendAlert(sender,"Запрос на телепортацию отправлен " + focus(args[0]));

                        SendLog.sendAlert(to,
                            (TextComponent) Component.text(focus(player.getName()) + " хочет телепортироваться ")
                                .append(Component.text(LegacyColor.GREEN + LegacyColor.BOLD + "[✔]")
                                    .clickEvent(ClickEvent.runCommand("/call yes " + player.getName())))
                                .appendSpace()
                                .append(Component.text(LegacyColor.RED + LegacyColor.BOLD + "[✖]")
                                    .clickEvent(ClickEvent.runCommand("/call no " + player.getName()))));

                        calls.put(player,to);
                        return true;
                    }
                } else if (args.length == 2) {
                    Player who = Bukkit.getPlayer(args[1]);
                    if (calls.containsKey(who)) {
                        if (args[0].equals("yes")) {
                            Location loc = player.getLocation();
                            if (loc.clone().add(0, -1, 0).getBlock().getType().isAir()) {
                                if (!loc.clone().add(-1, -1, 0).getBlock().getType().isAir()) loc = loc.add(-1, 0, 0);
                                if (!loc.clone().add(-1, -1, 1).getBlock().getType().isAir()) loc = loc.add(-1, 0, 1);
                                if (!loc.clone().add(-1, -1, -1).getBlock().getType().isAir()) loc = loc.add(-1, 0, -1);
                                if (!loc.clone().add(1, -1, 0).getBlock().getType().isAir()) loc = loc.add(1, 0, 0);
                                if (!loc.clone().add(1, -1, 1).getBlock().getType().isAir()) loc = loc.add(1, 0, 1);
                                if (!loc.clone().add(1, -1, -1).getBlock().getType().isAir()) loc = loc.add(1, 0, -1);
                                if (!loc.clone().add(0, -1, 1).getBlock().getType().isAir()) loc = loc.add(0, 0, 1);
                                if (!loc.clone().add(0, -1, -1).getBlock().getType().isAir()) loc = loc.add(0, 0, -1);
                            }

                            who.teleport(new Location(loc.getWorld(), loc.getBlockX()+0.5, loc.getBlockY(), loc.getBlockZ()+0.5));

                            SendLog.sendSuccess(who,"Вы были телепортированы в " + focus(
                                "(" + loc.getBlockX() + "," + loc.getBlockY() + "," + loc.getBlockZ() + ")"));
                            SendLog.sendSuccess(player,focus(who.getName()) + " был телепортирован к вам");
                        } else if (args[0].equals("no")) {
                            SendLog.sendError(who,"Запрос на телепортацию отклонен!");
                            SendLog.sendError(player,"Вы отклонили запрос " + focus(who.getName()));
                        }
                        calls.remove(who);
                        return true;
                    }
                }
            }
        } catch (Exception e) {}
        errorUsage.send(command,sender);
        return true;
    }

    public CallCommand(JavaPlugin plugin) {
        this.plugin = plugin;
        PluginCommand cmd = plugin.getCommand("call");
        cmd.setTabCompleter(this); cmd.setExecutor(this);
    }
    public CallCommand() {
        this((JavaPlugin) Bukkit.getPluginManager().getPlugins()[0]);
    }

    public List<String> onTabComplete(CommandSender sender,
                                      Command command,
                                      String alias,
                                      String[] args) {
        try {
            List<String> completers = new ArrayList<>();

            if (args.length == 1 && args[0].equals("")) {
                for (Player p:((Player)sender).getWorld().getPlayers())
                    if (!p.getName().equals(sender.getName()))
                        completers.add(p.getName());
            }

            return completers;
        } catch (Exception e) {}
        return new ArrayList<>();
    }
}