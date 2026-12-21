package ru.themixray.mainplugin.minigames.skywars;

import net.kyori.adventure.text.Component;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.BlockState;
import org.bukkit.block.Chest;
import org.bukkit.block.data.Directional;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.commands.PlayAgainCommand;
import ru.themixray.mainplugin.minigames.abc.MinigamesTable;
import ru.themixray.mainplugin.minigames.abc.Process;
import ru.themixray.mainplugin.minigames.abc.TempWorld;
import ru.themixray.mainplugin.minigames.abc.points.PointsType;
import ru.themixray.mainplugin.util.SomeUtil;
import ru.themixray.mainplugin.util.LegacyColor;

import java.text.SimpleDateFormat;
import java.util.*;

public class SkywarsProcess implements Process {
    private final SkywarsMinigame skyWarsMinigame;

    public SkywarsWorld prop;

    public TempWorld temp_world;
    public World world;

    public List<SkywarsPlayer> players;

    public long create_time;
    public int wait_time;

    public boolean timer_started = false;
    public boolean started;
    public boolean finished;

    public Map<UUID, Vector> islands;
    public Map<Vector, ArmorStand> chest_holograms;
    public List<Vector> chest_opened;

    public BukkitTask waiter;
    public BukkitTask chest_waiter;

    public SkywarsProcess(SkywarsMinigame skyWarsMinigame, SkywarsWorld properties) {
        this.skyWarsMinigame = skyWarsMinigame;
        create_time = System.currentTimeMillis();
        islands = new HashMap<>();
        chest_holograms = new HashMap<>();
        chest_opened = new ArrayList<>();
        finished = false;
        started = false;
        wait_time = -1;

        prop = properties;

        temp_world = TempWorld.copyWorld(prop.original,"skywars_hub");

        world = temp_world.getWorld();
        world.setGameRule(GameRule.DO_IMMEDIATE_RESPAWN, true);

        this.players = new ArrayList<>();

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
                    }
                    if (prop.maxPlayers < 2 || started) {
                        cancel();
                        return;
                    }
                    for (SkywarsPlayer p : players)
                        if (!p.left) SomeUtil.sendActionBar(p.player, t);
                } else {
                    for (SkywarsPlayer p : players)
                        if (!p.left) SomeUtil.sendActionBar(p.player, LegacyColor.GOLD + "Ждем игроков...");
                }
            }
        }.runTaskTimer(skyWarsMinigame.plugin, 20, 20);
    }

    public BlockFace getFaceConst(BlockFace face) {
        if (face.getModX() == 0 && face.getModY() == 0 && face.getModZ() == 0) return BlockFace.NORTH;
        return face;
    }

    public void containChests(boolean strike) {
        chest_opened.clear();

        for (Map.Entry<Vector, ArmorStand> ch_entry : chest_holograms.entrySet()) {
            ch_entry.getValue().customName(Component.text(LegacyColor.GREEN + LegacyColor.BOLD + "Сундук наполнен"));
        }

        for (SkywarsPlayer pl : getPlayersNonLeft()) {
            SomeUtil.sendActionBar(pl.player, LegacyColor.GOLD + "Сундуки обновились");
        }

        for (List<Vector> lc : prop.chests) {
            boolean boots_added = false;
            boolean leggings_added = false;
            boolean chestplate_added = false;
            boolean helmet_added = false;

            for (Vector c : lc) {
                BlockState bs = world.getBlockAt(c.toLocation(world)).getState();
                if (bs.getType().equals(Material.CHEST)) {
                    Chest b = (Chest) bs;
                    if (strike) world.strikeLightningEffect(c.toLocation(world));
                    Inventory inv = b.getBlockInventory();
                    for (ItemStack itemStack : skyWarsMinigame.randomInventory(inv, prop.items, 3, 6, 3)) {
                        if (List.of(Material.LEATHER_LEGGINGS,
                                Material.CHAINMAIL_LEGGINGS,
                                Material.DIAMOND_LEGGINGS,
                                Material.IRON_LEGGINGS,
                                Material.GOLDEN_LEGGINGS,
                                Material.NETHERITE_LEGGINGS).contains(itemStack.getType())) {
                            leggings_added = true;
                        } else if (List.of(Material.LEATHER_CHESTPLATE,
                                Material.CHAINMAIL_CHESTPLATE,
                                Material.DIAMOND_CHESTPLATE,
                                Material.IRON_CHESTPLATE,
                                Material.GOLDEN_CHESTPLATE,
                                Material.NETHERITE_CHESTPLATE).contains(itemStack.getType())) {
                            chestplate_added = true;
                        } else if (List.of(Material.LEATHER_BOOTS,
                                Material.CHAINMAIL_BOOTS,
                                Material.DIAMOND_BOOTS,
                                Material.IRON_BOOTS,
                                Material.GOLDEN_BOOTS,
                                Material.NETHERITE_BOOTS).contains(itemStack.getType())) {
                            boots_added = true;
                        } else if (List.of(Material.LEATHER_HELMET,
                                Material.CHAINMAIL_HELMET,
                                Material.DIAMOND_HELMET,
                                Material.IRON_HELMET,
                                Material.GOLDEN_HELMET,
                                Material.NETHERITE_HELMET).contains(itemStack.getType())) {
                            helmet_added = true;
                        }
                    }
                }
            }

            while (!leggings_added || !chestplate_added || !helmet_added || !boots_added) {
                for (Vector c : lc) {
                    BlockState bs = world.getBlockAt(c.toLocation(world)).getState();

                    if (bs.getType().equals(Material.CHEST)) {
                        Chest b = (Chest) bs;
                        if (strike) world.strikeLightningEffect(c.toLocation(world));
                        Inventory inv = b.getBlockInventory();

                        if (!leggings_added) {
                            inv.addItem(SomeUtil.randelem(
                                prop.items.stream().filter((o) -> List.of(
                                        Material.LEATHER_LEGGINGS,
                                        Material.CHAINMAIL_LEGGINGS,
                                        Material.DIAMOND_LEGGINGS,
                                        Material.IRON_LEGGINGS,
                                        Material.GOLDEN_LEGGINGS,
                                        Material.NETHERITE_LEGGINGS).contains(
                                    o.getItem().getType())).toList()).getItem());
                            leggings_added = true;
                        } else if (!chestplate_added) {
                            inv.addItem(SomeUtil.randelem(
                                    prop.items.stream().filter((o) -> List.of(
                                            Material.LEATHER_CHESTPLATE,
                                            Material.CHAINMAIL_CHESTPLATE,
                                            Material.DIAMOND_CHESTPLATE,
                                            Material.IRON_CHESTPLATE,
                                            Material.GOLDEN_CHESTPLATE,
                                            Material.NETHERITE_CHESTPLATE).contains(
                                            o.getItem().getType())).toList()).getItem());
                            chestplate_added = true;
                        } else if (!helmet_added) {
                            inv.addItem(SomeUtil.randelem(
                                    prop.items.stream().filter((o) -> List.of(
                                            Material.LEATHER_HELMET,
                                            Material.CHAINMAIL_HELMET,
                                            Material.DIAMOND_HELMET,
                                            Material.IRON_HELMET,
                                            Material.GOLDEN_HELMET,
                                            Material.NETHERITE_HELMET).contains(
                                            o.getItem().getType())).toList()).getItem());
                            helmet_added = true;
                        } else if (!boots_added) {
                            inv.addItem(SomeUtil.randelem(
                                    prop.items.stream().filter((o) -> List.of(
                                            Material.LEATHER_BOOTS,
                                            Material.CHAINMAIL_BOOTS,
                                            Material.DIAMOND_BOOTS,
                                            Material.IRON_BOOTS,
                                            Material.GOLDEN_BOOTS,
                                            Material.NETHERITE_BOOTS).contains(
                                            o.getItem().getType())).toList()).getItem());
                            boots_added = true;
                        }
                    }
                }
            }
        }

        for (Vector c : prop.ender_chests) {
            Location l = c.toLocation(world);
            BlockState bs = world.getBlockAt(l).getState();
            Block b = bs.getBlock();

            Directional chest = (Directional) Bukkit.getServer()
                    .createBlockData(Material.CHEST);
            chest.setFacing(getFaceConst(b.getFace(b)));

            b.setBlockData(chest);

            Chest bc = (Chest) b.getState();
            if (strike) world.strikeLightningEffect(c.toLocation(world));
            Inventory inv = bc.getBlockInventory();
            skyWarsMinigame.randomInventory(inv, prop.ender_items, 1, 2, 6);
//            redrawEnderChest(b);
        }
    }

    private void setBarrier(Location l, Material b) {
        Location d = l.clone();
        d.setY(d.getY() - 1);
        Block bd = d.getBlock();

        Location up = l.clone();
        up.setY(up.getY() + 2);
        Block bup = up.getBlock();

        Location lt = l.clone();
        lt.setZ(lt.getZ() - 1);
        Block blt = lt.getBlock();

        Location rt = l.clone();
        rt.setZ(rt.getZ() + 1);
        Block brt = rt.getBlock();

        Location fd = l.clone();
        fd.setX(fd.getX() + 1);
        Block bfd = fd.getBlock();

        Location bk = l.clone();
        bk.setX(bk.getX() - 1);
        Block bbk = bk.getBlock();

        bd.setType(b);
        bup.setType(b);
        blt.setType(b);
        brt.setType(b);
        bfd.setType(b);
        bbk.setType(b);
    }

    public void buildGlass(Location l) {
        setBarrier(l, Material.GLASS);
    }

    public void destroyGlass(Location l) {
        setBarrier(l, Material.AIR);
    }

    public void start() {
        if (timer_started) return;
        timer_started = true;

        new BukkitRunnable() {
            public int times = 3;

            public void run() {
                for (SkywarsPlayer p : getPlayers()) {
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

        new BukkitRunnable() {
            public void run() {
                if (world == null || isFinished()) return;
                world.setGameRule(GameRule.DO_DAYLIGHT_CYCLE, true);
                world.setGameRule(GameRule.DO_MOB_SPAWNING, true);
                world.setGameRule(GameRule.DO_MOB_LOOT, true);
                world.setGameRule(GameRule.RANDOM_TICK_SPEED, 6);
                world.setDifficulty(Difficulty.NORMAL);
            }
        }.runTaskLater(MainPlugin.me, 20 * 60 * 15);
    }

    public void forceStart() {
        if (started) return;
        started = true;

        for (SkywarsPlayer p : players) {
            if (!p.left) {
                Player pl = p.player;
                pl.playSound(pl.getLocation(),
                        Sound.EVENT_RAID_HORN, 20, 1);
                MainPlugin.me.scoreboard.update(pl);
                pl.setGameMode(GameMode.SURVIVAL);
                pl.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE,
                        60, 255, false, false, false));
                skyWarsMinigame.kitManager.setKit(pl,
                        MinigamesTable.getSkywarsSelectedKit(
                            (int) MainPlugin.me.player.getPlayer(pl).getID()));
            }
        }

        for (Vector v : islands.values()) destroyGlass(v.toLocation(world));

        for (List<Vector> lc : prop.chests) {
            for (Vector c : lc) {
                chest_holograms.put(c, SomeUtil.spawnHologram(
                    LegacyColor.GREEN + LegacyColor.BOLD + "Сундук наполнен",
                    c.clone().add(new Vector(0.5, 1.05, 0.5)).toLocation(world)
                ));
            }
        }

        long[] lastmillis = {System.currentTimeMillis()};
        chest_waiter = new BukkitRunnable() {
            private long millis;

            @Override
            public void run() {
                millis = System.currentTimeMillis();

                String t = new SimpleDateFormat("mm:ss").format(
                        new Date(skyWarsMinigame.chestwaittime - (millis - lastmillis[0])));
                if (millis - lastmillis[0] > skyWarsMinigame.chestwaittime) {
                    lastmillis[0] = millis;
                    containChests(true);
                    return;
                }

                for (Map.Entry<Vector, ArmorStand> ch_entry : chest_holograms.entrySet()) {
                    if (chest_opened.contains(ch_entry.getKey())) {
                        ch_entry.getValue().customName(Component.text(LegacyColor.YELLOW + "Осталось "+LegacyColor.GOLD +LegacyColor.BOLD +t));
                    }
                }
            }
        }.runTaskTimer(skyWarsMinigame.plugin, 20, 20);
    }

    @Override
    public void killPlayer(Player pl) {
        pl.setGameMode(GameMode.SPECTATOR);
        pl.getInventory().clear();
        MainPlugin.me.menu.setMenu(pl);
        for (SkywarsPlayer p : players) {
            if (p.uuid.equals(pl.getUniqueId())) {
                PlayAgainCommand.sendDeathMessage(pl, p.kills, "skywars");
                p.dead = true;
                break;
            }
        }
        lookup();
        for (SkywarsPlayer p : getPlayersNonLeft())
            MainPlugin.me.scoreboard.update(p.player);
    }

    public void lookup() {
        int live = 0;
        Player lp = null;
        for (SkywarsPlayer i : players) {
            if (!i.dead && !i.left) {
                live++;
                lp = i.player;
            }
        }

        if (live < 2 && !isFinished()) {
            finish();
            if (live == 1) {
                for (SkywarsPlayer i : players)
                    if (!i.dead && !i.left) lp = i.player;

                lp.setAllowFlight(true);
                MainPlugin.me.points.plusPoints(lp, PointsType.SKYWARS, 5);
                MainPlugin.me.points.plusRank(lp, PointsType.SKYWARS, 1);
                MainPlugin.me.quests.progressQuest(lp.getName(), "wins_skywars");

                List<SkywarsPlayer> raw_top = new ArrayList<>(players);
                raw_top.sort(Comparator.comparingInt(s -> s.kills));
                Collections.reverse(raw_top);
                raw_top = raw_top.subList(0, Math.min(raw_top.size(), 3));
                List<String> top_names = new ArrayList<>();
                List<Integer> top_kills = new ArrayList<>();
                for (SkywarsPlayer p : raw_top) {
                    MainPlugin.me.getLogger().info(p.player.getName() + " " + p.kills);
                    top_names.add(p.player.getName());
                    top_kills.add(p.kills);
                }

                for (SkywarsPlayer i : players) {
                    if (!i.left) {
                        i.player.sendTitle(LegacyColor.GREEN + "Конец игры!",
                                LegacyColor.YELLOW + lp.getName() + LegacyColor.GOLD + " выиграл(а)", 5, 15 * 30 - 10, 5);
                        PlayAgainCommand.sendFinishMessage(i.player, i.kills, lp.getName(), top_names, top_kills, "skywars");
                    }
                }
            } else if (live == 0) {
                for (SkywarsPlayer i : players) {
                    if (!i.left) {
                        i.player.sendTitle(LegacyColor.GREEN + "Конец игры!",
                                LegacyColor.YELLOW + "Никто " + LegacyColor.GOLD + "не выиграл", 5, 15 * 30 - 10, 5);
                    }
                }
            }
        }
    }

    public void finish() {
        if (!finished) {
            finished = true;
            chest_waiter.cancel();
            new BukkitRunnable() {
                @Override
                public void run() {
                    if (!players.isEmpty()) {
                        List<SkywarsPlayer> psc = new ArrayList(getPlayersNonLeft());
                        for (SkywarsPlayer i : psc) quit(i.player, true);
                    }
                    delete();
                }
            }.runTaskLater(skyWarsMinigame.plugin, 15 * 30);
        }
    }

    @Override
    public boolean joinPlayer(Player p) {
        if (canJoin(p)) {
            Process.sendJoinMessage(this, prop.maxPlayers, p);

            Vector fev = null;
            for (Vector v : prop.spawns) {
                if (!islands.containsValue(v)) {
                    fev = v;
                    break;
                }
            }
            Location l = fev.toLocation(world);
            if (l == null) return false;
            l.getBlock().setType(Material.AIR);
            buildGlass(l);
            islands.put(p.getUniqueId(), fev);
            l.setX(l.getX() + 0.5);
            l.setZ(l.getZ() + 0.5);
            MainPlugin.me.saves.setLast(p);
            p.teleport(l);
            p.getInventory().clear();
            MainPlugin.me.menu.setMenu(p);
            p.setGameMode(GameMode.ADVENTURE);
            players.add(new SkywarsPlayer(p.getUniqueId()));

            for (SkywarsPlayer pl : getPlayersNonLeft())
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
        if (started && !finished) {
            for (SkywarsPlayer pl : players)
                if (pl.uuid.equals(p.getUniqueId()))
                    pl.left = true;
        } else {
            for (int i = 0; i < players.size(); i++)
                if (players.get(i).uuid.equals(p.getUniqueId()))
                    players.remove(i);
        }

        p.setGameMode(GameMode.SURVIVAL);
        p.setAllowFlight(false);
        p.setHealth(20);
        p.getInventory().clear();
        MainPlugin.me.menu.setMenu(p);
        p.setExp(0);
        if (p.isOnline() && tp) MainPlugin.me.worlds.teleport(p, "skywars_hub");
        if (!started) destroyGlass(islands.get(p.getUniqueId()).toLocation(world));
        if (finished) p.resetTitle();

        for (SkywarsPlayer pl : getPlayersNonLeft()) {
            MainPlugin.me.scoreboard.update(pl.player);
            if (!finished) {
                Process.sendQuitMessage(this, prop.maxPlayers, p);
            }
        }

        if (getPlayersNonLeft().size() == 0) delete();
        else if (started) lookup();
        else if (players.size() == 1) wait_time = -1;
        else if (players.size() == prop.normPlayers - 1) wait_time += 20000;
    }

    public void delete() {
        waiter.cancel();
        skyWarsMinigame.processes.remove(this);
        temp_world.delete();
    }

    public boolean canJoin(Player p) {
        return !started && getPlayersNonLeft().size() < prop.maxPlayers && !finished;
    }

    public Location getIsland(Player p) {
        return islands.get(p.getUniqueId()).toLocation(world);
    }

    public List<SkywarsPlayer> getPlayersNonLeft() {
        List<SkywarsPlayer> l = new ArrayList<>();
        for (SkywarsPlayer pl : players)
            if (!pl.left) l.add(pl);
        return l;
    }

    @Override
    public void quitPlayer(Player player) {
        quit(player,true);
    }

    public SkywarsPlayer getPlayer(Player p) {
        return getPlayer(p.getUniqueId());
    }

    @Override
    public List<SkywarsPlayer> getPlayers() {
        return players;
    }

    @Override
    public List<SkywarsPlayer> getPlayers(boolean not_left, boolean not_dead) {
        List<SkywarsPlayer> p = new ArrayList<>();
        for (SkywarsPlayer pl : players) {
            if ((not_left && pl.isLeft()) ||
                (not_dead && pl.isDead()))
                continue;
            p.add(pl);
        }
        return p;
    }

    public SkywarsPlayer getPlayer(UUID id) {
        for (SkywarsPlayer pl : players)
            if (pl.uuid.equals(id)) return pl;
        return null;
    }

    public World getWorld() {
        return world;
    }

    public boolean isFinished() {
        return finished;
    }

    public boolean isStarted() {
        return started;
    }
}
