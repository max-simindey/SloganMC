package ru.themixray.mainplugin.minigames.tntrun;

import com.google.common.primitives.Ints;
import com.xxmicloxx.NoteBlockAPI.model.FadeType;
import com.xxmicloxx.NoteBlockAPI.model.Playlist;
import com.xxmicloxx.NoteBlockAPI.model.RepeatMode;
import com.xxmicloxx.NoteBlockAPI.model.SoundCategory;
import com.xxmicloxx.NoteBlockAPI.songplayer.Fade;
import com.xxmicloxx.NoteBlockAPI.songplayer.RadioSongPlayer;
import org.bukkit.*;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.commands.PlayAgainCommand;
import ru.themixray.mainplugin.minigames.abc.TempWorld;
import ru.themixray.mainplugin.minigames.abc.points.PointsType;
import ru.themixray.mainplugin.minigames.abc.Process;
import ru.themixray.mainplugin.util.SomeUtil;
import ru.themixray.mainplugin.util.LegacyColor;

import java.text.SimpleDateFormat;
import java.util.*;

public class TntrunProcess implements Process {
    private final TntrunMinigame tntrunMinigame;

    public TempWorld temp_world;
    public World world;

    public int norm;
    public int max;

    public TntrunWorld prop;

    public List<TntrunPlayer> players;

    public boolean timer_started = false;
    public boolean started;
    public boolean finished;

    public int wait_time;
    public long create_time;

    public RadioSongPlayer rsp;

    public BukkitTask points_task;
    public BukkitTask waiter;

    public TntrunProcess(TntrunMinigame tntrunMinigame, TntrunWorld properties, int norm, int max) {
        this.tntrunMinigame = tntrunMinigame;

        create_time = System.currentTimeMillis();
        finished = false;
        started = false;
        wait_time = -1;

        this.prop = properties;

        temp_world = TempWorld.copyWorld(prop.original,"tntrun_hub");
        world = temp_world.getWorld();
        world.setGameRule(GameRule.DO_IMMEDIATE_RESPAWN, true);

        this.players = new ArrayList<>();

        rsp = new RadioSongPlayer(new Playlist(tntrunMinigame.songs), SoundCategory.RECORDS);
        rsp.setRepeatMode(RepeatMode.ALL);
        rsp.setPlaying(true);

        this.norm = norm;
        this.max = max;

        waiter = new BukkitRunnable() {
            private long millis;

            @Override
            public void run() {
                millis = System.currentTimeMillis();

                if (wait_time != -1) {
                    long m = wait_time - (millis - create_time);
                    String t = "";
                    if (m > 60000) {
                        t = LegacyColor.RED + "Осталось: " +
                                LegacyColor.BOLD + new SimpleDateFormat("mm").format(new Date(m)) + LegacyColor.RED + "мин " +
                                LegacyColor.BOLD + new SimpleDateFormat("ss").format(new Date(m)) + LegacyColor.RED + "сек";
                    } else {
                        t = LegacyColor.RED + "Осталось: " +
                                LegacyColor.BOLD + new SimpleDateFormat("ss").format(new Date(m)) + LegacyColor.RED + "сек";
                    }
                    if (millis - create_time > wait_time) {
                        if (!started) start();
                        cancel();
                        return;
                    } else if (millis - create_time > wait_time - 5000) {
                        rsp.setPlaying(false, new Fade(FadeType.LINEAR, 20));
                    }
                    if (prop.maxPlayers < 2 || started) {
                        cancel();
                        return;
                    }
                    for (TntrunPlayer p : players)
                        if (!p.left) SomeUtil.sendActionBar(p.player, t);
                } else {
                    for (TntrunPlayer p : players)
                        if (!p.left) SomeUtil.sendActionBar(p.player, LegacyColor.GOLD + "Ждем игроков...");
                }
            }
        }.runTaskTimer(tntrunMinigame.plugin, 20, 20);
    }

    public List<Item> spawnPoints(int points_per_floor) {
        List<Item> items = new ArrayList<>();
        int floor_start = prop.pos.getBlockY();
        List<Integer> floors = new ArrayList<>();
        for (TntrunPlayer t : getPlayersNonLeft()) {
            if (!t.dead) {
                int y = getFloor(t.player.getLocation().getBlockY()) - 1;
                y = floor_start - (prop.floor_height * y);
                if (!floors.contains(y)) floors.add(y);
            }
        }
        int points = floors.size() * points_per_floor;
        List<Integer> x = Ints.asList(SomeUtil.randints(points, -prop.width, prop.width));
        List<Integer> z = Ints.asList(SomeUtil.randints(points, -prop.width, prop.width));
        for (int f = 0; f < floors.size(); f++) {
            for (int e = 0; e < points_per_floor; e++) {
                items.add(world.dropItem(new Location(world, x.get(e),
                        floors.get(f), z.get(e)), tntrunMinigame.getPointsItem()));
            }
        }
        return items;
    }

