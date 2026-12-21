package ru.themixray.mainplugin.minigames.randomrush;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.inventory.ItemStack;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.event.WorldPreTeleportEvent;
import ru.themixray.mainplugin.minigames.abc.Minigame;
import ru.themixray.mainplugin.minigames.abc.Minigames;
import ru.themixray.mainplugin.minigames.abc.points.PointsType;
import ru.themixray.mainplugin.scoreboard.ScoreMenu;
import ru.themixray.mainplugin.util.CustomTextures;
import ru.themixray.mainplugin.util.LegacyColor;
import ru.themixray.mainplugin.util.SendLog;
import ru.themixray.mainplugin.util.UnrealConfig;
import ru.themixray.mainplugin.util.menu.ButtonMenu;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static ru.themixray.mainplugin.util.Icons.points;
import static ru.themixray.mainplugin.util.SendLog.focus;
import static ru.themixray.mainplugin.util.SendLog.sendError;
import static ru.themixray.mainplugin.util.SomeUtil.randint;

public class RandomrushMinigame implements Minigame, Listener {
    private List<RandomrushProcess> processes;
    private List<RandomrushWorld> worlds;
    private UnrealConfig config;

    public RandomrushMinigame() {
        config = new UnrealConfig(MainPlugin.me, "randomrush.yml");

        worlds = ((Map<String,Object>)config.get("worlds")).entrySet().stream()
            .map((o) -> new RandomrushWorld(o.getKey(), (Map<String, Object>) o.getValue())).toList();

        processes = new ArrayList<>();

        Minigames.registerMinigame(this);

        MainPlugin.me.onDisable.add(()->{
            for (RandomrushProcess p:new ArrayList<>(processes)) p.delete();
        });

        Bukkit.getPluginManager().registerEvents(this, MainPlugin.me);
    }

    @Override
    public String getName() {
        return "randomrush";
    }

    @Override
    public RandomrushProcess getProcess(Player player) {
        for (RandomrushProcess s:processes)
            if (s.getPlayer(player) != null)
                return s;
        return null;
    }

    @Override
    public RandomrushProcess getProcess(World world) {
        for (RandomrushProcess s:processes)
            if (s.getWorld().equals(world))
                return s;
        return null;
    }

    @Override
    public boolean joinPlayer(Player player) {
        if (Minigames.inMinigame(player) || getProcess(player) != null) return false;

        for (RandomrushProcess sp:processes)
            if (sp.joinPlayer(player))
                return true;

        RandomrushProcess sgp = new RandomrushProcess(this, worlds.get(randint(0,worlds.size()-1)));

        processes.add(sgp);
        return sgp.joinPlayer(player);
    }

    @Override
    public boolean joinToFriend(Player player, Player friend) {
        if (Minigames.inMinigame(player)) return false;
        RandomrushProcess process = getProcess(friend);
        return process != null && process.joinPlayer(player);
    }

    @Override
    public boolean quitToHub(Player player) {
        RandomrushProcess process = getProcess(player);
        if (process != null) {
            process.quitPlayer(player);
            return true;
        }
        return false;
    }

    @Override
    public boolean hasPlayer(Player player) {
        return getProcess(player) != null && getProcess(player).getPlayer(player) != null && !getProcess(player).getPlayer(player).isLeft();
    }

    @Override
    public ScoreMenu updateScoreboard(Player player, ScoreMenu scoreboard) {
        RandomrushProcess process = getProcess(player);

        scoreboard.set(LegacyColor.GRAY + "Рандомраш");
        scoreboard.set("");
        scoreboard.set(LegacyColor.GOLD + "Ранг: " + LegacyColor.WHITE + MainPlugin.me.points.getRankSymbol(MainPlugin.me.points.getRank(player, PointsType.RANDOMRUSH)));
        scoreboard.set(LegacyColor.DARK_AQUA + "Жетоны: " + LegacyColor.AQUA + MainPlugin.me.points.getPoints(player, PointsType.RANDOMRUSH)+points(player));
        if (process.isStarted()) {
            scoreboard.set(LegacyColor.DARK_RED + "Убийств: " + LegacyColor.RED + process.getPlayer(player).getKills());
            scoreboard.set("");
            scoreboard.set(LegacyColor.YELLOW + process.getNonDead().size() + LegacyColor.GOLD + " / " +
                    LegacyColor.YELLOW + process.getPlayers().size() + LegacyColor.GOLD + " игроков");
        } else {
            scoreboard.set("");
            scoreboard.set(LegacyColor.YELLOW + process.getPlayers().size() + LegacyColor.GOLD + " / " +
                    LegacyColor.YELLOW + process.getInfo().getMaxPlayers() + LegacyColor.GOLD + " игроков");
            scoreboard.set("");
            scoreboard.set(LegacyColor.GRAY + "Выйти в хаб: /hub");
        }
        return scoreboard;
    }

