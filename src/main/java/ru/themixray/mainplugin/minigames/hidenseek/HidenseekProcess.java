package ru.themixray.mainplugin.minigames.hidenseek;

import com.google.common.collect.Sets;
import com.sk89q.worldedit.EditSession;
import com.sk89q.worldedit.WorldEdit;
import com.sk89q.worldedit.WorldEditException;
import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldedit.function.operation.Operations;
import com.sk89q.worldedit.math.BlockVector3;
import com.sk89q.worldedit.regions.CuboidRegion;
import com.sk89q.worldedit.world.block.BlockTypes;
import com.xxmicloxx.NoteBlockAPI.model.FadeType;
import com.xxmicloxx.NoteBlockAPI.model.Playlist;
import com.xxmicloxx.NoteBlockAPI.model.RepeatMode;
import com.xxmicloxx.NoteBlockAPI.model.SoundCategory;
import com.xxmicloxx.NoteBlockAPI.songplayer.Fade;
import com.xxmicloxx.NoteBlockAPI.songplayer.RadioSongPlayer;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.Openable;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.scoreboard.Team;
import org.bukkit.util.Vector;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.commands.PlayAgainCommand;
import ru.themixray.mainplugin.minigames.abc.Process;
import ru.themixray.mainplugin.minigames.abc.TempWorld;
import ru.themixray.mainplugin.minigames.abc.points.PointsType;
import ru.themixray.mainplugin.util.SomeUtil;
import ru.themixray.mainplugin.util.LegacyColor;

import java.text.SimpleDateFormat;
import java.util.*;

import static ru.themixray.mainplugin.util.SomeUtil.randint;

public class HidenseekProcess implements Process {
    private final HidenseekMinigame hideNSeekMinigame;

    public HidenseekWorld prop;

    public TempWorld temp_world;
    public World world;

    public List<HidenseekPlayer> players;

    public boolean timer_started = false;
    public boolean started;
    public boolean finished;

    public int wait_time;
    public long create_time;
    public long seek_time;
    public long game_time;

    public BukkitTask seek_waiter;
    public BukkitTask waiter;
    public BukkitTask game_waiter;

    public RadioSongPlayer rsp;

    public boolean seek_started;
    public boolean end_unattached;
    public boolean can_use_glowing;