    public void start() {
        if (timer_started) return;
        timer_started = true;

        new BukkitRunnable() {
            public int times = 3;

            public void run() {
                for (TntrunPlayer p : getPlayers()) {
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
        rsp.setPlaying(true);
        for (TntrunPlayer p : getPlayersNonLeft())
            if (!p.left) p.player.playSound(p.player.getLocation(),
                    Sound.EVENT_RAID_HORN, 20, 1);
        for (TntrunPlayer p : players) {
            Player pl = p.player;
            pl.setGameMode(GameMode.SURVIVAL);
            MainPlugin.me.scoreboard.update(pl);
            tntrunMinigame.setSpeed(pl.getInventory(), pl);
            tntrunMinigame.setDoubleJump(pl.getInventory(), pl);
            tntrunMinigame.bb(pl.getLocation(), pl, this);
        }

        points_task = new BukkitRunnable() {
            public void run() {
                List<Item> entities = spawnPoints(getPlayersNonLeft().size() / 2);
                new BukkitRunnable() {
                    public void run() {
                        for (Item i : entities) {
                            i.remove();
                        }
                    }
                }.runTaskLater(tntrunMinigame.plugin, 300);
            }
        }.runTaskTimer(tntrunMinigame.plugin, 150, 150);


    }

    public void killPlayer(Player pl) {
        pl.setGameMode(GameMode.SPECTATOR);
        pl.getInventory().clear();
        MainPlugin.me.menu.setMenu(pl);

        int ldp = -1;
        for (TntrunPlayer p : players)
            if (p.death_place > ldp)
                ldp = p.death_place;
        for (TntrunPlayer p : players) {
            if (p.uuid.equals(pl.getUniqueId())) {
                p.dead = true;
                p.death_place = ldp + 1;
            }
        }
        PlayAgainCommand.sendDeathMessage(pl, null, "tntrun");

        lookup();
        for (TntrunPlayer p : getPlayersNonLeft())
            MainPlugin.me.scoreboard.update(p.player);
    }

    public void lookup() {
        int live = 0;
        Player lp = null;
        for (TntrunPlayer i : players) {
            if (!i.dead && !i.left) {
                live++;
                lp = i.player;
            }
        }

        if (live < 2 && !getFinished()) {
            finish();
            if (live == 1) {
                for (TntrunPlayer i : players)
                    if (!i.dead && !i.left) lp = i.player;

                MainPlugin.me.points.plusRank(lp, PointsType.TNTRUN, 1);
                MainPlugin.me.points.plusPoints(lp, PointsType.TNTRUN, 5);
                MainPlugin.me.quests.progressQuest(lp.getName(), "wins_tntrun");
                lp.setAllowFlight(true);

                List<TntrunPlayer> raw_top = new ArrayList<>(players);
                int ldp = -1;
                for (TntrunPlayer pl : players)
                    if (pl.death_place > ldp)
                        ldp = pl.death_place;
                ldp++;
                for (TntrunPlayer r : raw_top)
                    if (r.death_place == -1)
                        r.death_place = ldp;
                raw_top.sort(Comparator.comparingInt(s -> s.death_place));
                Collections.reverse(raw_top);
                raw_top = raw_top.subList(0, Math.min(raw_top.size(), 3));
                List<String> top_names = new ArrayList<>();
                for (TntrunPlayer p : raw_top) {
                    MainPlugin.me.getLogger().info(p.player.getName() + " " + p.death_place);
                    top_names.add(p.player.getName());
                }

                for (TntrunPlayer i : players) {
                    if (!i.left) {
                        i.player.sendTitle(LegacyColor.GREEN + "Конец игры!",
                                LegacyColor.YELLOW + lp.getName() + LegacyColor.GOLD + " выиграл(а)", 5, 15 * 30 - 10, 5);
                        PlayAgainCommand.sendFinishMessage(i.player, null, lp.getName(), top_names, null, "tntrun");
                    }
                }
            } else if (live == 0) {
                for (TntrunPlayer i : players) {
                    if (!i.left) {
                        i.player.sendTitle(LegacyColor.GREEN + "Конец игры!",
                                LegacyColor.YELLOW + "Никто " + LegacyColor.GOLD + "не выиграл", 5, 5 * 30 - 10, 5);
                    }
                }
            }
        }
    }

    public void finish() {
        if (!finished) {
            finished = true;
            if (points_task != null) points_task.cancel();
            new BukkitRunnable() {
                @Override
                public void run() {
                    if (!players.isEmpty()) {
                        List<TntrunPlayer> psc = new ArrayList(getPlayersNonLeft());
                        for (TntrunPlayer i : psc) quit(i.player, true);
                    }
                    delete();
                }
            }.runTaskLater(tntrunMinigame.plugin, 5 * 30);
        }
    }

    public boolean joinPlayer(Player p) {
        if (canJoin(p)) {
            Process.sendJoinMessage(this, prop.maxPlayers, p);

            MainPlugin.me.saves.setLast(p);
            p.getInventory().clear();
            p.teleport(prop.pos.toLocation(world));
            MainPlugin.me.menu.setMenu(p);
            p.setGameMode(GameMode.ADVENTURE);
            p.setHealth(20);
            p.setFoodLevel(20);

            rsp.addPlayer(p);
            players.add(new TntrunPlayer(p.getUniqueId()));

            for (TntrunPlayer pl : getPlayersNonLeft())
                MainPlugin.me.scoreboard.update(pl.player);

            if (players.size() == prop.maxPlayers) start();
            else if (players.size() == 2) {
                wait_time = 60000;
                create_time = System.currentTimeMillis();
            } else if (players.size() == prop.normPlayers) {
                wait_time -= 20000;
                if (wait_time < 0) start();
            }
            return true;
        }
        return false;
    }

    public void quit(Player p, boolean tp) {
        boolean left = started && getPlayer(p.getUniqueId()).left;
        if (started && !finished) {
            for (TntrunPlayer pl : players)
                if (pl.uuid.equals(p.getUniqueId()))
                    pl.left = true;
        } else {
            for (int i = 0; i < players.size(); i++)
                if (players.get(i).uuid.equals(p.getUniqueId()))
                    players.remove(i);
        }

        rsp.removePlayer(p.getUniqueId());
        p.setGameMode(GameMode.SURVIVAL);
        p.setAllowFlight(false);
        p.setHealth(20);
        p.getInventory().clear();
        MainPlugin.me.menu.setMenu(p);
        p.setExp(0);
        if (tp && p.isOnline()) MainPlugin.me.worlds.teleport(p, "tntrun_hub");
        if (finished) p.resetTitle();

        if (!left) {
            for (TntrunPlayer pl : getPlayersNonLeft()) {
                MainPlugin.me.scoreboard.update(pl.player);
                if (!finished)
                    Process.sendQuitMessage(this, prop.maxPlayers, p);
            }
        }

        if (getPlayersNonLeft().size() == 0) delete();
        else if (started) lookup();
        else if (players.size() == 1) wait_time = -1;
        else if (players.size() == prop.normPlayers - 1) wait_time += 20000;
    }

    public void leave(Player p) {
        quit(p, true);
        if (players.size() == 0) delete();
    }

    public void delete() {
        rsp.setPlaying(false);
        waiter.cancel();
        tntrunMinigame.processes.remove(this);
        temp_world.delete();
    }

    public int getFloor(int y) {
        int floor_start = prop.pos.getBlockY() - 2 + prop.floor_height;
        Map<Integer, Integer> floors = new HashMap<>();
        floors.put(1, floor_start);
        for (int i = 2; i <= prop.floors_count; i++) {
            int l = floor_start - prop.floor_height;
            floors.put(i, l);
            floor_start = l;
        }
        for (Map.Entry<Integer, Integer> e : floors.entrySet()) {
            if (y <= e.getValue() && y >= e.getValue() - (prop.floor_height - 1)) {
                return e.getKey();
            }
        }
        return 0;
    }

    public boolean canJoin(Player p) {
        return !started && getPlayersNonLeft().size() < prop.maxPlayers && !finished;
    }

    public World getWorld() {
        return world;
    }

    public List<TntrunPlayer> getPlayersNonLeft() {
        List<TntrunPlayer> l = new ArrayList<>();
        for (TntrunPlayer pl : players)
            if (!pl.left) l.add(pl);
        return l;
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
    public void quitPlayer(Player player) {
        quit(player, true);
    }

    public TntrunPlayer getPlayer(Player p) {
        return getPlayer(p.getUniqueId());
    }

    @Override
    public List<TntrunPlayer> getPlayers() {
        return players;
    }

    @Override
    public List<TntrunPlayer> getPlayers(boolean not_left, boolean not_dead) {
        List<TntrunPlayer> p = new ArrayList<>();
        for (TntrunPlayer pl : players) {
            if ((not_left && pl.isLeft()) ||
                    (not_dead && pl.isDead()))
                continue;
            p.add(pl);
        }
        return p;
    }

    public TntrunPlayer getPlayer(UUID id) {
        for (TntrunPlayer pl : players)
            if (pl.uuid.equals(id)) return pl;
        return null;
    }

    public boolean getFinished() {
        return finished;
    }

    public boolean getStarted() {
        return started;
    }
}