    @Override
    public void sendMenu(Player player) {
        ButtonMenu menu = new ButtonMenu("Меню "+ LegacyColor.GRAY +"рандомраша",3,MainPlugin.me);

        menu.add((p) -> {
                    RandomrushProcess pin = getProcess(p);
                    if (pin.isFinished()||!pin.isStarted()) {
                        pin.quitPlayer(p);
                    } else {
                        sendError(p,"нет");
                    }
                    return true;
                },new ItemStack(Material.NETHER_STAR),4,1,
                LegacyColor.YELLOW +"Хаб", LegacyColor.GOLD +"Телепортироваться в хаб");

        menu.add((p) -> {
                    RandomrushProcess pin = getProcess(p);
                    if (!pin.isStarted() && pin.getNonLeft().size() >= 2) {
                        if (p.hasPermission("mainplugin.start_minigame")) {
                            pin.start();
                        } else if (MainPlugin.me.points.getPoints(p, PointsType.RANDOMRUSH) >= 5){
                            MainPlugin.me.points.minusPoints(p, PointsType.RANDOMRUSH, 5);
                            pin.start();
                        } else {
                            SendLog.sendError(p, "У вас недостаточно жетонов для запуска "+
                                    focus("("+ LegacyColor.AQUA + LegacyColor.BOLD +"5"+ LegacyColor.RESET +points(player)+ LegacyColor.DARK_RED + LegacyColor.BOLD +")"));
                            MainPlugin.sendSgAD(p, "Запуск игр бесплатен для ");
                        }
                    } else {
                        SendLog.sendError(p, "Вы не можете запустить игру сейчас");
                    }
                    return true;
                }, CustomTextures.me.getCustomIcon(player, Material.EMERALD, "skip"), 1, 1,
                LegacyColor.GREEN + "Запустить игру"+ LegacyColor.GRAY +" - "+ LegacyColor.AQUA + LegacyColor.BOLD +"5"+points(player));

        menu.open(player);
    }

    @Override
    public int getMaxProcessOnline() {
        int max = 0;
        for (RandomrushProcess process : processes) {
            if (!process.isStarted()) continue;
            int now = process.getNonLeft().size();
            if (now > max) max = now;
        }
        return max;
    }

    @Override
    public int getTotalOnline() {
        int online = 0;
        for (RandomrushProcess process : processes) {
            if (!process.isStarted()) continue;
            online += process.getNonLeft().size();
        }
        return online;
    }

    public void removeProcess(RandomrushProcess process) {
        processes.remove(process);
    }

    @EventHandler
    public void onWorldTP(WorldPreTeleportEvent e) {
        Player pl = e.getPlayer();
        RandomrushProcess p = getProcess(pl);
        if (p != null) {
            if (!p.isStarted() || p.getPlayer(pl) != null && p.getPlayer(pl).isDead()) {
                p.quitPlayer(pl);
            } else if (p.getPlayer(pl) != null && !p.getPlayer(pl).isDead()) {
                p.killPlayer(pl);
                p.quitPlayer(pl);
            }
        }
    }

    @EventHandler
    public void onMove(PlayerMoveEvent e) {
        Player pl = e.getPlayer();
        RandomrushProcess p = getProcess(pl);
        if (p != null) {
            if (!p.isStarted()) {
                Location island = p.getIsland(pl);
                if (island.getBlockX() != e.getTo().getBlockX() ||
                        island.getBlockY() + 1 != e.getTo().getBlockY() ||
                        island.getBlockZ() != e.getTo().getBlockZ()) {
                    e.setTo(island.clone().add(0.5, 1, 0.5));
                }
            }
        }
    }

    @EventHandler
    public void onRespawn(PlayerRespawnEvent e) {
        Player pl = e.getPlayer();
        RandomrushProcess p = getProcess(pl);
        if (p != null) {
            e.setRespawnLocation(p.getIsland(pl));
        }
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent e) {
        Player pl = e.getEntity();
        RandomrushProcess p = getProcess(pl);
        if (p != null) {
            Player killer = pl.getKiller();
            if (killer != null) {
                MainPlugin.me.points.plusPoints(killer,
                        PointsType.RANDOMRUSH, 2);
                RandomrushPlayer bp = p.getPlayer(killer);
                if (bp != null) bp.addKill();
            }
            p.killPlayer(pl);
        }
    }

    @EventHandler
    public void onLeave(PlayerQuitEvent e) {
        Player pl = e.getPlayer();
        RandomrushProcess p = getProcess(pl);
        if (p != null) {
            p.quitPlayer(pl);
        }
    }
}