    public HidenseekProcess(HidenseekMinigame hideNSeekMinigame, HidenseekWorld properties) {
        this.hideNSeekMinigame = hideNSeekMinigame;

        create_time = System.currentTimeMillis();
        wait_time = -1;

        end_unattached = false;
        seek_started = false;
        can_use_glowing = false;

        finished = false;
        started = false;

        prop = properties;

        temp_world = TempWorld.copyWorld(prop.original,"hidenseek_hub");
        world = temp_world.getWorld();

        world.setGameRule(GameRule.DO_IMMEDIATE_RESPAWN, true);
        world.setGameRule(GameRule.REDUCED_DEBUG_INFO, true);

        players = new ArrayList<>();

        for (Map.Entry<Vector, BlockData> e : prop.blocks_change.entrySet())
            if (randint(0, 5) == 0) e.getKey().toLocation(world).getBlock().setBlockData(e.getValue());

        rsp = new RadioSongPlayer(new Playlist(hideNSeekMinigame.songs), SoundCategory.RECORDS);
        rsp.setRepeatMode(RepeatMode.ALL);
        rsp.setPlaying(true);

        waiter = new BukkitRunnable() {
            private long millis;

            @Override
            public void run() {
                if (players.size() < prop.minPlayers) return;
                millis = System.currentTimeMillis();

                if (wait_time != -1) {
                    long m = wait_time - (millis - create_time);
                    String t = "";
                    if (m > 60000) {
                        t = LegacyColor.RED + "Осталось: " +
                                LegacyColor.BOLD + new SimpleDateFormat("mm").format(new Date(m)) + LegacyColor.RED + "мин " +
                                LegacyColor.BOLD + new SimpleDateFormat("ss").format(new Date(m)) + LegacyColor.RED + "сек ";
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
                    for (HidenseekPlayer p : players)
                        if (!p.left) SomeUtil.sendActionBar(p.player, t);
                } else {
                    for (HidenseekPlayer p : players)
                        if (!p.left) SomeUtil.sendActionBar(p.player, LegacyColor.GOLD + "Ждем игроков...");
                }
            }
        }.runTaskTimer(hideNSeekMinigame.plugin, 20, 20);
    }

    public void start() {
        if (timer_started) return;
        timer_started = true;

        new BukkitRunnable() {
            public int times = 3;

            public void run() {
                for (HidenseekPlayer p : getPlayers()) {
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
        for (HidenseekPlayer p : getPlayersNonLeft())
            if (!p.left) p.player.playSound(p.player.getLocation(),
                    Sound.EVENT_RAID_HORN, 20, 1);
        int l = (int) ((double) players.size() * (((double) prop.seekersPercent) / 100));
        if (l < 1) l = 1;
        while (getSeekersNonLeft().size() < l) {
            HidenseekPlayer p = players.get(randint(0, players.size() - 1));
            p.seeker = true;
        }
        for (HidenseekPlayer p : players) {
            Player pl = p.player;
            pl.setGameMode(GameMode.SURVIVAL);
            MainPlugin.me.scoreboard.update(pl);
            MainPlugin.me.teams.createTeam(pl, "collide", (Team t) -> {
                t.setOption(Team.Option.COLLISION_RULE, Team.OptionStatus.NEVER);
            });

            if (!p.seeker) {
                MainPlugin.me.roles.setTempPrefix(p.player, LegacyColor.GOLD + "■ ");
                p.hiding = new HidingPlayerInfo(hideNSeekMinigame, p);
                p.hiding.spawnEntity(p.player.getLocation());
                p.player.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY,
                        18600, 0, false, false, false));
            } else {
                MainPlugin.me.roles.setTempPrefix(p.player, LegacyColor.DARK_AQUA + "\uD83D\uDDE1 ");
                p.player.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS,
                        300, 0, false, false, false));
            }
        }

        if (prop.door_type.equals("iron_door")) {
            Block door = prop.door.get(0).toLocation(world).clone().getBlock();
            BlockState state = door.getState();
            Openable data = (Openable) state.getBlockData();
            data.setOpen(true);
            state.setBlockData(data);
            state.update();
        } else if (prop.door_type.equals("barrier")) {
            Vector v1 = prop.door.get(0);
            Vector v2 = prop.door.get(1);

            BlockVector3 min_v = BlockVector3.at(
                    (v1.getX() < v2.getX()) ? v1.getBlockX() : v2.getBlockX(),
                    (v1.getY() < v2.getY()) ? v1.getBlockY() : v2.getBlockY(),
                    (v1.getZ() < v2.getZ()) ? v1.getBlockZ() : v2.getBlockZ());
            BlockVector3 max_v = BlockVector3.at(
                    (v1.getX() > v2.getX()) ? v1.getBlockX() : v2.getBlockX(),
                    (v1.getY() > v2.getY()) ? v1.getBlockY() : v2.getBlockY(),
                    (v1.getZ() > v2.getZ()) ? v1.getBlockZ() : v2.getBlockZ());

            System.out.println(min_v);
            System.out.println(max_v);

            com.sk89q.worldedit.world.World w = BukkitAdapter.adapt(world);
            try (EditSession editSession = WorldEdit.getInstance().newEditSession(w)) {
                editSession.replaceBlocks(
                        new CuboidRegion(min_v, max_v),
                        Sets.newHashSet(BlockTypes.BARRIER
                                .getDefaultState().toBaseBlock()),
                        BlockTypes.AIR.getDefaultState());
                Operations.complete(editSession.commit());
            } catch (WorldEditException e) {
                e.printStackTrace();
            }
        }

        seek_started = false;
        seek_time = System.currentTimeMillis();
        seek_waiter = new BukkitRunnable() {
            private long millis;

            @Override
            public void run() {
                millis = System.currentTimeMillis();
                long m = 15000 - (millis - seek_time);
                String t = "";
                if (m > 60000) {
                    t = LegacyColor.YELLOW + "Осталось: " +
                            LegacyColor.BOLD + new SimpleDateFormat("mm").format(new Date(m)) + LegacyColor.YELLOW + "мин " +
                            LegacyColor.BOLD + new SimpleDateFormat("ss").format(new Date(m)) + LegacyColor.YELLOW + "сек";
                } else {
                    t = LegacyColor.YELLOW + "Осталось: " +
                            LegacyColor.BOLD + new SimpleDateFormat("ss").format(new Date(m)) + LegacyColor.YELLOW + "сек";
                }
                if (millis - seek_time > 15000) {
                    if (!seek_started) start_game_time();
                    cancel();
                    return;
                }
                if (seek_started) {
                    cancel();
                    return;
                }
                for (HidenseekPlayer p : getPlayersNonLeft())
                    SomeUtil.sendActionBar(p.player, LegacyColor.YELLOW + t);
            }
        }.runTaskTimer(hideNSeekMinigame.plugin, 20, 20);
    }

