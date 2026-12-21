package ru.themixray.mainplugin.minigames.duels;

import net.kyori.adventure.text.Component;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scoreboard.*;
import org.bukkit.util.Vector;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.commands.PlayAgainCommand;
import ru.themixray.mainplugin.minigames.abc.TempWorld;
import ru.themixray.mainplugin.minigames.abc.points.PointsType;
import ru.themixray.mainplugin.minigames.abc.Process;
import ru.themixray.mainplugin.util.KitManager;
import ru.themixray.mainplugin.util.LegacyColor;

import java.util.ArrayList;
import java.util.List;

public class DuelsProcess implements Process {
    private final DuelsMinigame duelsMinigame;

    public DuelsWorld prop;

    public TempWorld temp_world;
    public World world;

    public List<DuelsPlayer> players;
    public KitManager.Kit kit;
    public Scoreboard sb;

    public boolean started;
    public boolean finished;
    public boolean hide;

    public DuelsProcess(DuelsMinigame duelsMinigame,
                        DuelsWorld properties,
                        KitManager.Kit kit,
                        boolean hide) {
        this.duelsMinigame = duelsMinigame;
        this.prop = properties;

        temp_world = TempWorld.copyWorld(prop.original,"duels_hub");

        world = temp_world.getWorld();
        world.getWorldBorder().setSize(96);
        world.setGameRule(GameRule.FALL_DAMAGE, false);

        this.finished = false;
        this.started = false;
        this.hide = hide;
        this.kit = kit;
        this.players = new ArrayList<>();
    }

    public void start() {
        new BukkitRunnable() {
            public int times = 3;

            public void run() {
                for (DuelsPlayer p : getPlayers()) {
                    p.getPlayer().playSound(p.getPlayer().getLocation(), Sound.BLOCK_NOTE_BLOCK_CHIME, 10, 1);

                    if (times == 3) {
                        p.getPlayer().sendTitle("",  LegacyColor.RED+"[ "+LegacyColor.DARK_RED+LegacyColor.BOLD+"3 "+LegacyColor.RED+"]", 10, 0,10);
                    } else if (times == 2) {
                        p.getPlayer().sendTitle("",  LegacyColor.YELLOW+"[ "+LegacyColor.GOLD+LegacyColor.BOLD+"2 "+LegacyColor.YELLOW+"]", 10, 0,10);
                    } else if (times == 1) {
                        p.getPlayer().sendTitle("",  LegacyColor.GREEN+"[ "+LegacyColor.DARK_GREEN+LegacyColor.BOLD+"1 "+LegacyColor.GREEN+"]", 10, 0,10);
                    }
                }

                times--;

                if (times == 0) {
                    cancel();
                    forceStart();
                }
            }
        }.runTaskTimer(MainPlugin.me, 20, 20);
    }

    public void forceStart() {
        if (started) return;
        started = true;
        for (int i = 0; i < players.size(); i++) {
            DuelsPlayer v = players.get(i);
            Player p = v.getPlayer();

            MainPlugin.me.saves.setLast(p);
            Location l = prop.pos.get(i).toLocation(world);
            l.setYaw(180 * (1 - i));
            p.teleport(l);
            MainPlugin.me.menu.setMenu(p);
            p.setGameMode(GameMode.SURVIVAL);
            p.setHealth(20);
            p.setFoodLevel(20);
            p.getInventory().clear();
            duelsMinigame.kits.setKit(p, kit);
            MainPlugin.me.scoreboard.update(p);
            addObjective(p);
            p.playSound(p.getLocation(),
                    Sound.EVENT_RAID_HORN, 20, 1);
        }

    }

    public void addObjective(Player p) {
        Scoreboard s = p.getScoreboard();
        removeObjective(p);
        Objective h = s.registerNewObjective("showhealth",
                Criterias.HEALTH, Component.text("ХП"), RenderType.HEARTS);
        h.setDisplaySlot(DisplaySlot.BELOW_NAME);
    }

    public void removeObjective(Player p) {
        Scoreboard s = p.getScoreboard();
        Objective h = s.getObjective("showhealth");
        if (h != null) h.unregister();
    }

    public void death(Player pl) {
        getPlayer(pl).dead = true;
        pl.setGameMode(GameMode.SPECTATOR);
        pl.getInventory().clear();
        MainPlugin.me.menu.setMenu(pl);
        lookup();
        for (DuelsPlayer p : players)
            MainPlugin.me.scoreboard.update(p.getPlayer());
    }

