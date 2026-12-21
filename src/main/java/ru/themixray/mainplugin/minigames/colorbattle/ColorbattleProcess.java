package ru.themixray.mainplugin.minigames.colorbattle;

import com.google.common.primitives.Ints;
import com.xxmicloxx.NoteBlockAPI.model.FadeType;
import com.xxmicloxx.NoteBlockAPI.model.Playlist;
import com.xxmicloxx.NoteBlockAPI.model.RepeatMode;
import com.xxmicloxx.NoteBlockAPI.model.SoundCategory;
import com.xxmicloxx.NoteBlockAPI.songplayer.Fade;
import com.xxmicloxx.NoteBlockAPI.songplayer.RadioSongPlayer;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitScheduler;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.commands.PlayAgainCommand;
import ru.themixray.mainplugin.minigames.abc.Process;
import ru.themixray.mainplugin.minigames.abc.TempWorld;
import ru.themixray.mainplugin.minigames.abc.points.PointsType;
import ru.themixray.mainplugin.util.SomeUtil;
import ru.themixray.mainplugin.util.VectorBounds;
import ru.themixray.mainplugin.util.LegacyColor;

import java.text.SimpleDateFormat;
import java.util.*;

import static ru.themixray.mainplugin.util.SomeUtil.rand;

public class ColorbattleProcess implements Process {
    private final ColorbattleMinigame colorBattleMinigame;

    public ColorbattleWorld prop;

    public TempWorld temp_world;
    public World world;

    public List<ColorbattlePlayer> players;

    public boolean timer_started = false;
    public boolean started;
    public boolean finished;

    public int wait_time;
    public long create_time;

    public BukkitTask waiter;
    public BukkitTask points_task;
    public BukkitTask picture_task;

    public RadioSongPlayer rsp;
    public Picture picture;
    public float difficulty = 0;