    public void start_game_time() {
        seek_started = true;
        for (HidenseekPlayer p : getHidingNonLeft()) {
            hideNSeekMinigame.setSpeed(p.player.getInventory(), p.player);
            SomeUtil.giveItem(p.player,
                    new ItemStack(Material.FIREWORK_ROCKET, 16));
        }
        for (HidenseekPlayer p : getSeekersNonLeft()) {
            hideNSeekMinigame.setSpeed(p.player.getInventory(), p.player);
            hideNSeekMinigame.setGlowing(p.player.getInventory(), p.player);
            SomeUtil.giveItem(p.player,
                    new ItemStack(Material.IRON_SWORD),
                    new ItemStack(Material.SPYGLASS));
        }
        game_time = System.currentTimeMillis();
        game_waiter = new BukkitRunnable() {
            private long millis;

            @Override
            public void run() {
                millis = System.currentTimeMillis();
                long m = 600000 - (millis - game_time);
                String t = "";
                if (m > 60000) {
                    t = LegacyColor.RED + "Осталось: " +
                            LegacyColor.BOLD + new SimpleDateFormat("mm").format(new Date(m)) + LegacyColor.RED + "мин " +
                            LegacyColor.BOLD + new SimpleDateFormat("ss").format(new Date(m)) + LegacyColor.RED + "сек";
                } else {
                    t = LegacyColor.RED + "Осталось: " +
                            LegacyColor.BOLD + new SimpleDateFormat("ss").format(new Date(m)) + LegacyColor.RED + "сек";
                }
                if (millis - game_time >= 600000) {
                    if (!finished) {
                        lookup(true);
                    }
                    cancel();
                    return;
                } else if (600000 - (millis - game_time) <= 120000 && !end_unattached) {
                    for (HidenseekPlayer p : getHidingNonLeft())
                        if (p.hiding != null && p.hiding.can_attach)
                            p.hiding.can_attach = false;
                    end_unattached = true;
                    for (HidenseekPlayer p : getPlayersNonLeft())
                        SomeUtil.sendActionBar(p.player, LegacyColor.RED + "Теперь блоки не могут заново закреплятся!");
                } else if (600000 - (millis - game_time) <= 240000 && !can_use_glowing) {
                    can_use_glowing = true;
                    for (HidenseekPlayer p : getSeekersNonLeft())
                        hideNSeekMinigame.setGlowing(p.player.getInventory(), p.player);
                    for (HidenseekPlayer p : getPlayersNonLeft())
                        SomeUtil.sendActionBar(p.player, LegacyColor.RED + "Теперь хантеры могут включать свечение!");
                } else {
                    for (HidenseekPlayer p : getPlayersNonLeft())
                        SomeUtil.sendActionBar(p.player, LegacyColor.GREEN + t);
                }

                if (finished) cancel();
            }
        }.runTaskTimer(hideNSeekMinigame.plugin, 20, 20);

        for (HidenseekPlayer j : getPlayersNonLeft())
            MainPlugin.me.scoreboard.update(j.player);
    }

