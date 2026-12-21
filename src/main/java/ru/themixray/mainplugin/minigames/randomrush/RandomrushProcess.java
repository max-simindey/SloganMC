package ru.themixray.mainplugin.minigames.randomrush;

import org.bukkit.*;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.commands.PlayAgainCommand;
import ru.themixray.mainplugin.minigames.abc.Process;
import ru.themixray.mainplugin.minigames.abc.TempWorld;
import ru.themixray.mainplugin.minigames.abc.points.PointsType;
import ru.themixray.mainplugin.util.LegacyColor;
import ru.themixray.mainplugin.util.SomeUtil;

import java.text.SimpleDateFormat;
import java.util.*;

public class RandomrushProcess implements Process {
    private final RandomrushMinigame minigame;

    private RandomrushWorld info;
    private List<RandomrushPlayer> players;
    private TempWorld temp_world;
    private Map<String, Vector> islands;

    public boolean timer_started = false;
    private boolean finished;
    private boolean started;

    private int wait_seconds;
    private BukkitTask wait_task;
    private BukkitTask item_task;

    public RandomrushProcess(RandomrushMinigame minigame, RandomrushWorld info) {
        this.minigame = minigame;

        this.info = info;

        this.players = new ArrayList<>();

        this.finished = false;
        this.started = false;

        this.temp_world = info.copyWorld();
        getWorld().setGameRule(GameRule.DO_DAYLIGHT_CYCLE, false);
        getWorld().setGameRule(GameRule.DO_IMMEDIATE_RESPAWN, true);
        getWorld().setGameRule(GameRule.FALL_DAMAGE, true);
        getWorld().setDifficulty(Difficulty.NORMAL);

        this.wait_seconds = -1;
        this.islands = new HashMap<>();

        wait_task = new BukkitRunnable() {
            @Override
            public void run() {
                if (wait_seconds > 0) {
                    wait_seconds--;

                    String action_bar;
                    Date date = new Date(wait_seconds * 1000L);

                    if (wait_seconds > 60) {
                        action_bar = LegacyColor.RED + "Осталось: " +
                                LegacyColor.BOLD + new SimpleDateFormat("mm").format(date) + LegacyColor.RED + "мин " +
                                LegacyColor.BOLD + new SimpleDateFormat("ss").format(date) + LegacyColor.RED + "сек";
                    } else {
                        action_bar = LegacyColor.RED + "Осталось: " +
                                LegacyColor.BOLD + new SimpleDateFormat("ss").format(date) + LegacyColor.RED + "сек";
                    }

                    if (getInfo().getMaxPlayers() < 2 || isStarted()) {
                        cancel();
                        return;
                    }

                    for (RandomrushPlayer p : getNonLeft())
                        SomeUtil.sendActionBar(p.getPlayer(), action_bar);

                    if (wait_seconds == 0) {
                        start();
                        cancel();
                    }
                } else if (!isStarted()) {
                    for (RandomrushPlayer p : getNonLeft())
                        SomeUtil.sendActionBar(p.getPlayer(), LegacyColor.GOLD + "Ждем игроков...");
                }
            }
        }.runTaskTimer(MainPlugin.me, 20, 20);
    }

    public TempWorld getTempWorld() {
        return temp_world;
    }

    public World getWorld() {
        return getTempWorld().getWorld();
    }

    public RandomrushWorld getInfo() {
        return info;
    }

    @Override
    public boolean isFinished() {
        return finished;
    }

    @Override
    public boolean isStarted() {
        return started;
    }

    public Vector getRandomIsland() {
        return SomeUtil.randelem(getInfo().getIslands().stream().filter((o) -> !islands.containsValue(o)).toList());
    }

    public Location getIsland(Player player) {
        return islands.get(player.getName()).toLocation(getWorld());
    }

    @Override
    public boolean joinPlayer(Player player) {
        if (!isStarted() && getPlayers().size() < getInfo().getMaxPlayers()) {
            Process.sendJoinMessage(this, getInfo().getMaxPlayers(), player);

            Vector island = getRandomIsland();
            Location pos = island.toLocation(getWorld());

            pos.getBlock().setType(Material.BEDROCK);
            pos.clone().add(1, 1, 0).getBlock().setType(Material.GLASS);
            pos.clone().add(0, 1, 1).getBlock().setType(Material.GLASS);
            pos.clone().add(-1, 1, 0).getBlock().setType(Material.GLASS);
            pos.clone().add(0, 1, -1).getBlock().setType(Material.GLASS);

            MainPlugin.me.saves.setLast(player);
            player.teleport(pos.clone().add(0.5, 1, 0.5));
            player.getInventory().clear();
            MainPlugin.me.menu.setMenu(player);
            player.setGameMode(GameMode.ADVENTURE);

            pos.clone().add(0, 3, 0).getBlock().setType(Material.GLASS);

            players.add(new RandomrushPlayer(player));
            islands.put(player.getName(), island);

            for (RandomrushPlayer pl : getNonLeft())
                MainPlugin.me.scoreboard.update(pl.getPlayer());

            if (players.size() == getInfo().getMaxPlayers()) start();
            else if (players.size() == 2) {
                wait_seconds = 120;
            } else if (players.size() == getInfo().getNormPlayers()) {
                wait_seconds -= 20;
                if (wait_seconds < 0) start();
            }
            return true;
        }
        return false;
    }

