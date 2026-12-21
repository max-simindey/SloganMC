package ru.themixray.mainplugin.commands;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.event.ClickEvent;
import org.bukkit.Bukkit;
import org.bukkit.command.*;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerToggleSneakEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.listeners.PlayerManager;
import ru.themixray.mainplugin.minigames.abc.Minigame;
import ru.themixray.mainplugin.minigames.abc.Minigames;
import ru.themixray.mainplugin.util.LegacyColor;
import ru.themixray.mainplugin.util.SendLog;
import ru.themixray.mainplugin.util.SomeUtil;
import ru.themixray.mainplugin.util.errorUsage;
import ru.themixray.mainplugin.util.*;
import ru.themixray.mainplugin.worlds.WorldInfo;
import ru.themixray.mainplugin.worlds.WorldSection;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static ru.themixray.mainplugin.util.SendLog.*;

public class FriendCommand implements CommandExecutor, TabCompleter, Listener {
    public static String NAME = "friend";
    public Map<Player,Player> calls = new HashMap<>();
    public Map<Player,Player> sneaks = new HashMap<>();
    public JavaPlugin plugin;

    public FriendCommand(JavaPlugin plugin) {
        this.plugin = plugin;
        PluginCommand cmd = plugin.getCommand(NAME);
        cmd.setTabCompleter(this); cmd.setExecutor(this);
        plugin.getServer().getPluginManager().registerEvents(this,plugin);
    }