    public ColorbattleProcess(ColorbattleMinigame colorBattleMinigame, ColorbattleWorld properties) {
        this.colorBattleMinigame = colorBattleMinigame;

        create_time = System.currentTimeMillis();
        finished = false;
        started = false;
        wait_time = -1;

        prop = properties;

        temp_world = TempWorld.copyWorld(prop.original,"colorbattle_hub");

        world = temp_world.getWorld();
        world.setGameRule(GameRule.DO_IMMEDIATE_RESPAWN, true);

        players = new ArrayList<>();

        rsp = new RadioSongPlayer(new Playlist(colorBattleMinigame.songs), SoundCategory.RECORDS);
        rsp.setRepeatMode(RepeatMode.ALL);
        rsp.setPlaying(true);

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
                    if (started) {
                        cancel();
                        return;
                    }
                    for (ColorbattlePlayer p : players)
                        if (!p.left) colorBattleMinigame.sendActionBarTitle(p.player, t);
                } else {
                    for (ColorbattlePlayer p : players)
                        if (!p.left) colorBattleMinigame.sendActionBarTitle(p.player, LegacyColor.GOLD + "Ждем игроков...");
                }
            }
        }.runTaskTimer(colorBattleMinigame.plugin, 20, 20);
    }

    public void pastePicture() {
        Location schem_pos = prop.picture_schem_pos.toLocation(world);
        VectorBounds bounds = prop.picture_pos;
        int barrier_y = bounds.getMin().getBlockY() - 1;
        for (int x = bounds.getMin().getBlockX(); x <= bounds.getMax().getBlockX(); x++)
            for (int z = bounds.getMin().getBlockZ(); z <= bounds.getMax().getBlockZ(); z++)
                schem_pos.getWorld().getBlockAt(x, barrier_y, z).setType(Material.BARRIER);
        picture.paste(schem_pos);
    }

    public void removeColorsPicture(Material exc) {
        Location schem_pos = prop.picture_schem_pos.toLocation(world);
        VectorBounds bounds = prop.picture_pos;
        int barrier_y = bounds.getMin().getBlockY() - 1;
        int picture_y = bounds.getMin().getBlockY();

        for (int x = bounds.getMin().getBlockX(); x <= bounds.getMax().getBlockX(); x++) {
            for (int z = bounds.getMin().getBlockZ(); z <= bounds.getMax().getBlockZ(); z++) {
                Block b = schem_pos.getWorld().getBlockAt(x, picture_y, z);
                if (!b.getType().equals(exc)) {
                    b.setType(Material.AIR);
                    schem_pos.getWorld().getBlockAt(x, barrier_y, z).setType(Material.AIR);
                    schem_pos.getWorld().spawnParticle(
                            Particle.BLOCK_CRUMBLE,
                            b.getLocation().toCenterLocation(),
                            5, 0.1, 0.1, 0.1,
                            b.getType().createBlockData());
                } else {
                    schem_pos.getWorld().getBlockAt(x, barrier_y, z).setType(Material.BARRIER);
                }
            }
        }
    }

    public void findNewSchem() {
        Picture s = null;
        while (s == null || s.equals(picture))
            s = prop.schems.get(rand.nextInt(prop.schems.size()));
        picture = s;
    }

    public Material getExcByDiff() {
        Collections.shuffle(picture.palletes);
        picture.palletes.sort(Comparator.comparingInt(o -> o.count));
        return picture.palletes.get((int) ((100 - difficulty)
                / 100 * (picture.palletes.size() - 1))).material;
    }

    public long getTimeByDiff() {
        long s = (long) (20 * (2 + (100 - difficulty) / 100 * 13));
        MainPlugin.me.getLogger().info(String.valueOf(s));
        return s;
    }

    public List<Item> spawnPoints(int points) {
        List<Item> items = new ArrayList<>();
        List<Integer> x = Ints.asList(SomeUtil.randints(points, prop.picture_pos.getMin().getBlockX(), prop.picture_pos.getMax().getBlockX()));
        List<Integer> z = Ints.asList(SomeUtil.randints(points, prop.picture_pos.getMin().getBlockZ(), prop.picture_pos.getMax().getBlockZ()));
        for (int e = 0; e < points; e++) {
            Location l = new Location(world, x.get(e),
                    prop.picture_pos.getVec1().getY(),
                    z.get(e));
            if (!l.getBlock().getType().isAir())
                items.add(world.dropItem(l.add(0.5, 1.5, 0.5), colorBattleMinigame.getPointsItem()));
        }
        return items;
    }

    public void start() {
        if (timer_started) return;
        timer_started = true;

        new BukkitRunnable() {
            public int times = 3;

            public void run() {
                for (ColorbattlePlayer p : getPlayersNonLeft()) {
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

        difficulty = SomeUtil.randint(0, 10);
        findNewSchem();
        pastePicture();

        rsp.setPlaying(true);

        for (ColorbattlePlayer p : getPlayersNonLeft())
            if (!p.left) p.player.playSound(p.player.getLocation(),
                    Sound.EVENT_RAID_HORN, 20, 1);

        Material exc0 = getExcByDiff();

        for (ColorbattlePlayer p : players) {
            Player pl = p.player;
            pl.setGameMode(GameMode.SURVIVAL);
            MainPlugin.me.scoreboard.update(pl);
            colorBattleMinigame.setDoubleJump(pl.getInventory(), pl);
            pl.getInventory().setItem(4, new ItemStack(exc0));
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
                }.runTaskLater(colorBattleMinigame.plugin, 300);
            }
        }.runTaskTimer(colorBattleMinigame.plugin, 150, 150);

        BukkitScheduler scheduler = Bukkit.getScheduler();

        Runnable pt = new Runnable() {
            public Material exc = exc0;

            @Override
            public void run() {
                if (finished) return;

                removeColorsPicture(exc);
                difficulty += Math.min(Math.max(getPlayersAlive().size(), 4), 10);
                if (difficulty > 100) difficulty = 100;

                for (ColorbattlePlayer p : players) {
                    p.player.getInventory().setItem(4, null);
                    MainPlugin.me.scoreboard.update(p.player);
                }

                new CounterRunnable(colorBattleMinigame,
                        LegacyColor.DARK_RED + "[ " + LegacyColor.RED + LegacyColor.BOLD + "1" + LegacyColor.DARK_RED + " ]",
                        getPlayersNonLeft(), 2f).run();

                Runnable th = this;

                new BukkitRunnable() {
                    public void run() {
                        if (finished) return;

                        findNewSchem();
                        pastePicture();

                        exc = getExcByDiff();

                        for (ColorbattlePlayer p : players) {
                            Player pl = p.player;
                            pl.getInventory().setItem(4, new ItemStack(exc));
                            pl.playSound(pl.getLocation(), Sound.BLOCK_WOODEN_PRESSURE_PLATE_CLICK_OFF, 10, 1.75f);
                        }

                        long s = getTimeByDiff();
                        picture_task = scheduler.runTaskLater(colorBattleMinigame.plugin, th, s);

                        scheduler.runTaskLater(colorBattleMinigame.plugin, new CounterRunnable(colorBattleMinigame,
                                LegacyColor.GOLD + "[ " + LegacyColor.YELLOW + LegacyColor.BOLD + "2" + LegacyColor.GOLD + " ]",
                                getPlayersNonLeft(), 1.5f), s / 3 * 2);
                        scheduler.runTaskLater(colorBattleMinigame.plugin, new CounterRunnable(colorBattleMinigame,
                                LegacyColor.DARK_GREEN + "[ " + LegacyColor.GREEN + LegacyColor.BOLD + "3" + LegacyColor.DARK_GREEN + " ]",
                                getPlayersNonLeft(), 1f), s / 3);
                    }
                }.runTaskLater(colorBattleMinigame.plugin, 20 * 3);
            }
        };

        long s = getTimeByDiff();
        picture_task = scheduler.runTaskLater(colorBattleMinigame.plugin, pt, s);
        scheduler.runTaskLater(colorBattleMinigame.plugin, new CounterRunnable(colorBattleMinigame,
                LegacyColor.GOLD + "[ " + LegacyColor.YELLOW + LegacyColor.BOLD + "2" + LegacyColor.GOLD + " ]",
                getPlayersNonLeft(), 1.5f), s / 3 * 2);
        scheduler.runTaskLater(colorBattleMinigame.plugin, new CounterRunnable(colorBattleMinigame,
                LegacyColor.DARK_GREEN + "[ " + LegacyColor.GREEN + LegacyColor.BOLD + "3" + LegacyColor.DARK_GREEN + " ]",
                getPlayersNonLeft(), 1f), s / 3);
    }

    public void death(Player pl) {
        pl.setGameMode(GameMode.SPECTATOR);
        pl.getInventory().clear();
        MainPlugin.me.menu.setMenu(pl);
        kill(pl);
        lookup();
        for (ColorbattlePlayer p : getPlayersNonLeft())
            MainPlugin.me.scoreboard.update(p.player);
    }

    public void lookup() {
        int live = 0;
        Player lp = null;
        for (ColorbattlePlayer i : players) {
            if (!i.dead && !i.left) {
                live++;
                lp = i.player;
            }
        }

        if (live < 2 && !isFinished()) {
            finish();
            if (live == 1) {
                for (ColorbattlePlayer i : players)
                    if (!i.dead && !i.left) lp = i.player;

                MainPlugin.me.points.plusRank(lp, PointsType.COLORBATTLE, 1);
                MainPlugin.me.points.plusPoints(lp, PointsType.COLORBATTLE, 5);
                MainPlugin.me.quests.progressQuest(lp.getName(), "wins_colorbattle");
                lp.setAllowFlight(true);

                List<ColorbattlePlayer> raw_top = new ArrayList<>(players);
                int ldp = -1;
                for (ColorbattlePlayer pl : players)
                    if (pl.death_place > ldp)
                        ldp = pl.death_place;
                ldp++;
                for (ColorbattlePlayer r : raw_top)
                    if (r.death_place == -1)
                        r.death_place = ldp;
                raw_top.sort(Comparator.comparingInt(s -> s.death_place));
                Collections.reverse(raw_top);
                raw_top = raw_top.subList(0, Math.min(raw_top.size(), 3));
                List<String> top_names = new ArrayList<>();
                for (ColorbattlePlayer p : raw_top)
                    top_names.add(p.player.getName());

                for (ColorbattlePlayer i : players) {
                    if (!i.left) {
                        i.player.sendTitle(LegacyColor.GREEN + "Конец игры!",
                                LegacyColor.YELLOW + lp.getName() + LegacyColor.GOLD + " выиграл(а)", 5, 15 * 30 - 10, 5);
                        PlayAgainCommand.sendFinishMessage(i.player, null, lp.getName(), top_names, null, "colotbattle");
                    }
                }
            } else if (live == 0) {
                for (ColorbattlePlayer i : players) {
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
            if (picture_task != null) picture_task.cancel();

            new BukkitRunnable() {
                @Override
                public void run() {
                    if (!players.isEmpty()) {
                        List<ColorbattlePlayer> psc = new ArrayList(getPlayersNonLeft());
                        for (ColorbattlePlayer i : psc) quit(i.player, true);
                    }
                    delete();
                }
            }.runTaskLater(colorBattleMinigame.plugin, 5 * 30);
        }
    }

    private void kill(Player p) {
        int ldp = -1;
        for (ColorbattlePlayer pl : players)
            if (pl.death_place > ldp)
                ldp = pl.death_place;
        for (ColorbattlePlayer pl : players) {
            if (pl.uuid.equals(p.getUniqueId())) {
                pl.dead = true;
                pl.death_place = ldp + 1;
            }
        }
        PlayAgainCommand.sendDeathMessage(p, null, "colorbattle");
    }

    public void respawn(Player p) {
        if (!started) {
            p.getInventory().clear();
            Location l = p.getLocation();
            Vector r = prop.spawn.getRand();
            l.setX(r.getBlockX() + 0.5);
            l.setY(r.getBlockY());
            l.setZ(r.getBlockZ() + 0.5);
            p.teleport(l);
            MainPlugin.me.menu.setMenu(p);
            p.setGameMode(GameMode.ADVENTURE);
            p.setHealth(20);
            p.setFoodLevel(20);
        }
    }

    @Override
    public boolean joinPlayer(Player p) {
        if (canJoin(p)) {
            Process.sendJoinMessage(this, ColorbattleMinigame.max_players, p);

            MainPlugin.me.saves.setLast(p);
            p.getInventory().clear();
            p.teleport(prop.spawn.getRand().toLocation(world).add(0.5, 0, 0.5));
            MainPlugin.me.menu.setMenu(p);
            p.setGameMode(GameMode.ADVENTURE);
            p.setHealth(20);
            p.setFoodLevel(20);

            rsp.addPlayer(p);
            players.add(new ColorbattlePlayer(p.getUniqueId()));

            for (ColorbattlePlayer pl : getPlayersNonLeft())
                MainPlugin.me.scoreboard.update(pl.player);

            if (players.size() == ColorbattleMinigame.max_players) start();
            else if (players.size() == 2) {
                wait_time = 60000;
                create_time = System.currentTimeMillis();
            } else if (players.size() == ColorbattleMinigame.norm_players) {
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
            for (ColorbattlePlayer pl : players)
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
        if (tp && p.isOnline()) MainPlugin.me.worlds.teleport(p, "colorbattle_hub");
        if (finished) p.resetTitle();

        if (!left) {
            for (ColorbattlePlayer pl : getPlayersNonLeft()) {
                MainPlugin.me.scoreboard.update(pl.player);
                Process.sendQuitMessage(this, ColorbattleMinigame.max_players, p);
            }
        }

        if (getPlayersNonLeft().isEmpty()) delete();
        else if (started) lookup();
        else if (players.size() == 1) wait_time = -1;
        else if (players.size() == ColorbattleMinigame.norm_players - 1) wait_time += 20000;
    }

    @Override
    public void delete() {
        rsp.setPlaying(false);
        waiter.cancel();
        colorBattleMinigame.processes.remove(this);
        temp_world.delete();
    }

    public boolean canJoin(Player p) {
        return !started && getPlayersNonLeft().size() < ColorbattleMinigame.max_players && !finished;
    }

    public World getWorld() {
        return world;
    }

    public List<ColorbattlePlayer> getPlayersNonLeft() {
        return getPlayers(true, false);
    }

    public List<ColorbattlePlayer> getPlayersAlive() {
        return getPlayers(true, true);
    }

    @Override
    public void quitPlayer(Player player) {
        quit(player,true);
    }

    @Override
    public void killPlayer(Player player) {
        death(player);
    }

    @Override
    public ColorbattlePlayer getPlayer(Player p) {
        return getPlayer(p.getUniqueId());
    }

    public ColorbattlePlayer getPlayer(UUID id) {
        for (ColorbattlePlayer pl : players)
            if (pl.uuid.equals(id)) return pl;
        return null;
    }

    @Override
    public List<ColorbattlePlayer> getPlayers() {
        return players;
    }

    @Override
    public List<ColorbattlePlayer> getPlayers(boolean not_left, boolean not_dead) {
        List<ColorbattlePlayer> p = new ArrayList<>();
        for (ColorbattlePlayer pl : players) {
            if ((not_left && pl.isLeft()) ||
                (not_dead && pl.isDead()))
                continue;
            p.add(pl);
        }
        return p;
    }

    public boolean isFinished() {
        return finished;
    }

    public boolean isStarted() {
        return started;
    }
}
