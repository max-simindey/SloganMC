package ru.themixray.mainplugin.scoreboard;

import net.kyori.adventure.text.TextComponent;
import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.ComponentBuilder;
import org.bukkit.*;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scoreboard.*;
import ru.themixray.mainplugin.event.OnlineChangedEvent;
import ru.themixray.mainplugin.event.ScoreboardCreateEvent;
import ru.themixray.mainplugin.minigames.abc.Minigame;
import ru.themixray.mainplugin.minigames.abc.Minigames;
import ru.themixray.mainplugin.minigames.abc.points.PointsType;
import ru.themixray.mainplugin.minigames.capybara.CapybaraPlot;
//import ru.themixray.mainplugin.minigames.landio.Land;
//import ru.themixray.mainplugin.minigames.skywars.SkywarsMinigame;
import ru.themixray.mainplugin.util.CustomTextures;
import ru.themixray.mainplugin.util.Lag;
import ru.themixray.mainplugin.util.LegacyColor;
import ru.themixray.mainplugin.util.SomeUtil;
import ru.themixray.mainplugin.util.*;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.event.WorldTeleportEvent;
import ru.themixray.mainplugin.worlds.WorldInfo;
import ru.themixray.mainplugin.worlds.WorldSection;

import java.text.DecimalFormat;
import java.util.*;

import static ru.themixray.mainplugin.util.Icons.*;

public class ScoreboardManager implements Listener {
    private org.bukkit.scoreboard.ScoreboardManager manager;
    private List<TextComponent> alert = new ArrayList<>();
    private List<String> remove_rows = new ArrayList<>();
    public JavaPlugin plugin;
    public Map<UUID,Scoreboard> sbs = new HashMap<>();
    public List<String> splashes;
    public String splash_now;

    public ScoreboardManager(JavaPlugin p) {
        Bukkit.getServer().getPluginManager().registerEvents(this,p);

        this.plugin = p;
        this.manager = Bukkit.getScoreboardManager();
        this.splashes = p.getConfig().getStringList("splashes");

        for (Player pl:Bukkit.getOnlinePlayers()) update(pl);

        new AlertCommand(this,p);

        Bukkit.getServer().getScheduler().scheduleSyncRepeatingTask(p, new Lag(), 100L, 1L);

        new BukkitRunnable() {
            public void run() {
                splash_now = splashes.get(SomeUtil.randint(0,splashes.size()-1));
            }
        }.runTaskTimer(plugin,0,20*60*20);

        new BukkitRunnable() {
            @Override
            public void run() {
                for (Player p:Bukkit.getOnlinePlayers()) {
                    if (MainPlugin.me.resourcepack.hasResourcePack(p))
                        p.setPlayerListHeader(LegacyColor.OBFUSCATED +"\n\n"+ CustomTextures.me.getCustomChar("ui/logo")+"\n\n "+ LegacyColor.WHITE + LegacyColor.ITALIC +splash_now+" \n");
                    else
                        p.setPlayerListHeader(LegacyColor.RED + LegacyColor.BOLD +"SLOGAN"+"\n\n "+ LegacyColor.WHITE + LegacyColor.ITALIC +splash_now+" \n");
                    p.setPlayerListFooter("\n"+ LegacyColor.GOLD +"Пинг: "+ LegacyColor.YELLOW +p.getPing()+"мс"+
                            LegacyColor.GOLD +"\nТПС: "+ LegacyColor.YELLOW +
                            new DecimalFormat("##.0").format(Lag.getTPS()));
                }
            }
        }.runTaskTimer(p,100,100);
    }

    public void removeRemovedRow(String name) {
        remove_rows.remove(name);
    }

    public void removeRow(String name) {
        remove_rows.add(name);
    }