    public List<String> onTabComplete(CommandSender sender,
                                      Command command,
                                      String alias,
                                      String[] args) {
        try {
            List<String> completers = new ArrayList<>();

            if (args.length == 1) {
                completers.add("send");
                completers.add("remove");
                completers.add("tp");
            } else if (args.length == 2) {
                if (args[0].equals("send")) {
                    for (Player p : Bukkit.getOnlinePlayers())
                        completers.add(p.getName());
                } else if (args[0].equals("remove")) {
                    for (Integer n : getFriends(sender.getName()))
                        completers.add(MainPlugin.me.player.getPlayer(n).getName());
                } else if (args[0].equals("tp")) {
                    for (Integer n : getFriends(sender.getName())) {
                        String s = MainPlugin.me.player.getPlayer(n).getName();
                        if (Bukkit.getPlayer(s) != null) {
                            completers.add(s);
                        }
                    }
                }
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
            if (sender instanceof Player) {
                Player player = (Player) sender;
                if (args.length == 2) {
                    if (List.of("yes","no").contains(args[0])) {
                        Player who = Bukkit.getPlayer(args[1]);
                        if (calls.containsKey(who)) {
                            if (args[0].equals("yes")) {
                                List<Integer> l = getFriends(who.getName());
                                l.add((int) MainPlugin.me.player.getPlayer(player).getID());
                                setFriends(who.getName(),l);

                                l = getFriends(player.getName());
                                l.add((int) MainPlugin.me.player.getPlayer(who).getID());
                                setFriends(player.getName(),l);

                                sendSuccess(who, focus(player.getName()) + " принял ваш запрос в друзья");
                                sendSuccess(player, "Вы приняли запрос " + focus(who.getName()));
                            } else if (args[0].equals("no")) {
                                sendError(who, "Запрос в друзья отклонен!");
                                sendError(player, "Вы отклонили запрос " + focus(who.getName()));
                            }
                            calls.remove(who);
                            return true;
                        }
                    } else if (args[0].equals("send")) {
                        Player who = Bukkit.getPlayer(args[1]);
                        if (!getFriends(player.getName()).contains((int) MainPlugin.me.player.getPlayer(who).getID())) {
                            if (!calls.containsKey(player)) {
                                if (!player.getName().equals(who.getName())) {
                                    sendAlert(player, "Запрос в друзья отправлен " + focus(who.getName()));

                                    SendLog.sendAlert(who,
                                        (TextComponent) Component.text(focus(player.getName()) + " отправил запрос в друзья ")
                                            .append(Component.text(LegacyColor.GREEN + LegacyColor.BOLD + "[✔]")
                                                .clickEvent(ClickEvent.runCommand("/friend yes " + player.getName())))
                                            .appendSpace()
                                            .append(Component.text(LegacyColor.RED + LegacyColor.BOLD + "[✖]")
                                                .clickEvent(ClickEvent.runCommand("/friend no " + player.getName()))));

                                    calls.put(player, who);
                                } else {
                                    SendLog.sendError(player, "Вы не можете отправить запрос в друзья самому себе");
                                }
                            }
                            return true;
                        }
                    } else if (args[0].equals("remove")) {
                        Player who = Bukkit.getPlayer(args[1]);
                        if (getFriends(player.getName()).contains((int)MainPlugin.me.player.getPlayer(args[1]).getID())) {
                            List<Integer> l = getFriends(args[1]);
                            l.remove((int) MainPlugin.me.player.getPlayer(player).getID());
                            setFriends(args[1], l);

                            l = getFriends(player.getName());
                            l.remove((int) MainPlugin.me.player.getPlayer(args[1]).getID());
                            setFriends(player.getName(), l);

                            if (who != null) sendError(who,focus(player.getName()) + " удалил вас из друзей");
                            sendError(player,focus(args[1]) + " удален у вас из друзей");
                            return true;
                        }
                    } else if (args[0].equals("tp")) {
                        Player who = Bukkit.getPlayer(args[1]);
                        if (!who.getWorld().getName().equals("login") && getFriends(player.getName()).contains((int) MainPlugin.me.player.getPlayer(who).getID())) {
                            WorldInfo s = MainPlugin.me.worlds.getWorld(who.getWorld().getName());
                            if (s == null) {
                                if (!Minigames.inMinigame(player)) {
                                    Minigame minigame = Minigames.getMinigame(who);
                                    if (minigame != null)
                                        minigame.joinToFriend(player, who);
                                } else {
                                    sendError(player,"Вы не можете быть телепортированы пока играете в мини-игру");
                                    return true;
                                }

//                                BedwarsProcess bed = MainPlugin.me.bedwars.getProcessIn(who);
//                                if (bed != null) bed.join(player);
//                                SkywarsMinigame.skywarsProcess sky = MainPlugin.me.skywars.getProcessIn(who);
//                                if (sky != null) sky.join(player);
//                                TntrunMinigame.tntrunProcess tnt = MainPlugin.me.tntrun.getProcessIn(who);
//                                if (tnt != null) tnt.join(player);
//                                DuelsMinigame.DuelsProcess dt = MainPlugin.me.duels.getProcessIn(who);
//                                if (dt != null) dt.join(player);
//                                HidenseekMinigame.hideNSeekProcess ht = MainPlugin.me.hidenseek.getProcessIn(who);
//                                if (ht != null) ht.join(player);
//                                ColorbattleMinigame.colorbattleProcess cbt = MainPlugin.me.colorbattle.getProcessIn(who);
//                                if (cbt != null) cbt.join(player);
                            } else {
                                WorldSection w = MainPlugin.me.worlds.getSection(s.getWorldName());
                                if (w.getLink() != null) s = MainPlugin.me.worlds.getWorld(w.getLink().getOverworld());
                                MainPlugin.me.worlds.teleport(player, s.getWorldName());
                            }
                            sendSuccess(player,"Вы телепортированы к "+focus(who.getName()));
                            return true;
                        }
                    }
                } else {
                    sendSuccess(player,"Список друзей:");
                    List<Integer> ignored = getFriends(player.getName());
                    if (!ignored.isEmpty())
                        for (Integer i:ignored)
                            sendList(player,MainPlugin.me.player.getPlayer(i).getName());
                    else sendList(player,"Пусто...");
                    return true;
                }
            }
        } catch (Exception e) {e.printStackTrace();}
        return errorUsage.send(command,sender);
    }

    public void setFriends(String player,List<Integer> friends) {
        PlayerManager.PlayerField pf = MainPlugin.me.player.getPlayer(player);

        StringBuilder hs = new StringBuilder();
        if (!friends.isEmpty()) {
            for (int i = 0; i < friends.size(); i++) {
                hs.append(friends.get(i));
                if (i != friends.size()-1)
                    hs.append(",");
            }
        }
        pf.setFriends(hs.toString());
    }

    public List<Integer> getFriends(String player) {
        PlayerManager.PlayerField pf = MainPlugin.me.player.getPlayer(player);
        String hs = pf.getFriends();
        List<Integer> l = new ArrayList<>();

        if (hs.equals("")) {
            return new ArrayList<>();
        } else if (hs.contains(",")) {
            for (String s:hs.split(","))
                l.add(Integer.parseInt(s));
        } else {
            l.add(Integer.parseInt(hs));
        }
        l.removeIf((i) -> !MainPlugin.me.player.isExists(i));
        return l;
    }

    @EventHandler
    public void onSneaking(PlayerToggleSneakEvent e) {
        if (e.isSneaking()) {
            Player p = e.getPlayer();
            Player to = lookingAt(p);
            if (!p.getWorld().getName().equals("login") && p != null && to != null) {
                if (!getFriends(p.getName()).contains((int) MainPlugin.me.player.getPlayer(to).getID())) {
                    if (sneaks.containsKey(p)) {
                        if (calls.containsKey(to) && calls.get(to).equals(p)) {
                            e.getPlayer().performCommand("friend yes " + to.getName());
                        } else {
                            e.getPlayer().performCommand("friend send " + sneaks.get(p).getName());
                        }
                        sneaks.remove(p);
                    } else if (to != null) {
                        sneaks.put(p, to);
                        new BukkitRunnable() {
                            public void run() {
                                sneaks.remove(p);
                            }
                        }.runTaskLater(plugin, 30);
                    }
                }
            }
        }
    }
    public Player lookingAt(Player p) {
        for (Entity le: SomeUtil.getEntitiesLookingAt(p))
            if (le instanceof Player)
                return (Player) le;
        return null;
    }
}
