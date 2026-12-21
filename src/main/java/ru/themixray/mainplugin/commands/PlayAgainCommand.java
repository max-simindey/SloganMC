package ru.themixray.mainplugin.commands;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.minigames.abc.Minigames;
import ru.themixray.mainplugin.minigames.abc.ProcessPlayer;
import ru.themixray.mainplugin.minigames.abc.Process;
import ru.themixray.mainplugin.util.LegacyColor;
import ru.themixray.mainplugin.util.errorUsage;

import java.util.ArrayList;
import java.util.List;

import static ru.themixray.mainplugin.util.SendLog.sendError;

public class PlayAgainCommand implements CommandExecutor, TabCompleter {
    public static String NAME = "playagain";
    public JavaPlugin plugin;

    public PlayAgainCommand(JavaPlugin plugin) {
        this.plugin = plugin;
        PluginCommand cmd = plugin.getCommand(NAME);
        cmd.setTabCompleter(this); cmd.setExecutor(this);
    }

    public List<String> onTabComplete(CommandSender sender,
                                      Command command,
                                      String alias,
                                      String[] args) {
        try {
            return new ArrayList<>();
        } catch (Exception e) {}
        return new ArrayList<>();
    }

    public void checkAndHelp(Player p) {
        if (p.isDead()) p.spigot().respawn();
        if (p.getHealth() < 20) p.setHealth(20);
    }

    public static void sendDeathMessage(Player player,
                                        Integer player_kills,
                                        String minigame) {
        TextComponent t = Component.text(LegacyColor.DARK_AQUA + LegacyColor.BOLD +"  --- [  "+ LegacyColor.AQUA + LegacyColor.BOLD +"Спасибо за игру!"+ LegacyColor.DARK_AQUA + LegacyColor.BOLD +"  ] ---\n");
        if (player_kills != null) t = t.append(Component.text(LegacyColor.YELLOW +"  У вас "+ LegacyColor.BOLD + LegacyColor.GOLD +player_kills+ LegacyColor.RESET + LegacyColor.YELLOW +" убийств\n\n"));
        t = t.append(Component.text(LegacyColor.GREEN + LegacyColor.BOLD +"  (Играть заново)")
                .clickEvent(ClickEvent.runCommand("/playagain "+minigame))
                .hoverEvent(HoverEvent.showText(Component.text("Запустить игру еще раз"))));
        t = t.append(Component.text("\n"+ LegacyColor.RED + LegacyColor.BOLD +"  (Выйти в хаб)\n")
                .clickEvent(ClickEvent.runCommand("/hub"))
                .hoverEvent(HoverEvent.showText(Component.text("Выйти в хаб режима"))));
        TextComponent finalT = t;
        new BukkitRunnable() {
            public void run() {
                player.sendMessage(finalT);
            }
        }.runTaskLater(MainPlugin.me, 1);
    }

    public static void sendFinishMessage(Player player,
                                         Integer player_kills,
                                         String wins,
                                         String minigame) {
        TextComponent t = Component.text(LegacyColor.DARK_AQUA + LegacyColor.BOLD +"  --- [  "+ LegacyColor.AQUA + LegacyColor.BOLD +"Конец игры!"+ LegacyColor.DARK_AQUA + LegacyColor.BOLD +"  ] ---\n");
        if (player_kills != null) t = t.append(Component.text(LegacyColor.YELLOW +"  У вас "+ LegacyColor.BOLD + LegacyColor.GOLD +player_kills+ LegacyColor.RESET + LegacyColor.YELLOW +" убийств\n\n"));
        t = t.append(Component.text(LegacyColor.YELLOW +"  Победитель: "+ LegacyColor.GOLD +wins+"\n"));
        t = t.append(Component.text("\n"+ LegacyColor.GREEN + LegacyColor.BOLD +"  (Играть заново)")
                .clickEvent(ClickEvent.runCommand("/playagain "+minigame))
                .hoverEvent(HoverEvent.showText(Component.text("Запустить игру еще раз"))));
        t = t.append(Component.text("\n"+ LegacyColor.RED + LegacyColor.BOLD +"  (Выйти в хаб)\n")
                .clickEvent(ClickEvent.runCommand("/hub"))
                .hoverEvent(HoverEvent.showText(Component.text("Выйти в хаб режима"))));
        TextComponent finalT = t;
        new BukkitRunnable() {
            public void run() {
                player.sendMessage(finalT);
            }
        }.runTaskLater(MainPlugin.me, 1);
    }