    @Override
    public void quitPlayer(Player player) {
        if (started && !finished) {
            if (getPlayer(player).isLeft()) return;
            getPlayer(player).setLeft(true);
        } else {
            if (getPlayer(player) == null) return;
            players.removeIf((o) -> o.getPlayer().equals(player));
        }

        player.setGameMode(GameMode.SURVIVAL);
        player.setAllowFlight(false);
        player.setHealth(20);
        player.getInventory().clear();
        MainPlugin.me.menu.setMenu(player);
        player.setExp(0);
        if (player.isOnline()) MainPlugin.me.worlds.teleport(player, "randomrush_hub");
        if (!started) {
            Location pos = islands.get(player.getName()).toLocation(getWorld());
            pos.getBlock().setType(Material.AIR);
            pos.clone().add(0, 3, 0).getBlock().setType(Material.AIR);
            pos.clone().add(1, 1, 0).getBlock().setType(Material.AIR);
            pos.clone().add(0, 1, 1).getBlock().setType(Material.AIR);
            pos.clone().add(-1, 1, 0).getBlock().setType(Material.AIR);
            pos.clone().add(0, 1, -1).getBlock().setType(Material.AIR);
            islands.remove(player.getName());
        }
        if (finished) player.resetTitle();
        checkFinish();

        for (RandomrushPlayer pl : getNonLeft()) {
            MainPlugin.me.scoreboard.update(pl.getPlayer());
            if (!finished) {
                Process.sendQuitMessage(this, getInfo().getMaxPlayers(), player);
            }
        }

        if (getNonLeft().isEmpty()) delete();
        else if (started) checkFinish();
        else if (players.size() == 1) wait_seconds = -1;
        else if (players.size() == getInfo().getNormPlayers() - 1) wait_seconds += 20;
    }

    @Override
    public void killPlayer(Player player) {
        player.setGameMode(GameMode.SPECTATOR);
        player.getInventory().clear();
        MainPlugin.me.menu.setMenu(player);

        getPlayer(player).setDead(true);

//        if (player.getLastDamageCause() instanceof EntityDamageByEntityEvent damage) {
//            if (damage.getDamager() instanceof Player killer) {
//                RandomrushPlayer killer_p = getPlayer(killer);
//                if (killer_p != null) {
//                    killer_p.addKill();
//                }
//            }
//        }

        PlayAgainCommand.sendDeathMessage(player, null, "randomrush");

        checkFinish();
        for (RandomrushPlayer p : getNonLeft())
            MainPlugin.me.scoreboard.update(p.getPlayer());
    }

    public void checkFinish() {
        if (!isStarted()) return;

        List<RandomrushPlayer> living = getNonDead();

        if (living.size() <= 1 && !isFinished()) {
            finish();
            if (living.size() == 1) {
                RandomrushPlayer winner = living.get(0);

                winner.getPlayer().setAllowFlight(true);
                MainPlugin.me.points.plusPoints(winner.getPlayer(), PointsType.RANDOMRUSH, 5);
                MainPlugin.me.points.plusRank(winner.getPlayer(), PointsType.RANDOMRUSH, 1);
                MainPlugin.me.quests.progressQuest(winner.getName(), "wins_randomrush");

                List<RandomrushPlayer> raw_top = new ArrayList<>(players);
                raw_top.sort(Comparator.comparingInt(RandomrushPlayer::getKills));
                Collections.reverse(raw_top);
                raw_top = raw_top.subList(0, Math.min(raw_top.size(), 3));

                List<String> top_names = new ArrayList<>();
                List<Integer> top_kills = new ArrayList<>();
                for (RandomrushPlayer p : raw_top) {
                    top_names.add(p.getName());
                    top_kills.add(p.getKills());
                }

                for (RandomrushPlayer i : getNonLeft()) {
                    i.getPlayer().sendTitle(LegacyColor.GREEN + "Конец игры!",
                            LegacyColor.YELLOW + winner.getName() + LegacyColor.GOLD + " выиграл(а)", 5, 15 * 20 - 10, 5);
                    PlayAgainCommand.sendFinishMessage(i.getPlayer(), i.getKills(), winner.getName(), top_names, top_kills, "randomrush");
                }
            } else if (living.isEmpty()) {
                for (RandomrushPlayer i : getNonLeft()) {
                    i.getPlayer().sendTitle(LegacyColor.GREEN + "Конец игры!",
                            LegacyColor.YELLOW + "Никто " + LegacyColor.GOLD + "не выиграл", 5, 15 * 20 - 10, 5);
                }
            }
        }
    }