    @Override
    public void killPlayer(Player pl) {
        pl.getInventory().clear();
        for (HidenseekPlayer p : players) {
            if (p.uuid.equals(pl.getUniqueId())) {
                if (!p.seeker) {
                    p.hiding.remove();
                    p.hiding = null;
                    lookup(false, p);
                    MainPlugin.me.roles.setTempPrefix(p.player, LegacyColor.DARK_AQUA + "\uD83D\uDDE1 ");
                }
                p.seeker = true;
                break;
            }
        }
        MainPlugin.me.menu.setMenu(pl);
        for (HidenseekPlayer p : getPlayersNonLeft())
            MainPlugin.me.scoreboard.update(p.player);
    }

    public void lookup(boolean end) {
        lookup(end, null);
    }

    public void lookup(boolean end, HidenseekPlayer last_hider) {
        if (!getFinished()) {
            List<HidenseekPlayer> hiding = getHidingNonLeft();
            List<HidenseekPlayer> seekers = getSeekersNonLeft();

            int hl = 0;
            for (HidenseekPlayer p : hiding)
                if (!p.dead) hl++;
            int sl = 0;
            for (HidenseekPlayer p : seekers)
                if (!p.dead) sl++;

            if (((hl >= 2 && last_hider != null) || (hl >= 1 && last_hider == null)) && end) {
                for (HidenseekPlayer p : getPlayersNonLeft()) {
                    p.player.sendTitle(LegacyColor.GREEN + "Конец игры!",
                            LegacyColor.YELLOW + "Блоки" + LegacyColor.GOLD + " выиграли",
                            5, 5 * 30 - 10, 5);
                    if (p.seeker) PlayAgainCommand.sendFinishMessage(p.player, p.kills, "Блоки", "hidenseek");
                    else PlayAgainCommand.sendFinishMessage(p.player, null, "Блоки", "hidenseek");
                }
                for (HidenseekPlayer p : hiding) {
                    MainPlugin.me.quests.progressQuest(p.player.getName(), "wins_hidenseek");
                    MainPlugin.me.points.plusRank(p.player, PointsType.HIDENSEEK, 1);
                }
                finish();
            } else if (hl == 1 && last_hider != null) {
                for (HidenseekPlayer p : getPlayersNonLeft()) {
                    p.player.sendTitle(LegacyColor.GREEN + "Конец игры!",
                            LegacyColor.YELLOW + "Хантеры" + LegacyColor.GOLD + " выиграли",
                            5, 5 * 30 - 10, 5);
                    if (p.seeker) PlayAgainCommand.sendFinishMessage(p.player, p.kills, "Хантеры", "hidenseek");
                    else PlayAgainCommand.sendFinishMessage(p.player, null, "Хантеры", "hidenseek");
                }
                for (HidenseekPlayer p : seekers) {
                    MainPlugin.me.quests.progressQuest(p.player.getName(), "wins_hidenseek");
                    MainPlugin.me.points.plusRank(p.player, PointsType.HIDENSEEK, 1);
                    MainPlugin.me.points.plusPoints(p.player, PointsType.HIDENSEEK, 16);
                }
                finish();
            } else if (sl == 0) {
                finish();
            }
        }
    }

    public void finish() {
        if (!finished) {
            finished = true;
            new BukkitRunnable() {
                @Override
                public void run() {
                    delete();
                }
            }.runTaskLater(hideNSeekMinigame.plugin, 5 * 30);
        }
    }