    public static void sendFinishMessage(Player player,
                                         Integer player_kills,
                                         String wins,
                                         List<String> top_names,
                                         List<Integer> top_kills,
                                         String minigame) {
        TextComponent t = Component.text(LegacyColor.DARK_AQUA + LegacyColor.BOLD +"  --- [  "+ LegacyColor.AQUA + LegacyColor.BOLD +"Конец игры!"+ LegacyColor.DARK_AQUA + LegacyColor.BOLD +"  ] ---\n");
        if (player_kills != null) t = t.append(Component.text(LegacyColor.YELLOW +"  У вас "+ LegacyColor.BOLD + LegacyColor.GOLD +player_kills+ LegacyColor.RESET + LegacyColor.YELLOW +" убийств\n\n"));
        t = t.append(Component.text(LegacyColor.YELLOW +"  Победитель: "+ LegacyColor.GOLD +wins+"\n\n"));
        for (int i = 0; i < top_names.size(); i++) {
            t = t.append(Component.text(LegacyColor.DARK_AQUA + LegacyColor.BOLD +"  "+(i+1)+". "+ LegacyColor.RESET + LegacyColor.YELLOW +top_names.get(i)));
            if (top_kills != null) {
                Integer v = top_kills.get(i);
                if (v != null) t = t.append(Component.text(LegacyColor.GRAY + " (" + v + " убийств)"));
            }
            t = t.append(Component.text("\n"));
        }
        t = t.append(Component.text("\n"+ LegacyColor.GREEN + LegacyColor.BOLD +"  (Играть заново)")
            .clickEvent(ClickEvent.runCommand("/playagain "+minigame))
            .hoverEvent(HoverEvent.showText(Component.text("Запустить игру еще раз"))));
        t = t.append(Component.text("\n"+ LegacyColor.RED + LegacyColor.BOLD +"  (Выйти в хаб)\n")
            .clickEvent(ClickEvent.runCommand("/hub"))
            .hoverEvent(HoverEvent.showText(Component.text("Выйти в хаб режима"))));
        TextComponent finalT = t;
        new BukkitRunnable() {
            public void run() {
                player.sendMessage(finalT);
            }
        }.runTaskLater(MainPlugin.me, 1);
    }

    public boolean onCommand(CommandSender sender,
                             Command command,
                             String alias,
                             String[] args) {
        try {
            if (sender instanceof Player) {
                Player player = (Player) sender;
                String minigame = args[0];

                Process process = Minigames.getProcess(player);
                if (process != null) {
                    ProcessPlayer p = process.getPlayer(player);
                    if (p.isDead() || process.isFinished()) {
                        process.quitPlayer(player);
                        checkAndHelp(player);
                    } else {
                        sendError(player,"Вы не можете играть заново когда вы уже играете в мини-игру");
                        return true;
                    }
                }

                Minigames.joinMinigame(minigame, player);

                return true;

//                switch (minigame) {
//                    case "bedwars" -> {
//                        BedwarsProcess bed = MainPlugin.me.bedwars.getProcessIn(player);
//                        if (bed != null && (bed.getPlayer(player).dead || bed.finished)) {
//                            bed.quit(player, false);
//                            checkAndHelp(player);
//                            bed = null;
//                        }
//                        if (bed == null) {
//                            MainPlugin.me.bedwars.join(player);
//                            return true;
//                        }
//                    } case "skywars" -> {
//                        SkywarsMinigame.skywarsProcess sky = MainPlugin.me.skywars.getProcessIn(player);
//                        if (sky != null && (sky.getPlayer(player).dead || sky.finished)) {
//                            sky.quit(player,false);
//                            checkAndHelp(player);
//                            sky = null;
//                        }
//                        if (sky == null) {
//                            MainPlugin.me.skywars.join(player);
//                            return true;
//                        }
//                    } case "tntrun" -> {
//                        TntrunMinigame.tntrunProcess tnt = MainPlugin.me.tntrun.getProcessIn(player);
//                        if (tnt != null && (tnt.getPlayer(player).dead || tnt.finished)) {
//                            tnt.quit(player,false);
//                            checkAndHelp(player);
//                            tnt = null;
//                        }
//                        if (tnt == null) {
//                            MainPlugin.me.tntrun.join(player,tnt.prop.normPlayers,tnt.prop.maxPlayers);
//                            return true;
//                        }
//                    } case "duels" -> {
//                        DuelsProcess dt = MainPlugin.me.duels.getProcessIn(player);
//                        if (dt != null && (dt.getPlayer(player) == null || dt.finished)) {
//                            dt.quit(player,false);
//                            checkAndHelp(player);
//                            dt = null;
//                        }
//                        if (dt == null) {
//                            MainPlugin.me.duels.create(player,false,dt.kit);
//                            return true;
//                        }
//                    } case "hidenseek" -> {
//                        HidenseekProcess ht = MainPlugin.me.hidenseek.getProcessIn(player);
//                        if (ht != null && ht.finished) {
//                            ht.quit(player,false);
//                            checkAndHelp(player);
//                            ht = null;
//                        }
//                        if (ht == null) {
//                            MainPlugin.me.hidenseek.joinPlayer(player);
//                            return true;
//                        }
//                    } case "colorbattle" -> {
//                        ColorbattleProcess cbt = MainPlugin.me.colorbattle.getProcessIn(player);
//                        if (cbt != null && cbt.finished) {
//                            cbt.quit(player,false);
//                            checkAndHelp(player);
//                            cbt = null;
//                        }
//                        if (cbt == null) {
//                            MainPlugin.me.colorbattle.joinPlayer(player);
//                            return true;
//                        }
//                    }
//                }
            }
        } catch (Exception e) {}
        return errorUsage.send(command,sender);
    }
}