    @Override
    public RandomrushPlayer getPlayer(Player player) {
        for (RandomrushPlayer pl : getPlayers())
            if (pl.getPlayer().equals(player))
                return pl;
        return null;
    }

    @Override
    public List<RandomrushPlayer> getPlayers() {
        return players;
    }

    public List<RandomrushPlayer> getNonLeft() {
        return getPlayers(true, false);
    }

    public List<RandomrushPlayer> getNonDead() {
        return getPlayers(true, true);
    }

    @Override
    public List<RandomrushPlayer> getPlayers(boolean not_left, boolean not_dead) {
        List<RandomrushPlayer> players = new ArrayList<>();
        for (RandomrushPlayer player : getPlayers()) {
            if (player.isDead() && not_dead) continue;
            if (player.isLeft() && not_left) continue;
            players.add(player);
        }
        return players;
    }

    public static String rtrim(String j, char c) {
        int i = j.length()-1;
        while (i >= 0 && j.charAt(i) == c) {
            i--;
        }
        return j.substring(0,i+1);
    }

    public ItemStack getRandomItem() {
        ItemStack item = new ItemStack(SomeUtil.randelem(List.of(Material.values())));

//        BigDecimal chdec = new BigDecimal(1F / Material.values().length);
//        chdec = chdec.multiply(new BigDecimal("1" + "0".repeat(40)));
//        BigInteger chance = chdec.toBigInteger();

        while (true) {
//            chance = chance.divide(new BigInteger("3"));
            if (SomeUtil.randint(0, 2) == 2) {
                item.addUnsafeEnchantment(SomeUtil.randelem(List.of(Enchantment.values())), SomeUtil.randint(0, 9));
//                chance = chance.divide(new BigInteger("10"));
//                chance = chance.divide(new BigInteger(String.valueOf(Enchantment.values().length)));
            } else {
//                chance = chance.multiply(new BigInteger("2"));
                break;
            }
        }

//        String chs = chance.toString();
//        if (chs.length() > 40) {
//            chs = chs.substring(0, chs.length() - 40) + "." + chs.substring(chs.length() - 40);
//        } else {
//            int l = chs.length();
//            chs = chs.substring(0, Math.min(chs.length(), 5));
//            chs = "0".repeat(40 - l) + chs;
//            chs = "0." + chs;
//        }
//        chs = rtrim(chs, '0');

//        item.setLore(List.of(LegacyColor.GRAY + "Шанс: " + chs + "%"));

        return item;
    }

    public void forceStart() {
        if (started) return;

        started = true;

        for (RandomrushPlayer p : getNonLeft()) {
            Player pl = p.getPlayer();
            pl.playSound(pl.getLocation(), Sound.EVENT_RAID_HORN, 20, 1);
            MainPlugin.me.scoreboard.update(pl);
            pl.setGameMode(GameMode.SURVIVAL);
        }

        boolean is_pillars = SomeUtil.rand.nextBoolean();

        for (Vector v : islands.values()) {
            Location pos = v.toLocation(getWorld());
            pos.clone().add(0, 3, 0).getBlock().setType(Material.AIR);
            pos.clone().add(1, 1, 0).getBlock().setType(Material.AIR);
            pos.clone().add(0, 1, 1).getBlock().setType(Material.AIR);
            pos.clone().add(-1, 1, 0).getBlock().setType(Material.AIR);
            pos.clone().add(0, 1, -1).getBlock().setType(Material.AIR);
            if (is_pillars) {
                for (int y = 0; y < pos.getBlockY(); y++) {
                    pos.clone().add(0, -y, 0).getBlock().setType(Material.BEDROCK);
                }
            }
        }

        getWorld().getWorldBorder().setCenter(0.5, 0.5);
        getWorld().getWorldBorder().setSize(100);
        getWorld().getWorldBorder().setSize(0, 60 * 10);

        wait_task.cancel();

        item_task = new BukkitRunnable() {
            @Override
            public void run() {
                for (RandomrushPlayer p : getNonDead()) {
                    p.getPlayer().getInventory().addItem(getRandomItem());
                }
            }
        }.runTaskTimer(MainPlugin.me, 20, 20 * 5);
    }

    @Override
    public void start() {
        if (timer_started) return;
        timer_started = true;

        new BukkitRunnable() {
            public int times = 3;

            public void run() {
                for (RandomrushPlayer p : getNonLeft()) {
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

    @Override
    public void finish() {
        if (!finished) {
            finished = true;
            wait_task.cancel();
            new BukkitRunnable() {
                @Override
                public void run() {
                    for (RandomrushPlayer i : new ArrayList<>(getNonLeft()))
                        quitPlayer(i.getPlayer());
                    delete();
                }
            }.runTaskLater(MainPlugin.me, 15 * 20);
        }
    }

    @Override
    public void delete() {
        minigame.removeProcess(this);
        temp_world.delete();
        if (item_task != null) item_task.cancel();
        if (wait_task != null) wait_task.cancel();
    }
}