    public void lookup() {
        int live = 0;
        Player lp = null;
        for (DuelsPlayer v : players) {
            Player i = v.getPlayer();
            if (!v.isDead()) {
                live++;
                lp = i;
            }
        }

        if (live < 2 && !getFinished()) {
            finish();
            if (live == 1) {
                for (DuelsPlayer i : players)
                    if (!i.isDead()) lp = i.getPlayer();
                MainPlugin.me.points.plusPoints(lp, PointsType.DUELS, 5);
                MainPlugin.me.points.plusRank(lp, PointsType.DUELS, 1);

                lp.setAllowFlight(true);
                for (DuelsPlayer i : players) {
                    PlayAgainCommand.sendFinishMessage(i.getPlayer(), null, lp.getName(), "duels");
                    i.getPlayer().sendTitle(LegacyColor.GREEN + "Конец игры!",
                            LegacyColor.YELLOW + lp.getName() + LegacyColor.GOLD + " выиграл(а)",
                            5, 5 * 30 - 10, 5);
                }
            } else if (live == 0) {
                for (DuelsPlayer i : players) {
                    i.getPlayer().sendTitle(LegacyColor.GREEN + "Конец игры!",
                            LegacyColor.YELLOW + "Никто " + LegacyColor.GOLD + "не выиграл",
                            5, 5 * 30 - 10, 5);
                }
            }
        }
    }

    public void finish() {
        if (!finished) {
            finished = true;
            new BukkitRunnable() {
                @Override
                public void run() {
                    if (!players.isEmpty()) {
                        for (DuelsPlayer j : new ArrayList<>(players)) {
                            Player i = j.getPlayer();
                            for (PotionEffect p : i.getActivePotionEffects())
                                i.removePotionEffect(p.getType());
                            quit(i, true);
                        }
                    }
                    delete();
                }
            }.runTaskLater(duelsMinigame.plugin, 5 * 30);
        }
    }

    public boolean join(Player p) {
        if (!started && !finished && players.size() < 2) {
            Process.sendJoinMessage(this, 2, p);

            players.add(new DuelsPlayer(p,false,false));
            MainPlugin.me.saves.setLast(p);
            p.getInventory().clear();
            if (players.size() == 2) {
                start();
                for (DuelsPlayer pl : players)
                    MainPlugin.me.scoreboard.update(pl.getPlayer());
            } else {
                p.teleport(new Vector(0, 250, 0).toLocation(world));
                MainPlugin.me.menu.setMenu(p);
                p.setGameMode(GameMode.ADVENTURE);
            }
            p.setHealth(20);
            p.setFoodLevel(20);
            MainPlugin.me.scoreboard.update(p);
            return true;
        }
        return false;
    }

    public void quit(Player p, boolean tp) {
        players.removeIf((o) -> o.getPlayer().equals(p));

        if (!finished)
            Process.sendQuitMessage(this, 2, p);

        p.setGameMode(GameMode.SURVIVAL);
        p.setAllowFlight(false);
        p.setHealth(20);
        p.getInventory().clear();
        MainPlugin.me.menu.setMenu(p);
        p.setExp(0);
        if (tp && p.isOnline()) MainPlugin.me.worlds.teleport(p, "duels_hub");
        for (DuelsPlayer pl : players) MainPlugin.me.scoreboard.update(pl.getPlayer());
        removeObjective(p);
        if (finished) p.resetTitle();

        if (players.isEmpty()) delete();
        else if (players.size() == 1) finish();
        else if (started) lookup();
    }

    public void delete() {
        duelsMinigame.processes.remove(this);
        temp_world.delete();
    }

    public World getWorld() {
        return world;
    }

    @Override
    public boolean isFinished() {
        return finished;
    }

    @Override
    public boolean isStarted() {
        return started;
    }

    @Override
    public boolean joinPlayer(Player player) {
        return join(player);
    }

    @Override
    public void quitPlayer(Player player) {
        quit(player, true);
    }

    @Override
    public void killPlayer(Player player) {
        death(player);
    }

    public DuelsPlayer getPlayer(Player p) {
        for (DuelsPlayer pl : players)
            if (pl.getPlayer().equals(p))
                return pl;
        return null;
    }

    @Override
    public List<DuelsPlayer> getPlayers() {
        return players;
    }

    @Override
    public List<DuelsPlayer> getPlayers(boolean not_left, boolean not_dead) {
        List<DuelsPlayer> p = new ArrayList<>();
        for (DuelsPlayer pl : players) {
            if ((not_left && pl.isLeft()) ||
                (not_dead && pl.isDead()))
                continue;
            p.add(pl);
        }
        return p;
    }

    public boolean getFinished() {
        return finished;
    }

    public boolean getStarted() {
        return started;
    }
}