    public String addLinebreaks(String input, int maxLineLength) {
        StringTokenizer tok = new StringTokenizer(input, " ");
        StringBuilder output = new StringBuilder(input.length());
        int lineLen = 0;
        while (tok.hasMoreTokens()) {
            String word = tok.nextToken();

            if (lineLen + word.length() > maxLineLength) {
                output.append("\n");
                lineLen = 0;
            }
            output.append(word).append(" ");
            lineLen += word.length();
        }
        return output.toString();
    }

    public void setAlert(String text) {
        this.alert = List.of();
        if (!text.equals("")) {
            this.alert = new ArrayList<>();
            for (String l:addLinebreaks(text,20).split("\n"))
                this.alert.add(MainPlugin.me.look_for_emojis(l));
            for (Player p : Bukkit.getOnlinePlayers()) {
                update(p);
                p.spigot().sendMessage(
                        ChatMessageType.ACTION_BAR,
                        new ComponentBuilder(
                                LegacyColor.GOLD + text
                        ).create()
                );
            }
        } else {
            for (Player p : Bukkit.getOnlinePlayers()) update(p);
        }
    }

    public ScoreMenu defaultSB(Player p, ScoreMenu scoreboard) {
        scoreboard.remove();
        return scoreboard;
    }

//    public ScoreMenu parkourSB(Player p, ScoreMenu scoreboard) {
//        String s = p.getWorld().getName();
//        scoreboard.set(c.gray + "Паркур");
//        scoreboard.set("");
//        scoreboard.set(c.dark_aqua + "Пройдено: " + c.aqua + MainPlugin.me.parkour.getTotalLevels(p));
//        scoreboard.set(c.gold + "Монеты: " + c.yellow + MainPlugin.me.money.getBalance(p.getName()).count+money(p));
//        scoreboard.set(c.dark_green + "Онлайн: " + c.green + MainPlugin.me.getOnline());
//        scoreboard.set("");
//        scoreboard.set(c.gray + "Выйти в хаб: /hub");
//        return scoreboard;
//    }