    @Override
    public boolean joinPlayer(Player p) {
        if (canJoin(p)) {
            Process.sendJoinMessage(this, prop.maxPlayers, p);

            MainPlugin.me.saves.setLast(p);
            p.getInventory().clear();
            Location l = prop.pos.toLocation(world);
            l.setYaw(prop.yaw);
            p.teleport(l);
            MainPlugin.me.menu.setMenu(p);
            p.setGameMode(GameMode.ADVENTURE);
            p.setHealth(20);
            p.setFoodLevel(20);

            rsp.addPlayer(p);
            players.add(new HidenseekPlayer(p.getUniqueId()));

            for (HidenseekPlayer pl : getPlayersNonLeft())
                MainPlugin.me.scoreboard.update(pl.player);

            if (players.size() == prop.maxPlayers) start();
            else if (players.size() == 2) {
                wait_time = 120000;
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
            for (HidenseekPlayer pl : players)
                if (pl.uuid.equals(p.getUniqueId()))
                    pl.left = true;
        } else {
            for (int i = 0; i < players.size(); i++)
                if (players.get(i).uuid.equals(p.getUniqueId()))
                    players.remove(i);
        }

        if (!left) {
            Process.sendQuitMessage(this, prop.maxPlayers, p);
        }

        rsp.removePlayer(p.getUniqueId());
        p.setGameMode(GameMode.SURVIVAL);
        p.setAllowFlight(false);
        p.setHealth(20);
        p.getInventory().clear();
        MainPlugin.me.menu.setMenu(p);
        p.removePotionEffect(PotionEffectType.BLINDNESS);
        p.removePotionEffect(PotionEffectType.INVISIBILITY);
        p.setExp(0);
        if (tp && p.isOnline()) MainPlugin.me.worlds.teleport(p, "hidenseek_hub");
        if (started) {
            MainPlugin.me.teams.removeTeam(p);
            MainPlugin.me.roles.setTempPrefix(p, MainPlugin.me.points.getRankOnlySymbol(
                    MainPlugin.me.points.getRank(p, PointsType.HIDENSEEK)) + " ");
        }
        if (finished) p.resetTitle();

        for (HidenseekPlayer pl : getPlayersNonLeft())
            MainPlugin.me.scoreboard.update(pl.player);

        if (getPlayersNonLeft().size() == 0) delete();
        else if (started) lookup(false);
        else if (players.size() == 1) wait_time = -1;
        else if (players.size() == prop.normPlayers - 1) wait_time += 20000;
    }

    @Override
    public void delete() {
        if (!players.isEmpty()) {
            List<HidenseekPlayer> psc = new ArrayList(getPlayersNonLeft());
            for (HidenseekPlayer i : psc) quit(i.player, true);
        }
        rsp.setPlaying(false);
        waiter.cancel();
        if (seek_waiter != null)
            seek_waiter.cancel();
        if (game_waiter != null)
            game_waiter.cancel();
        hideNSeekMinigame.processes.remove(this);
        temp_world.delete();
    }

    public boolean canJoin(Player p) {
        return !started && getPlayersNonLeft().size() < prop.maxPlayers && !finished;
    }

    public World getWorld() {
        return world;
    }

    public List<HidenseekPlayer> getHiding() {
        List<HidenseekPlayer> l = new ArrayList<>();
        for (HidenseekPlayer pl : players)
            if (!pl.seeker) l.add(pl);
        return l;
    }

    public List<HidenseekPlayer> getHidingNonLeft() {
        List<HidenseekPlayer> l = new ArrayList<>();
        for (HidenseekPlayer pl : players)
            if (!pl.seeker && !pl.left) l.add(pl);
        return l;
    }

    public List<HidenseekPlayer> getSeekers() {
        List<HidenseekPlayer> l = new ArrayList<>();
        for (HidenseekPlayer pl : players)
            if (pl.seeker) l.add(pl);
        return l;
    }

    public List<HidenseekPlayer> getSeekersNonLeft() {
        List<HidenseekPlayer> l = new ArrayList<>();
        for (HidenseekPlayer pl : players)
            if (pl.seeker && !pl.left) l.add(pl);
        return l;
    }

    public List<HidenseekPlayer> getPlayersNonLeft() {
        List<HidenseekPlayer> l = new ArrayList<>();
        for (HidenseekPlayer pl : players)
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

    public HidenseekPlayer getPlayer(Player p) {
        return getPlayer(p.getUniqueId());
    }

    @Override
    public List<HidenseekPlayer> getPlayers() {
        return players;
    }

    @Override
    public List<HidenseekPlayer> getPlayers(boolean not_left, boolean not_dead) {
        List<HidenseekPlayer> p = new ArrayList<>();
        for (HidenseekPlayer pl : players) {
            if ((not_left && pl.isLeft()) ||
                (not_dead && pl.isDead()))
                continue;
            p.add(pl);
        }
        return p;
    }

    public HidenseekPlayer getPlayer(UUID id) {
        for (HidenseekPlayer pl : players)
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
