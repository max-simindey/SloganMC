package ru.themixray.mainplugin.npc;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Vector;
import ru.themixray.mainplugin.util.SendLog;
import ru.themixray.mainplugin.util.SkinFinder;
import ru.themixray.mainplugin.util.LegacyColor;
import ru.themixray.mainplugin.util.errorUsage;

import java.util.*;
import java.util.regex.Pattern;

import static ru.themixray.mainplugin.util.SendLog.*;

public class NPCCommand implements CommandExecutor, TabCompleter {
    private NPCManager main;

    public boolean onCommand(CommandSender sender,
                             Command command,
                             String alias,
                             String[] args) {
        try {
            if (sender instanceof Player) {
                Player player = (Player) sender;
                if (args.length >= 1) {
                    if (args[0].equals("spawn")) {
                        String nick = cursorToNickname(args[1]);
                        if (nick.length() > 16) {
                            sendError(player, "Количество символов в никнейме НПС больше 16!");
                            return true;
                        }
                        if (args[2].length() > 16) {
                            sendError(player, "Количество символов в скине больше 16!");
                            return true;
                        }
                        String skin = args[2];
                        NPC n = main.createNPC(nick, skin, "null", player.getLocation(), false);
                        sendSuccess(player, "НПС создан!");
                        SendLog.sendDotElem(player,
                                "Никнейм: \"" + focus(n.getName()) + "\"",
                                "Скин: " + focus("..."),
                                "Номер: " + focus(String.valueOf(n.getId())) + LegacyColor.GRAY + " (не поменяется)",
                                "Эвент: " + focus(n.getEvent()),
                                "Позиция:");
                        SendLog.sendList(player,
                                n.getLocation().getWorld().getName() + ",",
                                n.getLocation().getX() + ",",
                                n.getLocation().getY() + ",",
                                n.getLocation().getZ() + ",",
                                n.getLocation().getYaw() + ",",
                                String.valueOf(n.getLocation().getPitch()));
                        return true;
                    } else if (args[0].equals("info")) {
                        NPC n = cursorToNPC(args[1]);
                        SendLog.sendDotElem(player,
                                "Никнейм: \"" + focus(n.getName()) + "\"",
                                "Скин: " + focus("..."),
                                "Номер: " + focus(String.valueOf(n.getId())) + LegacyColor.GRAY + " (не поменяется)",
                                "Эвент: " + focus(n.getEvent()),
                                "Позиция:");
                        SendLog.sendList(player,
                                n.getLocation().getWorld().getName() + ",",
                                n.getLocation().getX() + ",",
                                n.getLocation().getY() + ",",
                                n.getLocation().getZ() + ",",
                                n.getLocation().getYaw() + ",",
                                String.valueOf(n.getLocation().getPitch()));
                        return true;
                    } else if (args[0].equals("locate")) {
                        List<NPC> n = new ArrayList<>(main.getNPCs());
                        n.removeIf((i) -> !i.getLocation().getWorld().getName().equals(player.getWorld().getName()));
                        n.sort(Comparator.comparingInt(o -> (int) o.getLocation().distance(player.getLocation())));
                        for (NPC i : n) sendList(sender, i.getName() + " : " + i.getId());
                        return true;
                    } else if (args[0].equals("loc")) {
                        cursorToNPC(args[1]).setLocation(player.getLocation());
                        sendSuccess(player, "НПС телепортирован!");
                        return true;
                    } else if (args[0].equals("skin")) {
                        String[] s = SkinFinder.getFromName(args[2]);
                        cursorToNPC(args[1]).setSkin(s[0], s[1]);
                        sendSuccess(player, "Скин НПС успешно изменен!");
                        return true;
                    } else if (args[0].equals("name")) {
                        cursorToNPC(args[1]).setName(cursorToNickname(args[2]));
                        sendSuccess(player, "Никнейм НПС успешно изменен!");
                        return true;
                    } else if (args[0].equals("look")) {
                        if (List.of("true", "false").contains(args[2])) {
                            cursorToNPC(args[1]).setLookAtPlayer(args[2].equals("true"));
                            sendSuccess(player, "НПС успешно изменен!");
                            return true;
                        } else if (args.length == 5) {
                            NPC n = cursorToNPC(args[1]);

                            Vector target = new Vector(
                                    Double.parseDouble(args[2]),
                                    Double.parseDouble(args[3]),
                                    Double.parseDouble(args[4]));
                            Location tl = n.getLocation().clone();
                            Vector dirBetweenLocations = target.subtract(
                                    tl.clone().add(0, 1, 0).toVector());
                            tl.setDirection(dirBetweenLocations);
                            n.setLocation(tl);
                            sendSuccess(player, "НПС успешно изменен!");
                            return true;
                        }
                    } else if (args[0].equals("event")) {
                        NPC n = cursorToNPC(args[1]);
                        n.setEvent(args[2]);
                        if (main.events.isExists(args[2])) {
                            main.events.getEvent(args[2]).onSetting(player, n, List.of(args).subList(3, args.length));
                            sendSuccess(player, "Эвент на клик включен!");
                        } else {
                            sendSuccess(player, "Эвент на клик выключен!");
                        }
                        return true;
                    } else if (args[0].equals("reload")) {
                        cursorToNPC(args[1]).reload();
                        sendSuccess(player, "НПС перезагрузился!");
                        return true;
                    } else if (args[0].equals("remove")) {
                        cursorToNPC(args[1]).remove();
                        sendSuccess(player, "НПС удален!");
                        return true;
                    } else if (args[0].equals("clone")) {
                        NPC nc = cursorToNPC(args[1]);
                        NPC n = main.cloneNPC(nc);
                        n.setLocation(player.getLocation());
                        sendSuccess(player, "НПС скопирован!");
                        SendLog.sendDotElem(player,
                                "Никнейм: \"" + focus(n.getName()) + "\"",
                                "Скин: " + focus("..."),
                                "Номер: " + focus(String.valueOf(n.getId())) + LegacyColor.GRAY + " (не поменяется)",
                                "Эвент: " + focus(n.getEvent()),
                                "Позиция:");
                        SendLog.sendList(player,
                                n.getLocation().getWorld().getName() + ",",
                                n.getLocation().getX() + ",",
                                n.getLocation().getY() + ",",
                                n.getLocation().getZ() + ",",
                                n.getLocation().getYaw() + ",",
                                String.valueOf(n.getLocation().getPitch()));
                        return true;
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        errorUsage.send(command,sender);
        return true;
    }

    private void init(JavaPlugin plugin) {
        PluginCommand cmd = plugin.getCommand("npc");
        cmd.setTabCompleter(this); cmd.setExecutor(this);
    }
    public NPCCommand(JavaPlugin plugin,
                      NPCManager main) {
        this.main = main;
        init(plugin);
    }
    public NPCCommand(NPCManager main) {
        this.main = main;
        init((JavaPlugin)Bukkit.getPluginManager().getPlugins()[0]);
    }

    public NPC cursorToNPC(String cursor) {
        try {
            return this.main.getNPC(Integer.parseInt(cursor));
        } catch (Exception e) {
            return this.main.getNPC(cursorToNickname(cursor));
        }
    }

    public List<String> allCursorsNPCs() {
        List<String> cursors = new ArrayList<>();
        for (NPC n:this.main.getNPCs())
            cursors.add(nicknameToCursor(n.getName()));
        return cursors;
    }

    public String cursorToNickname(String cursor) {
        return cursor.replaceAll(Pattern.compile("\\\\",Pattern.LITERAL)+"_"," ")
                .replaceAll(Pattern.compile("\\\\",Pattern.LITERAL)+"S","§");
    }
    public String nicknameToCursor(String nickname) {
        return nickname.replaceAll(" ","\\\\_")
                .replaceAll("§","\\\\S");
    }

    public List<String> onTabComplete(CommandSender sender,
                                      Command command,
                                      String alias,
                                      String[] args) {
        try {
            List<String> completers = new ArrayList<>();
            if (args.length == 1) {
                completers.addAll(List.of(
                        "spawn","remove","skin","name",
                        "info","look","loc","event",
                        "reload","locate","clone"));
            } if (args.length == 2) {
                if (args[0].equals("spawn"))
                    completers.addAll(List.of("NPC","NPC_0","NPC_1","NPC_2","NPC_3"));
                else if (List.of("remove","look","loc","skin","name","info","event","reload","clone").contains(args[0]))
                    completers.addAll(allCursorsNPCs());
            } else if (args.length == 3) {
                switch (args[0]) {
                    case "event" -> {
                        for (NPCEvents.npcEvent e : main.events.getEvents())
                            completers.add(e.getName());
                        completers.add("null");
                    }
                    case "skin", "spawn" -> completers.addAll(List.of("Steve", "Alex", "Notch", "Herobrine"));
                    case "name" -> completers.addAll(List.of("NPC", "NPC_0", "NPC_1", "NPC_2", "NPC_3"));
                }
            } else if (args.length > 3) {
                if (args[0].equals("event")) {
                    completers.addAll(main.events.getEvent(args[2])
                        .getCompleters(List.of(args).subList(2, args.length - 1)));
                }
            }
            return completers;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new ArrayList<>();
    }
}