    public ScoreMenu hubSB(Player p, ScoreMenu scoreboard) {
        String s = p.getWorld().getName();
        if (s.equals("hub")) {
            scoreboard.set(LegacyColor.GRAY + "Главный хаб");
            scoreboard.set("");
            scoreboard.set(LegacyColor.DARK_AQUA + "Пасхалок: " + LegacyColor.AQUA + MainPlugin.me.head.getHeads(p));
            scoreboard.set(LegacyColor.GOLD + "Монеты: " + LegacyColor.YELLOW + MainPlugin.me.money.getBalance(p.getName()).count+money(p));
            scoreboard.set(LegacyColor.GOLD + "Блины: " + LegacyColor.YELLOW + MainPlugin.me.player.getPlayer(p.getName()).getBlins()+blins(p));
            scoreboard.set(LegacyColor.DARK_GREEN + "Онлайн: " + LegacyColor.GREEN + MainPlugin.me.getOnline(MainPlugin.me.subdomain.getSubdomain(p.getName())));
        } else if (s.equals("skywars_hub")) {
            scoreboard.set(LegacyColor.GRAY + "Скайварс хаб");
            scoreboard.set("");
            scoreboard.set(LegacyColor.DARK_AQUA + "Жетоны: " + LegacyColor.AQUA + MainPlugin.me.points.getPoints(p, PointsType.SKYWARS)+points(p));
            scoreboard.set(LegacyColor.GOLD + "Ранг: " + LegacyColor.WHITE + MainPlugin.me.points.getRankSymbol(MainPlugin.me.points.getRank(p, PointsType.SKYWARS)));
            scoreboard.set(LegacyColor.DARK_AQUA + "Пасхалок: " + LegacyColor.AQUA + MainPlugin.me.head.getHeads(p));
            scoreboard.set(LegacyColor.DARK_GREEN + "Онлайн: " + LegacyColor.GREEN + MainPlugin.me.getOnline(MainPlugin.me.subdomain.getSubdomain(p.getName())));
        } else if (s.equals("randomrush_hub")) {
            scoreboard.set(LegacyColor.GRAY + "Рандомраш хаб");
            scoreboard.set("");
            scoreboard.set(LegacyColor.DARK_AQUA + "Жетоны: " + LegacyColor.AQUA + MainPlugin.me.points.getPoints(p, PointsType.RANDOMRUSH)+points(p));
            scoreboard.set(LegacyColor.GOLD + "Ранг: " + LegacyColor.WHITE + MainPlugin.me.points.getRankSymbol(MainPlugin.me.points.getRank(p, PointsType.RANDOMRUSH)));
            scoreboard.set(LegacyColor.DARK_AQUA + "Пасхалок: " + LegacyColor.AQUA + MainPlugin.me.head.getHeads(p));
            scoreboard.set(LegacyColor.DARK_GREEN + "Онлайн: " + LegacyColor.GREEN + MainPlugin.me.getOnline(MainPlugin.me.subdomain.getSubdomain(p.getName())));
        } else if (s.equals("tntrun_hub")) {
            scoreboard.set(LegacyColor.GRAY + "Тнтран хаб");
            scoreboard.set("");
            scoreboard.set(LegacyColor.DARK_AQUA + "Жетоны: " + LegacyColor.AQUA + MainPlugin.me.points.getPoints(p, PointsType.TNTRUN)+points(p));
            scoreboard.set(LegacyColor.GOLD + "Ранг: " + LegacyColor.WHITE + MainPlugin.me.points.getRankSymbol(MainPlugin.me.points.getRank(p, PointsType.TNTRUN)));
            scoreboard.set(LegacyColor.DARK_AQUA + "Пасхалок: " + LegacyColor.AQUA + MainPlugin.me.head.getHeads(p));
            scoreboard.set(LegacyColor.DARK_GREEN + "Онлайн: " + LegacyColor.GREEN + MainPlugin.me.getOnline(MainPlugin.me.subdomain.getSubdomain(p.getName())));
        } else if (s.equals("capybara_hub")) {
            scoreboard.set(LegacyColor.GRAY + "Хаб капибары");
            scoreboard.set("");
            CapybaraPlot plot = MainPlugin.me.capybara.getPlotFromPlayer(p.getName());
            if (plot != null) {
                scoreboard.set(LegacyColor.DARK_AQUA + "Жетоны: " + LegacyColor.AQUA + plot.getTokens()+points(p));
                scoreboard.set(LegacyColor.DARK_PURPLE + "Умножение: " + LegacyColor.LIGHT_PURPLE + plot.getMultiplier() + "х");
                scoreboard.set(LegacyColor.DARK_GREEN + "Ребитх: " + LegacyColor.GREEN + plot.getRebirth() + "х");
                scoreboard.set("");
            }
            scoreboard.set(LegacyColor.DARK_AQUA + "Пасхалок: " + LegacyColor.AQUA + MainPlugin.me.head.getHeads(p));
            scoreboard.set(LegacyColor.DARK_GREEN + "Онлайн: " + LegacyColor.GREEN + MainPlugin.me.getOnline(MainPlugin.me.subdomain.getSubdomain(p.getName())));
        } else if (s.equals("bedwars_hub")) {
            scoreboard.set(LegacyColor.GRAY + "Бедварс хаб");
            scoreboard.set("");
            scoreboard.set(LegacyColor.DARK_AQUA + "Жетоны: " + LegacyColor.AQUA + MainPlugin.me.points.getPoints(p, PointsType.BEDWARS)+points(p));
            scoreboard.set(LegacyColor.GOLD + "Ранг: " + LegacyColor.WHITE + MainPlugin.me.points.getRankSymbol(MainPlugin.me.points.getRank(p, PointsType.BEDWARS)));
            scoreboard.set(LegacyColor.DARK_AQUA + "Пасхалок: " + LegacyColor.AQUA + MainPlugin.me.head.getHeads(p));
            scoreboard.set(LegacyColor.DARK_GREEN + "Онлайн: " + LegacyColor.GREEN + MainPlugin.me.getOnline(MainPlugin.me.subdomain.getSubdomain(p.getName())));
        } else if (s.equals("duels_hub")) {
            scoreboard.set(LegacyColor.GRAY + "Хаб дуэлей");
            scoreboard.set("");
            scoreboard.set(LegacyColor.DARK_AQUA + "Жетоны: " + LegacyColor.AQUA + MainPlugin.me.points.getPoints(p, PointsType.DUELS)+points(p));
            scoreboard.set(LegacyColor.GOLD + "Ранг: " + LegacyColor.WHITE + MainPlugin.me.points.getRankSymbol(MainPlugin.me.points.getRank(p, PointsType.DUELS)));
            scoreboard.set(LegacyColor.DARK_AQUA + "Пасхалок: " + LegacyColor.AQUA + MainPlugin.me.head.getHeads(p));
            scoreboard.set(LegacyColor.DARK_GREEN + "Онлайн: " + LegacyColor.GREEN + MainPlugin.me.getOnline(MainPlugin.me.subdomain.getSubdomain(p.getName())));
        } else if (s.equals("hidenseek_hub")) {
            scoreboard.set(LegacyColor.GRAY + "Хаб пряток");
            scoreboard.set("");
            scoreboard.set(LegacyColor.DARK_AQUA + "Жетоны: " + LegacyColor.AQUA + MainPlugin.me.points.getPoints(p, PointsType.HIDENSEEK)+points(p));
            scoreboard.set(LegacyColor.GOLD + "Ранг: " + LegacyColor.WHITE + MainPlugin.me.points.getRankSymbol(MainPlugin.me.points.getRank(p, PointsType.HIDENSEEK)));
            scoreboard.set(LegacyColor.DARK_AQUA + "Пасхалок: " + LegacyColor.AQUA + MainPlugin.me.head.getHeads(p));
            scoreboard.set(LegacyColor.DARK_GREEN + "Онлайн: " + LegacyColor.GREEN + MainPlugin.me.getOnline(MainPlugin.me.subdomain.getSubdomain(p.getName())));
        } else if (s.equals("arcade_hub")) {
            scoreboard.set(LegacyColor.GRAY + "Хаб аркад");
            scoreboard.set("");
            scoreboard.set(LegacyColor.DARK_AQUA + "Пасхалок: " + LegacyColor.AQUA + MainPlugin.me.head.getHeads(p));
            scoreboard.set(LegacyColor.GOLD + "Монеты: " + LegacyColor.YELLOW + MainPlugin.me.money.getBalance(p.getName()).count+ LegacyColor.WHITE +money(p));
            scoreboard.set(LegacyColor.DARK_GREEN + "Онлайн: " + LegacyColor.GREEN + MainPlugin.me.getOnline(MainPlugin.me.subdomain.getSubdomain(p.getName())));
        } else if (s.equals("colorbattle_hub")) {
            scoreboard.set(LegacyColor.GRAY + "Хаб колорбаттла");
            scoreboard.set("");
            scoreboard.set(LegacyColor.DARK_AQUA + "Жетоны: " + LegacyColor.AQUA + MainPlugin.me.points.getPoints(p, PointsType.COLORBATTLE)+points(p));
            scoreboard.set(LegacyColor.GOLD + "Ранг: " + LegacyColor.WHITE + MainPlugin.me.points.getRankSymbol(MainPlugin.me.points.getRank(p, PointsType.COLORBATTLE)));
            scoreboard.set(LegacyColor.DARK_AQUA + "Пасхалок: " + LegacyColor.AQUA + MainPlugin.me.head.getHeads(p));
            scoreboard.set(LegacyColor.DARK_GREEN + "Онлайн: " + LegacyColor.GREEN + MainPlugin.me.getOnline(MainPlugin.me.subdomain.getSubdomain(p.getName())));
        }
        if (!s.equals("hub")) {
            scoreboard.set("");
            scoreboard.set(LegacyColor.GRAY + "Выйти в хаб: /hub");
        }
        return scoreboard;
    }

