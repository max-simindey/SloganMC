package ru.themixray.mainplugin.minigames.bedwars;

import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.commands.PlayAgainCommand;
import ru.themixray.mainplugin.minigames.abc.Process;
import ru.themixray.mainplugin.minigames.abc.TempWorld;
import ru.themixray.mainplugin.minigames.abc.points.PointsType;
import ru.themixray.mainplugin.minigames.abc.MinigamesTable;
import ru.themixray.mainplugin.util.SomeUtil;
import ru.themixray.mainplugin.util.LegacyColor;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

import static ru.themixray.mainplugin.util.SomeUtil.randint;

public class BedwarsProcess implements Process {
    private final BedwarsMinigame minigame;

    public BukkitRunnable waiter;

    public List<BedwarsTeam> teams;
    public List<BedwarsDropper> droppers;

    public long create_time;
    public int wait_time;

    public boolean timer_started = false;
    public boolean started = false;
    public boolean finished = false;

    public BedwarsWorld prop;

    public TempWorld temp_choice_world;
    public TempWorld temp_game_world;

    public World choice_world;
    public World game_world;

    public BedwarsProcess(BedwarsMinigame bedWarsMinigame, BedwarsWorld p) {
        minigame = bedWarsMinigame;

        prop = p;

        temp_choice_world = TempWorld.copyWorld(bedWarsMinigame.choice.original,"bedwars_hub");
        choice_world = temp_choice_world.getWorld();

        temp_game_world = null;
        game_world = null;

        droppers = new ArrayList<>();

        teams = new ArrayList<>();
        teams.add(new BedwarsTeam(prop.teams.get(0)));
        teams.add(new BedwarsTeam(prop.teams.get(1)));
        teams.add(new BedwarsTeam(prop.teams.get(2)));
        teams.add(new BedwarsTeam(prop.teams.get(3)));

        create_time = System.currentTimeMillis();
        wait_time = 120000;

        waiter = new BukkitRunnable() {
            public void run() {
                long millis = System.currentTimeMillis();

                int ct = 0;
                for (BedwarsTeam e : teams)
                    if (e.players.size() != 0) ct++;
                if (ct < 2) wait_time = -1;
                else if (wait_time == -1) {
                    wait_time = 120000;
                    create_time = System.currentTimeMillis();
                }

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
                    }
                    if (started) {
                        cancel();
                        return;
                    }
                    for (BedwarsPlayer p : getPlayersNonLeft())
                        SomeUtil.sendActionBar(p.player, t);
                } else {
                    for (BedwarsPlayer p : getPlayersNonLeft())
                        if (!p.left) SomeUtil.sendActionBar(p.player, LegacyColor.GOLD + "Ждем игроков...");
                }
            }
        };
        waiter.runTaskTimer(bedWarsMinigame.plugin, 20, 20);
    }

    public void start() {
        if (timer_started) return;
        timer_started = true;

        new BukkitRunnable() {
            public int times = 3;

            public void run() {
                for (BedwarsPlayer p : getPlayersNonLeft()) {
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

        temp_game_world = TempWorld.copyWorld(prop.original,"bedwars_hub");
        game_world = temp_game_world.getWorld();
        game_world.setGameRule(GameRule.DO_IMMEDIATE_RESPAWN, true);

        for (int i = 0; i < prop.teams.size(); i++) {
            BedwarsIsland v = prop.teams.get(i);
            minigame.generateLeftVillager(v.left_trader.toLocation(game_world).add(0.5, 0, 0.5), i);
            minigame.generateRightVillager(v.right_trader.toLocation(game_world).add(0.5, 0, 0.5), i);
        }

        for (Vector v : prop.iron)
            droppers.add(new BedwarsDropper(minigame,
                    v.toLocation(game_world),
                    new ItemStack(Material.IRON_INGOT, 1),
                    180));
        for (Vector v : prop.gold)
            droppers.add(new BedwarsDropper(minigame,
                    v.toLocation(game_world),
                    new ItemStack(Material.GOLD_INGOT, 1),
                    300));
        for (Vector v : prop.emerald)
            droppers.add(new BedwarsDropper(minigame,
                    v.toLocation(game_world),
                    new ItemStack(Material.EMERALD, 1),
                    1200));
        for (BedwarsDropper d : droppers) d.start();

        int ti = 0;
        List<String> wc = List.of(
                LegacyColor.RED, LegacyColor.YELLOW,
                LegacyColor.GREEN, LegacyColor.BLUE);

        for (BedwarsTeam t : teams) {
            for (BedwarsPlayer p : t.players) {
                p.player.teleport(t.island.spawn.toLocation(game_world));
                p.player.removePotionEffect(PotionEffectType.SATURATION);
                p.player.setGameMode(GameMode.SURVIVAL);
                p.player.teleport(SomeUtil.lookAt(p.player.getLocation(), new Location(p.player.getWorld(), 0.5, p.player.getEyeLocation().getY(), 0.5)));
                minigame.kitManager.setKit(p.player, MinigamesTable.getBedwarsSelectedKit((int) MainPlugin.me.player.getPlayer(p.player).getID()));
                MainPlugin.me.roles.setTempPrefix(p.player, wc.get(ti) + "■ ");
            }
            if (t.players.size() == 0) t.dead = true;
            ti++;
        }

        temp_choice_world.delete();
        choice_world = null;

        waiter.cancel();

        for (BedwarsPlayer p : getPlayersNonLeft())
            if (!p.left) p.player.playSound(p.player.getLocation(),
                    Sound.EVENT_RAID_HORN, 20, 1);

        easy_lookup();
    }

    public void finish() {
        if (!finished) {
            finished = true;
            new BukkitRunnable() {
                @Override
                public void run() {
                    if (!getPlayersNonLeft().isEmpty())
                        for (BedwarsPlayer i : new ArrayList<>(getPlayersNonLeft()))
                            quit(i.player, true);
                    delete();
                }
            }.runTaskLater(minigame.plugin, 10 * 20);
        }
    }

    @Override
    public void killPlayer(Player p) {
        for (BedwarsTeam t : teams) {
            for (BedwarsPlayer pl : t.players) {
                if (pl.uuid.equals(p.getUniqueId())) {
                    if (!t.have_bed) {
                        t.killPlayer(pl.uuid);
                        pl.player.getInventory().clear();
                        pl.player.setGameMode(GameMode.SPECTATOR);
                        ((MainPlugin) minigame.plugin).menu.setMenu(pl.player);
                    } else {
                        if (pl.player.getGameMode() != GameMode.SPECTATOR) {
                            pl.player.getInventory().clear();
                            pl.player.setGameMode(GameMode.SPECTATOR);
                            pl.player.teleport(new Vector(0, 128, 0).toLocation(game_world));
                            new BukkitRunnable() {
                                public int time = 5;

                                @Override
                                public void run() {
                                    if (finished) {
                                        cancel();
                                        return;
                                    }
                                    if (time <= -1) {
                                        p.setGameMode(GameMode.SURVIVAL);
                                        p.teleport(t.island.spawn.toLocation(game_world));
                                        p.teleport(SomeUtil.lookAt(p.getLocation(),
                                                new Location(p.getWorld(), 0.5, p.getEyeLocation().getY(), 0.5)));
                                        minigame.kitManager.setKit(p, MinigamesTable.getBedwarsSelectedKit((int) MainPlugin.me.player.getPlayer(p).getID()));
                                        cancel();
                                        return;
                                    }
                                    p.sendTitle(LegacyColor.RED + "Вы умерли!", LegacyColor.GOLD + "Осталось " + time + " секунд", 10, 0, 10);
                                    time--;
                                }
                            }.runTaskTimer(minigame.plugin, 0, 20);
                        }
                    }
                    break;
                }
            }
        }

        lookup();

        for (BedwarsPlayer pl : getPlayers())
            MainPlugin.me.scoreboard.update(pl.player);
    }

    @Override
    public boolean joinPlayer(Player p) {
        if (!started && !finished && getPlayers().size() < BedwarsMinigame.maxPlayers) {
            for (BedwarsTeam t : teams) {
                for (BedwarsPlayer pl : t.players) {
                    if (pl.uuid.equals(p.getUniqueId())) {
                        return true;
                    }
                }
            }

            Process.sendJoinMessage(this, BedwarsMinigame.maxPlayers, p);

            MainPlugin.me.saves.setLast(p);
            p.addPotionEffect(new PotionEffect(PotionEffectType.SATURATION,
                    1000000, 255, false, false, false));
            p.teleport(minigame.choice.spawn.toLocation(choice_world));
            p.getEnderChest().clear();
            p.getInventory().clear();
            MainPlugin.me.menu.setMenu(p);
            p.setGameMode(GameMode.ADVENTURE);
            teams.get(randint(BedwarsMinigame.RED_TEAM, BedwarsMinigame.BLUE_TEAM)).addPlayer(p);
            for (BedwarsPlayer pl : getPlayers())
                ((MainPlugin) minigame.plugin).scoreboard.update(pl.player);
            if (getPlayers().size() == BedwarsMinigame.maxPlayers) start();
            else if (getPlayers().size() == BedwarsMinigame.normPlayers) {
                wait_time -= 20000;
                if (wait_time < 0) start();
            }
            return true;
        }
        return false;
    }

    @Override
    public void quitPlayer(Player player) {
        quit(player,true);
    }

    public void quit(Player p, boolean tp) {
        boolean left = started && getPlayer(p.getUniqueId()).left;

        p.removePotionEffect(PotionEffectType.SATURATION);
        p.setGameMode(GameMode.SURVIVAL);
        p.setAllowFlight(false);
        p.setHealth(20);
        p.getInventory().clear();
        ((MainPlugin) minigame.plugin).menu.setMenu(p);
        p.setExp(0);
        if (tp) MainPlugin.me.worlds.teleport(p, "bedwars_hub");
        p.removePotionEffect(PotionEffectType.SATURATION);
        if (started) {
            MainPlugin.me.teams.removeTeam(p);
            MainPlugin.me.roles.setTempPrefix(p, null);
        } else if (getPlayers().size() == BedwarsMinigame.normPlayers) wait_time += 20000;
        if (finished) p.resetTitle();
        else if (!left) {
            Process.sendQuitMessage(this, BedwarsMinigame.maxPlayers, p);
        }

        for (BedwarsTeam t : teams) {
            for (BedwarsPlayer pl : new ArrayList<>(t.players)) {
                if (pl.uuid.equals(p.getUniqueId())) {
                    if (started) t.leavePlayer(p);
                    t.removePlayer(p);
                    break;
                }
            }
        }
        if (getPlayersNonLeft().isEmpty()) delete();
        else lookup();
    }

    public void easy_lookup() {
        for (BedwarsTeam team : teams) {
            int count = 0;
            for (BedwarsPlayer pl : team.players)
                if (pl.dead || pl.left) count++;
            if (count == team.players.size() && !team.dead) {
                team.dead = true;
                for (BedwarsPlayer pl : team.players) {
                    PlayAgainCommand.sendDeathMessage(pl.player, pl.kills, "bedwars");
                }
            }
        }

        for (BedwarsPlayer pl : getPlayers())
            ((MainPlugin) minigame.plugin).scoreboard.update(pl.player);
    }

    public void lookup() {
        if (started) {
            easy_lookup();

            if (!finished) {
                int lt = 4;
                for (BedwarsTeam t : teams)
                    if (t.dead) lt--;
                if (lt == 1) {
                    int ni = 0;
                    int k = 0;
                    for (BedwarsTeam t : teams) {
                        if (!t.dead) {
                            ni = k;
                            break;
                        }
                        k++;
                    }

                    String w = LegacyColor.GRAY + "Эмчоные";
                    if (ni == 0) w = LegacyColor.RED + "Красные";
                    if (ni == 1) w = LegacyColor.YELLOW + "Желтые";
                    if (ni == 2) w = LegacyColor.GREEN + "Зеленые";
                    if (ni == 3) w = LegacyColor.BLUE + "Синие";

                    for (BedwarsTeam t : teams) {
                        for (BedwarsPlayer p : t.players) {
                            if (!p.left) {
                                p.player.sendTitle(LegacyColor.GREEN + "Конец игры!",
                                        LegacyColor.GOLD + "Команда " + w + LegacyColor.GOLD +
                                                " выиграла", 5, 10 * 20 - 10, 5);
                                PlayAgainCommand.sendFinishMessage(p.player, p.kills, "Команда " + w, "bedwars");
                            }
                            if (!t.dead) {
                                MainPlugin.me.points.plusPoints(p.player, PointsType.BEDWARS, 5);
                                MainPlugin.me.points.plusRank(p.player, PointsType.BEDWARS, 1);
                                MainPlugin.me.quests.progressQuest(p.player.getName(), "wins_bedwars");
                                p.player.setAllowFlight(true);
                            }
                        }
                    }

                    finish();
                }
            }
        }
    }

    public void delete() {
        for (BedwarsDropper d : droppers) d.stop();
        waiter.cancel();

        temp_choice_world.delete();
        if (started) temp_game_world.delete();

        minigame.processes.remove(this);
    }

    public List<BedwarsPlayer> getPlayers() {
        return getPlayers(false, false);
    }

    @Override
    public List<BedwarsPlayer> getPlayers(boolean not_left, boolean not_dead) {
        List<BedwarsPlayer> p = new ArrayList<>();
        for (BedwarsTeam t : teams) {
            for (BedwarsPlayer pl : t.players) {
                if ((not_left && pl.isLeft()) ||
                    (not_dead && pl.isDead()))
                    continue;
                p.add(pl);
            }
        }
        return p;
    }

    public List<BedwarsPlayer> getPlayersNonLeft() {
        return getPlayers(true, false);
    }

    @Override
    public boolean isFinished() {
        return finished;
    }

    @Override
    public boolean isStarted() {
        return started;
    }

    public BedwarsPlayer getPlayer(Player p) {
        return getPlayer(p.getUniqueId());
    }

    public BedwarsPlayer getPlayer(UUID id) {
        for (BedwarsPlayer pl : getPlayers())
            if (pl.uuid.equals(id)) return pl;
        return null;
    }

    public BedwarsTeam getTeam(Player p) {
        return getTeam(p.getUniqueId());
    }

    public BedwarsTeam getTeam(UUID id) {
        for (BedwarsTeam t : teams)
            for (BedwarsPlayer pl : t.players)
                if (pl.uuid.equals(id)) return t;
        return null;
    }

    public UUID getWorldUUID() {
        return choice_world != null ? choice_world.getUID() : (game_world != null ? game_world.getUID() : null);
    }
}