    public ScoreMenu loginSB(Player p, ScoreMenu scoreboard) {
        WorldInfo s = MainPlugin.me.worlds.getWorld(p.getWorld().getName());
        scoreboard.set(LegacyColor.GRAY + "Авторизация");
        scoreboard.set("");
        scoreboard.set(LegacyColor.RED + LegacyColor.YELLOW + (MainPlugin.me.auth.isRegistered(p.getName()) ? "Авторизуйся" : "Зарегистрируйся"));
        scoreboard.set(LegacyColor.GOLD + LegacyColor.UNDERLINE + "Напиши пароль в чат");
        return scoreboard;
    }

//    public ScoreMenu skypvpSB(Player p, ScoreMenu scoreboard) {
//        String s = p.getWorld().getName();
//        scoreboard.set(c.gray + "Скайпвп");
//        scoreboard.set("");
//        scoreboard.set(c.dark_green + "Убийств: " + c.green + MainPlugin.me.skypvp.getPlayer(p.getName()).getKills());
//        scoreboard.set(c.dark_red + "Смертей: " + c.red + MainPlugin.me.skypvp.getPlayer(p.getName()).getDeaths());
//        scoreboard.set(c.dark_aqua + "Жетоны: " + c.aqua + MainPlugin.me.skypvp.getPlayer(p.getName()).getTokens()+points(p));
//        scoreboard.set("");
//        scoreboard.set(c.gray + "Выйти в хаб: /hub");
//        return scoreboard;
//    }

//    public ScoreMenu capybaraSB(Player p, ScoreMenu scoreboard) {
//        String s = p.getWorld().getName();
//        scoreboard.set(c.gray + "Капибара");
//        scoreboard.set("");
//        scoreboard.set(c.dark_aqua + "Жетоны: " + c.aqua + MainPlugin.me.capybara.getPlotFromPlayer(p.getName()).getTokens()+points(p));
//        scoreboard.set(c.dark_purple + "Умножение: " + c.light_purple + MainPlugin.me.capybara.getPlotFromPlayer(p.getName()).getMultiplier()+"х");
//        scoreboard.set(c.dark_green + "Ребитх: " + c.green + MainPlugin.me.capybara.getPlotFromPlayer(p.getName()).getRebirth()+"х");
//        scoreboard.set("");
//        scoreboard.set(c.gray + "Выйти в хаб: /hub");
//        return scoreboard;
//    }

//    public ScoreMenu tntrunSB(Player p, ScoreMenu scoreboard, TntrunProcess process) {
//        scoreboard.set(c.gray + "Тнтран");
//        scoreboard.set("");
//        scoreboard.set(c.gold + "Ранг: " + c.white + MainPlugin.me.points.getRankSymbol(MainPlugin.me.points.getRank(p, PointsType.TNTRUN)));
//        scoreboard.set(c.dark_aqua + "Жетоны: " + c.aqua + MainPlugin.me.points.getPoints(p, PointsType.TNTRUN)+points(p));
//        scoreboard.set("");
//
//        if (process.started) {
//            int c0 = 0;
//            for (TntrunPlayer pl : process.players)
//                if (!pl.dead && !pl.left) c0++;
//            scoreboard.set(c.yellow + c0 + c.gold + " / " +
//                    c.yellow + process.players.size() + c.gold + " игроков");
//            if (!process.getPlayer(p.getUniqueId()).dead)
//                scoreboard.set(c.blue + process.getFloor(p.getLocation().getBlockY()) + c.aqua + " этаж");
//        } else {
//            scoreboard.set(c.yellow + process.players.size() + c.gold + " / " +
//                    c.yellow + process.prop.maxPlayers + c.gold + " игроков");
//            scoreboard.set("");
//            scoreboard.set(c.gray + "Выйти в хаб: /hub");
//        }
//        return scoreboard;
//    }

//    public ScoreMenu hidenseekSB(Player p, ScoreMenu scoreboard, HidenseekProcess process) {
//        scoreboard.set(c.gray + "Прятки");
//        scoreboard.set("");
//        scoreboard.set(c.gold + "Ранг: " + c.white + MainPlugin.me.points.getRankSymbol(MainPlugin.me.points.getRank(p, PointsType.HIDENSEEK)));
//        scoreboard.set(c.dark_aqua + "Жетоны: " + c.aqua + MainPlugin.me.points.getPoints(p, PointsType.HIDENSEEK)+points(p));
//        scoreboard.set("");
//        if (process.started) {
//            int hc = 0;
//            int sc = 0;
//            for (HidenseekPlayer pl : process.players) {
//                if (!pl.dead && !pl.left) {
//                    if (pl.seeker) sc++;
//                    else hc++;
//                }
//            }
//            if (process.seek_started) {
//                scoreboard.set(c.green+"Ищите!");
//            } else {
//                scoreboard.set(c.yellow+"Прячьтесь!");
//            }
//            scoreboard.set("");
//            HidenseekPlayer pl = process.getPlayer(p);
//            if (pl.seeker) {
//                scoreboard.set(c.dark_green + "Ты" + c.green + " хантер");
//            } else {
//                scoreboard.set(c.dark_green + "Ты" + c.green + " блок");
//            }
//            scoreboard.set(c.gold + "Блоки: "+ c.yellow+hc);
//            scoreboard.set(c.dark_aqua + "Хантеры: "+ c.aqua+sc);
//        } else {
//            scoreboard.set(c.yellow + process.players.size() + c.gold + " / " +
//                    c.yellow + process.prop.maxPlayers + c.gold + " игроков");
//            scoreboard.set("");
//            scoreboard.set(c.gray + "Выйти в хаб: /hub");
//        }
//
//        return scoreboard;
//    }

//    public ScoreMenu duelsSB(Player p, ScoreMenu scoreboard, DuelsProcess process) {
//        scoreboard.set(c.gray + "Дуэль");
//        scoreboard.set("");
//        scoreboard.set(c.gold + "Ранг: " + c.white + MainPlugin.me.points.getRankSymbol(MainPlugin.me.points.getRank(p, PointsType.DUELS)));
//        scoreboard.set(c.dark_aqua + "Жетоны: " + c.aqua + MainPlugin.me.points.getPoints(p, PointsType.DUELS)+points(p));
//        scoreboard.set("");
//        scoreboard.set(c.dark_green + "Кит: "+ c.green+process.kit.display_name);
//        if (!process.getStarted()) {
//            scoreboard.set("");
//            scoreboard.set(c.gray + "Выйти в хаб: /hub");
//        }
//
//        return scoreboard;
//    }

//    public ScoreMenu skywarsSB(Player p, ScoreMenu scoreboard, SkywarsMinigame.skywarsProcess process) {
//        scoreboard.set(c.gray + "Скайварс");
//        scoreboard.set("");
//        scoreboard.set(c.gold + "Ранг: " + c.white + MainPlugin.me.points.getRankSymbol(MainPlugin.me.points.getRank(p, PointsType.SKYWARS)));
//        scoreboard.set(c.dark_aqua + "Жетоны: " + c.aqua + MainPlugin.me.points.getPoints(p, PointsType.SKYWARS)+points(p));
//        if (process.started) {
//            scoreboard.set(c.dark_red + "Убийств: " + c.red + process.getPlayer(p).kills);
//            scoreboard.set("");
//            int c0 = 0;
//            for (SkywarsMinigame.skywarsPlayer pl : process.players)
//                if (!pl.dead && !pl.left) c0++;
//            scoreboard.set(c.yellow + c0 + c.gold + " / " +
//                    c.yellow + process.players.size() + c.gold + " игроков");
//        } else {
//            scoreboard.set("");
//            scoreboard.set(c.yellow + process.players.size() + c.gold + " / " +
//                    c.yellow + process.prop.maxPlayers + c.gold + " игроков");
//            scoreboard.set("");
//            scoreboard.set(c.gray + "Выйти в хаб: /hub");
//        }
//        return scoreboard;
//    }

//    public ScoreMenu colorbattleSB(Player p, ScoreMenu scoreboard, ColorbattleProcess process) {
//        scoreboard.set(c.gray + "Колорбаттл");
//        scoreboard.set("");
//        scoreboard.set(c.gold + "Ранг: " + c.white + MainPlugin.me.points.getRankSymbol(MainPlugin.me.points.getRank(p, PointsType.COLORBATTLE)));
//        scoreboard.set(c.dark_aqua + "Жетоны: " + c.aqua + MainPlugin.me.points.getPoints(p, PointsType.COLORBATTLE)+points(p));
//        if (process.started) {
//            scoreboard.set(c.dark_green + "Сложность: " + c.green + ((int)process.difficulty)+"%");
//            scoreboard.set("");
//            int c0 = 0;
//            for (ColorbattlePlayer pl : process.players)
//                if (!pl.dead && !pl.left) c0++;
//            scoreboard.set(c.yellow + c0 + c.gold + " / " +
//                    c.yellow + process.players.size() + c.gold + " игроков");
//        } else {
//            scoreboard.set("");
//            scoreboard.set(c.yellow + process.players.size() + c.gold + " / " +
//                    c.yellow + ColorbattleMinigame.max_players + c.gold + " игроков");
//            scoreboard.set("");
//            scoreboard.set(c.gray + "Выйти в хаб: /hub");
//        }
//        return scoreboard;
//    }

//    public ScoreMenu bedwarsSB(Player p, ScoreMenu scoreboard, BedwarsProcess process) {
//        scoreboard.set(c.gray + "Бедварс");
//        scoreboard.set("");
//        scoreboard.set(c.gold + "Ранг: " + c.white + MainPlugin.me.points.getRankSymbol(MainPlugin.me.points.getRank(p, PointsType.BEDWARS)));
//        scoreboard.set(c.dark_aqua + "Жетоны: " + c.aqua + MainPlugin.me.points.getPoints(p, PointsType.BEDWARS)+points(p));
//        scoreboard.set("");
//
//        int ni = -1;
//        int k = 0;
//        for (BedwarsTeam t:process.teams) {
//            for (BedwarsPlayer pl:t.players) {
//                if (pl.uuid.equals(p.getUniqueId())) {
//                    ni = k;
//                    break;
//                }
//            }
//            if (ni != -1)
//                break;
//            k++;
//        }
//
//        List<String> wc = List.of(
//                c.red, c.yellow,
//                c.green, c.blue);
//
//        List<String> ws = List.of(
//                "Красная","Желтая",
//                "Зеленая","Синяя");
//
//        scoreboard.set("");
//        scoreboard.set("Команда:");
//        scoreboard.set(wc.get(ni)+ws.get(ni));
//        scoreboard.set("");
//
//        if (process.started) {
//            for (int i = 0; i < process.teams.size(); i++) {
//                BedwarsTeam t = process.teams.get(i);
//                String y = " ■ ";
//                if (!t.have_bed) y = " x ";
//                if (!t.dead) {
//                    scoreboard.set(wc.get(i) + y + ws.get(i) + ": " + t.players.size());
//                } else {
//                    scoreboard.set(c.gray + c.strikethrough + y + ws.get(i) + ": " + t.players.size());
//                }
//            }
//        } else {
//            scoreboard.set(c.yellow + process.getPlayers().size() + c.gold + " / " +
//                    c.yellow + BedwarsMinigame.maxPlayers + c.gold + " игроков");
//            scoreboard.set("");
//            scoreboard.set(c.gray + "Выйти в хаб: /hub");
//        }
//
//        return scoreboard;
//    }

//    public ScoreMenu landioSB(Player p, ScoreMenu scoreboard, Land land) {
//        if (land == null) return scoreboard;
//        scoreboard.set(c.gray + "Ланд.ио");
//        scoreboard.set("");
//        scoreboard.set(c.gold + "Ранг: " + c.white + MainPlugin.me.points.getRankSymbol(MainPlugin.me.points.getRank(p, PointsType.LANDIO)));
//        scoreboard.set(c.dark_aqua + "Жетоны: " + c.aqua + MainPlugin.me.points.getPoints(p, PointsType.LANDIO)+points(p));
//        scoreboard.set("");
//
//        List<Land> places = MainPlugin.me.landio.getPlaces(5);
//
//        for (int i = 0; i < 5; i++) {
//            if (places.size() > i) {
//                Land l = places.get(i);
//                scoreboard.set(c.gold+(i+1)+". "+c.gray+l.player.getName()+" "+c.white+l.getPercent()+"%");
//            } else {
//                scoreboard.set(c.gold+(i+1)+". "+c.gray+"... "+c.white+"0%");
//            }
//        }
//
//        if (!places.contains(land)) {
//            scoreboard.set("");
//            scoreboard.set(c.gold + land.getPlace() + ". " + c.gray + p.getName() + " " + c.white + land.getPercent() + "%");
//        }
//
//        if (land.spectator) {
//            scoreboard.set("");
//            scoreboard.set(c.gray + "Выйти в хаб: /hub");
//        }
//
//        return scoreboard;
//    }

    public void update(Player p) {
        Scoreboard bsb = sbs.get(p.getUniqueId());

        if (!MainPlugin.me.player.getPlayer(p).getScoreboardView()) {
            if (bsb != null) {
                for (Objective o : bsb.getObjectives()) {
                    if (Objects.equals(o.getName(), "score")) {
                        o.unregister();
                        break;
                    }
                }
                sbs.remove(p.getUniqueId());
            }
            return;
        }

        if (bsb == null) {
            bsb = manager.getNewScoreboard();
            sbs.put(p.getUniqueId(), bsb);
            Bukkit.getPluginManager().callEvent(new ScoreboardCreateEvent(p, bsb));
        }

        ScoreMenu scoreboard = new ScoreMenu(" ".repeat(7) + LegacyColor.RED + LegacyColor.BOLD + "SLOGAN" + " ".repeat(7), bsb, true);
        scoreboard.set(LegacyColor.BOLD + LegacyColor.WHITE + MainPlugin.ip);

        Minigame m = Minigames.getMinigame(p);
        if (m != null && (m.getProcess(p) == null || !m.getProcess(p).getPlayer(p).isLeft())) {
            scoreboard = m.updateScoreboard(p, scoreboard);
        } else {
            WorldSection s = MainPlugin.me.worlds.getSection(p.getWorld().getName());
            if (s != null) {
                if (s.getName().equals("default") || s.getName().equals("subhub")) scoreboard = hubSB(p, scoreboard);
                else if (s.getName().equals("login")) scoreboard = loginSB(p, scoreboard);
                else scoreboard = defaultSB(p, scoreboard);
            }
        }

        if (!alert.isEmpty()) {
            scoreboard.set("");
            for (TextComponent i:alert)
                scoreboard.set(LegacyColor.GOLD +i.content());
        }

        scoreboard.open();
        p.setScoreboard(bsb);
    }

    @EventHandler
    public void onOnline(OnlineChangedEvent e) {
        for (Player p:Bukkit.getOnlinePlayers()) update(p);
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent e) {
        Player p = e.getEntity();
        EntityDamageEvent cause = p.getLastDamageCause();
        if (cause != null) {
            Entity damager = cause.getEntity();
            if (damager instanceof Player) {
                update(p);
                update((Player) damager);
            }
        }
    }

    @EventHandler(priority=EventPriority.HIGHEST)
    public void onWorldTP(WorldTeleportEvent e) {
        update(e.getPlayer());
    }
}
