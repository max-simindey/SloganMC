package ru.themixray.mainplugin.minigames.tntrun;

import com.xxmicloxx.NoteBlockAPI.model.*;
import com.xxmicloxx.NoteBlockAPI.utils.NBSDecoder;
import net.kyori.adventure.text.Component;
import org.bukkit.*;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.configuration.MemorySection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockCanBuildEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.minigames.abc.Minigame;
import ru.themixray.mainplugin.minigames.abc.Minigames;
import ru.themixray.mainplugin.minigames.abc.points.PointsType;
import ru.themixray.mainplugin.scoreboard.ScoreMenu;
import ru.themixray.mainplugin.util.*;
import ru.themixray.mainplugin.util.*;
import ru.themixray.mainplugin.event.WorldPreTeleportEvent;
import ru.themixray.mainplugin.util.menu.ButtonMenu;

import java.io.File;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static ru.themixray.mainplugin.util.Icons.money;
import static ru.themixray.mainplugin.util.Icons.points;
import static ru.themixray.mainplugin.util.SendLog.focus;
import static ru.themixray.mainplugin.util.SendLog.sendError;
import static ru.themixray.mainplugin.util.SomeUtil.randint;
import static ru.themixray.mainplugin.util.SomeUtil.randints;

public class TntrunMinigame implements Listener, Minigame {
    public JavaPlugin plugin;
    public FileConfiguration file;
    public List<TntrunWorld> worlds;
    public List<TntrunProcess> processes;
    public Song[] songs;

    public TntrunMinigame(JavaPlugin plugin) {
        this.plugin = plugin;
        ConfigReader conf = new ConfigReader(plugin,
                "./", "tntrun.yml");
        conf.saveDefaultConfig();
        file = conf.getConfig();

        worlds = new ArrayList<>();
        Map<String,Object> wmsv = file.getValues(false);
        for (Map.Entry<String,Object> m:wmsv.entrySet())
            worlds.add(new TntrunWorld(m.getKey(),(MemorySection)m.getValue()));

        processes = new ArrayList<>();

        Bukkit.getServer().getPluginManager()
                .registerEvents(this, plugin);

        MainPlugin.me.onDisable.add(()->{
            for (TntrunProcess p:new ArrayList<>(processes)) p.delete();
        });

        Minigames.registerMinigame(this);

        songs = allSongs();
    }

    @EventHandler
    public void onPickup(EntityPickupItemEvent e) {
        LivingEntity entity = e.getEntity();
        if (entity instanceof Player) {
            Player player = (Player) entity;
            ItemStack item = e.getItem().getItemStack();
            TntrunProcess p = getProcess(player);
            if (p != null) {
                if (item.getType().equals(Material.IRON_NUGGET) && item.getItemMeta() != null &&
                        ((net.kyori.adventure.text.TextComponent) item.getItemMeta().displayName()).content().equals("Жетон")) {
                    MainPlugin.me.points.plusPoints(player, PointsType.TNTRUN,1);
                    player.playSound(player.getLocation(),Sound.ENTITY_EXPERIENCE_ORB_PICKUP,1,1);
                    setSpeed(player.getInventory(),player);
                    setDoubleJump(player.getInventory(),player);
                    e.getItem().remove();
                    e.setCancelled(true);
                }
            }
        }
    }

    @EventHandler
    public void onCmd(PlayerCommandPreprocessEvent e) {
        Player pl = e.getPlayer();
        TntrunProcess p = getProcess(pl);
        if (p != null) {
            Command cmd = plugin.getCommand("sit");
            List<String> sitcmds = new ArrayList<>();
            sitcmds.add("/" + cmd.getLabel());
            for (String a : cmd.getAliases()) sitcmds.add("/" + a);
            for (String m : sitcmds)
                if (e.getMessage().startsWith(m))
                    e.setCancelled(true);
        }
    }

    @EventHandler
    public void onLeave(PlayerQuitEvent e) {
        Player pl = e.getPlayer();
        TntrunProcess p = getProcess(pl);
        if (p != null) {
            p.quit(pl,true);
        }
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent e) {
        Player pl = e.getEntity();
        TntrunProcess p = getProcess(pl);
        if (p != null) p.killPlayer(pl);
    }

    public boolean isFalling(Material m) {
        return m == Material.BLACK_CONCRETE_POWDER ||
                m == Material.BLUE_CONCRETE_POWDER ||
                m == Material.BROWN_CONCRETE_POWDER ||
                m == Material.GRAY_CONCRETE_POWDER ||
                m == Material.GREEN_CONCRETE_POWDER ||
                m == Material.CYAN_CONCRETE_POWDER ||
                m == Material.LIGHT_BLUE_CONCRETE_POWDER ||
                m == Material.LIGHT_GRAY_CONCRETE_POWDER ||
                m == Material.LIME_CONCRETE_POWDER ||
                m == Material.MAGENTA_CONCRETE_POWDER ||
                m == Material.ORANGE_CONCRETE_POWDER ||
                m == Material.PINK_CONCRETE_POWDER ||
                m == Material.PURPLE_CONCRETE_POWDER ||
                m == Material.RED_CONCRETE_POWDER ||
                m == Material.WHITE_CONCRETE_POWDER ||
                m == Material.YELLOW_CONCRETE_POWDER ||
                m == Material.RED_SAND || m == Material.SAND ||
                m == Material.ANVIL || m == Material.GRAVEL;
    }

    @EventHandler
    public void onFood(FoodLevelChangeEvent e) {
        Player pl = (Player)e.getEntity();
        TntrunProcess p = getProcess(pl);
        if (p != null) {
            e.setCancelled(true);
        }
    }

    @EventHandler
    public void onDamage(EntityDamageEvent e) {
        if (e.getEntity() instanceof Player) {
            Player pl = (Player) e.getEntity();
            TntrunProcess p = getProcess(pl);
            if (p != null) e.setCancelled(true);
        }
    }

    @EventHandler
    public void onBreak(BlockBreakEvent e) {
        Player pl = e.getPlayer();
        TntrunProcess p = getProcess(pl);
        if (p != null) e.setCancelled(true);
    }

    @EventHandler
    public void onPlace(BlockCanBuildEvent e) {
        Player pl = e.getPlayer();
        TntrunProcess p = getProcess(pl);
        if (p != null) e.setBuildable(false);
    }

    @EventHandler
    public void onWorldTP(WorldPreTeleportEvent e) {
        Player pl = e.getPlayer();
        TntrunProcess p = getProcess(pl);
        if (p != null) {
            if (!p.getStarted() || p.getPlayer(pl) != null && p.getPlayer(pl).dead) p.quit(pl,false);
            else if (p.getPlayer(pl) != null && !p.getPlayer(pl).dead) {p.killPlayer(pl); p.quit(pl,false);}
        }
    }

    @EventHandler
    public void onMove(PlayerMoveEvent e) {
        Player pl = e.getPlayer();
        TntrunProcess p = getProcess(pl);
        if (p != null) {
            if (p.started && !p.finished) {
                if (!p.getPlayer(pl).dead && !p.getPlayer(pl).left) {
                    bb(e.getTo(), pl, p);
                    if (p.getFloor(e.getFrom().getBlockY()) != p.getFloor(e.getTo().getBlockY()))
                        new BukkitRunnable() {
                            public void run() {
                                MainPlugin.me.scoreboard.update(pl);
                            }
                        }.runTaskLater(plugin,2);
                }
            }
        }
    }

    public void bb(Location t, Player pl, TntrunProcess p) {
        for (Block b:getBlocksBelow(t)) {
            if (b.getType() == Material.RED_CONCRETE) {
                if (!p.getPlayer(pl.getUniqueId()).dead) p.killPlayer(pl);
            } else if (isFalling(b.getType())) {
                new BukkitRunnable() {
                    @Override
                    public void run() {
                        b.setType(Material.AIR);
                        b.getLocation().add(0, -1, 0).getBlock().setType(Material.AIR);
                    }
                }.runTaskLater(plugin, 7);
            }
        }
    }

    public ArrayList<Block> getBlocksBelow(Location l) {
        ArrayList<Block> blocksBelow = new ArrayList<Block>();
        double x = l.getX();
        double z = l.getZ();
        World world = l.getWorld();
        double yBelow = l.getY() - 0.0001;
        Block northEast = new Location(world, x + 0.3, yBelow, z - 0.3).getBlock();
        Block northWest = new Location(world, x - 0.3, yBelow, z - 0.3).getBlock();
        Block southEast = new Location(world, x + 0.3, yBelow, z + 0.3).getBlock();
        Block southWest = new Location(world, x - 0.3, yBelow, z + 0.3).getBlock();
        Block[] blocks = {northEast, northWest, southEast, southWest};
        for (Block block : blocks) {
            if (!blocksBelow.isEmpty()) {
                boolean duplicateExists = false;
                for (int i = 0; i < blocksBelow.size(); i++) {
                    if (blocksBelow.get(i).equals(block)) {
                        duplicateExists = true;
                    }
                }
                if (!duplicateExists) {
                    blocksBelow.add(block);
                }
            } else {
                blocksBelow.add(block);
            }
        }
        return blocksBelow;
    }

    public void join(Player p,int norm,int max) {
        if (getProcess(p) != null) return;

        TntrunProcess f = null;
        for (TntrunProcess sp:processes) {
            if (sp.canJoin(p)) {
                if (sp.max == max) {
                    f = sp;
                    break;
                }
            }
        }

        TntrunProcess sgp;
        if (f == null) {
            List<TntrunWorld> myw = new ArrayList<>();
            for (TntrunWorld w:worlds)
                if (w.maxPlayers == max)
                    myw.add(w);
            TntrunWorld prop = myw.get(randint(0,myw.size()-1));
            sgp = new TntrunProcess(this, prop,
            prop.normPlayers,prop.maxPlayers);
            processes.add(sgp);
        } else {
            sgp = f;
        }
        if (sgp.getPlayer(p) == null) sgp.joinPlayer(p);
    }

    public TntrunProcess getProcess(World w) {
        for (TntrunProcess s:processes)
            if (s.getWorld().equals(w))
                return s;
        return null;
    }

    @Override
    public boolean joinPlayer(Player player) {
        if (Minigames.inMinigame(player)) return false;

        for (TntrunProcess process : processes)
            if (process.joinPlayer(player))
                return true;

        TntrunWorld prop = worlds.get(randint(0,worlds.size()-1));
        TntrunProcess sgp = new TntrunProcess(
                this, prop,
                prop.normPlayers,prop.maxPlayers);
        processes.add(sgp);
        return sgp.joinPlayer(player);
    }

    @Override
    public boolean joinToFriend(Player player, Player friend) {
        if (Minigames.inMinigame(player)) return false;

        TntrunProcess process = getProcess(friend);
        return process != null && process.joinPlayer(player);
    }

    @Override
    public boolean quitToHub(Player player) {
        TntrunProcess process = getProcess(player);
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
    public ScoreMenu updateScoreboard(Player p, ScoreMenu scoreboard) {
        TntrunProcess process = getProcess(p);

        scoreboard.set(LegacyColor.GRAY + "Тнтран");
        scoreboard.set("");
        scoreboard.set(LegacyColor.GOLD + "Ранг: " + LegacyColor.WHITE + MainPlugin.me.points.getRankSymbol(MainPlugin.me.points.getRank(p, PointsType.TNTRUN)));
        scoreboard.set(LegacyColor.DARK_AQUA + "Жетоны: " + LegacyColor.AQUA + MainPlugin.me.points.getPoints(p, PointsType.TNTRUN)+points(p));
        scoreboard.set("");

        if (process.started) {
            int c0 = 0;
            for (TntrunPlayer pl : process.players)
                if (!pl.dead && !pl.left) c0++;
            scoreboard.set(LegacyColor.YELLOW + c0 + LegacyColor.GOLD + " / " +
                    LegacyColor.YELLOW + process.players.size() + LegacyColor.GOLD + " игроков");
            if (!process.getPlayer(p.getUniqueId()).dead)
                scoreboard.set(LegacyColor.BLUE + process.getFloor(p.getLocation().getBlockY()) + LegacyColor.AQUA + " этаж");
        } else {
            scoreboard.set(LegacyColor.YELLOW + process.players.size() + LegacyColor.GOLD + " / " +
                    LegacyColor.YELLOW + process.prop.maxPlayers + LegacyColor.GOLD + " игроков");
            scoreboard.set("");
            scoreboard.set(LegacyColor.GRAY + "Выйти в хаб: /hub");
        }
        return scoreboard;
    }

    @Override
    public void sendMenu(Player player) {
        ButtonMenu menu = new ButtonMenu("Меню "+ LegacyColor.GRAY +"тнтрана",3,plugin);

        menu.add((p) -> {
                    TntrunProcess pin = MainPlugin.me.tntrun.getProcess(p);
                    if (pin.getFinished()||!pin.getStarted()) {
                        pin.leave(p);
                    } else {
                        sendError(p,"нет");
                    }
                    return true;
                },new ItemStack(Material.NETHER_STAR),4,1,
                LegacyColor.YELLOW +"Хаб", LegacyColor.GOLD +"Телепортироваться в хаб");

        menu.add((p) -> {
            TntrunProcess pin = getProcess(p);
            if (!pin.started && pin.getPlayersNonLeft().size() >= 2) {
                if (p.hasPermission("mainplugin.start_minigame")) {
                    pin.start();
                } else if (MainPlugin.me.points.getPoints(p, PointsType.TNTRUN) >= 5){
                    MainPlugin.me.points.minusPoints(p, PointsType.TNTRUN, 5);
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

        /*menu.add((p)->{p.sendMessage(color.red+"Скоро будет!");return true;},
                new ItemStack(Material.PAPER),7,1,color.red+"Скоро будет!");*/

        menu.open(player);
    }

    @Override
    public int getMaxProcessOnline() {
        int max = 0;
        for (TntrunProcess process : processes) {
            if (!process.isStarted()) continue;
            int now = process.getPlayers(true, false).size();
            if (now > max) max = now;
        }
        return max;
    }

    @Override
    public int getTotalOnline() {
        int online = 0;
        for (TntrunProcess process : processes) {
            if (!process.isStarted()) continue;
            online += process.getPlayers(true, false).size();
        }
        return online;
    }

    @Override
    public String getName() {
        return "tntrun";
    }

    public TntrunProcess getProcess(Player p) {
        for (TntrunProcess sp:processes)
            for (TntrunPlayer pl:sp.players)
                if (!pl.left)
                    if (pl.uuid.equals(p.getUniqueId()))
                        return sp;
        return null;
    }

    public Set<String> listFilesUsingJavaIO(String dir) {
        return Stream.of(new File(dir).listFiles())
                .filter(file -> !file.isDirectory())
                .map(File::getName)
                .collect(Collectors.toSet());
    }

    public Song[] allSongs() {
        String pmsc = plugin.getDataFolder().getPath()+"/music/";
        Object[] files = listFilesUsingJavaIO(pmsc).toArray();
        List<Song> songs = new ArrayList<>();
        for (int i = 0; i < files.length; i++)
            songs.add(NBSDecoder.parse(new File(pmsc+files[i])));
        return songs.toArray(new Song[]{});
    }

    public boolean isSpeed(ItemStack item) {
        return item != null && item.getItemMeta() != null && item.getItemMeta().getDisplayName().equals(
                LegacyColor.WHITE + "Скорость" + LegacyColor.GRAY + " - " + LegacyColor.AQUA + LegacyColor.BOLD +"30"+points())
                && item.getType().equals(Material.FEATHER);
    }

    public void setSpeed(PlayerInventory inv,Player p) {
        ItemStack speed;
        int balance = MainPlugin.me.points.getPoints(p, PointsType.TNTRUN);
        if (balance >= 30) {
            speed = new ItemStack(Material.FEATHER);
            ItemMeta meta = speed.getItemMeta();
            meta.setDisplayName(LegacyColor.WHITE + "Скорость" + LegacyColor.GRAY + " - " + LegacyColor.AQUA + LegacyColor.BOLD +"30"+points());
            speed.setItemMeta(meta);
        } else {
            speed = new ItemStack(Material.BARRIER);
            ItemMeta meta = speed.getItemMeta();
            meta.setDisplayName(LegacyColor.RED + "Скорость" + LegacyColor.GRAY + " - " + LegacyColor.AQUA + LegacyColor.BOLD +"30"+points());
            speed.setItemMeta(meta);
        }

        inv.setItem(0,speed);
    }

    public boolean isDoubleJump(ItemStack item) {
        return item != null && item.getItemMeta() != null && item.getItemMeta().getDisplayName().equals(
                LegacyColor.GREEN + "Двойной прыжок" + LegacyColor.GRAY + " - " + LegacyColor.AQUA + LegacyColor.BOLD +"50"+points())
                && item.getType().equals(Material.SLIME_BALL);
    }

    public void setDoubleJump(PlayerInventory inv,Player p) {
        ItemStack speed;
        int balance = MainPlugin.me.points.getPoints(p, PointsType.TNTRUN);
        if (balance >= 50) {
            speed = new ItemStack(Material.SLIME_BALL);
            ItemMeta meta = speed.getItemMeta();
            meta.setDisplayName(LegacyColor.GREEN + "Двойной прыжок" + LegacyColor.GRAY + " - " + LegacyColor.AQUA + LegacyColor.BOLD +"50"+points());
            speed.setItemMeta(meta);
        } else {
            speed = new ItemStack(Material.BARRIER);
            ItemMeta meta = speed.getItemMeta();
            meta.setDisplayName(LegacyColor.RED + "Двойной прыжок" + LegacyColor.GRAY + " - " + LegacyColor.AQUA + LegacyColor.BOLD +"50"+points());
            speed.setItemMeta(meta);
        }

        inv.setItem(1,speed);
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent e) {
        Player pl = e.getPlayer();
        TntrunProcess p = getProcess(pl);
        if (p != null) {
            if (p.started) {
                if (isSpeed(e.getItem()) && pl.getCooldown(Material.FEATHER) <= 0) {
                    MainPlugin.me.points.minusPoints(pl, PointsType.TNTRUN, 30);
                    pl.addPotionEffect(new PotionEffect(PotionEffectType.SPEED,200,4,false,false,false));
                    pl.setCooldown(Material.FEATHER,600);
                    setSpeed(pl.getInventory(),pl);
                    setDoubleJump(pl.getInventory(),pl);
                }
                if (isDoubleJump(e.getItem()) && pl.getCooldown(Material.SLIME_BALL) <= 0) {
                    MainPlugin.me.points.minusPoints(pl, PointsType.TNTRUN, 50);

                    pl.setAllowFlight(true);
                    pl.setFlying(true);
                    pl.setVelocity(pl.getLocation().getDirection().setY(1.25d));
                    pl.setAllowFlight(false);
                    pl.setFlying(false);

                    new BukkitRunnable() {
                        @Override
                        public void run() {
                            pl.setAllowFlight(true);
                            pl.setFlying(true);
                            pl.setVelocity(pl.getLocation().getDirection().multiply(1.25d).setY(1.25d));
                            pl.setAllowFlight(false);
                            pl.setFlying(false);
                        }
                    }.runTaskLater(plugin,10);

                    pl.setCooldown(Material.SLIME_BALL,1200);
                    setSpeed(pl.getInventory(),pl);
                    setDoubleJump(pl.getInventory(),pl);
                }
            }
        }
    }

    @EventHandler
    public void onItemMove(InventoryDragEvent e) {
        Player pl = (Player) e.getWhoClicked();
        TntrunProcess p = getProcess(pl);
        if (p != null) {
            if (p.started) {
                if (isSpeed(e.getOldCursor())|| e.getOldCursor().getType().equals(Material.BARRIER)) e.setCancelled(true);
                if (isDoubleJump(e.getOldCursor())|| e.getOldCursor().getType().equals(Material.BARRIER)) e.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onItemClick(InventoryClickEvent e) {
        Player pl = (Player) e.getWhoClicked();
        TntrunProcess p = getProcess(pl);
        if (p != null) {
            if (p.started) {
                if (e.getCurrentItem() == null ||
                        isSpeed(e.getCurrentItem()) ||
                        e.getCurrentItem().getType().equals(Material.BARRIER) ||
                        isDoubleJump(e.getCurrentItem()))
                    e.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onItemDrop(PlayerDropItemEvent e) {
        Player pl = e.getPlayer();
        TntrunProcess p = getProcess(pl);
        if (p != null) {
            if (p.started) {
                if (isSpeed(e.getItemDrop().getItemStack())
                        || e.getItemDrop().getItemStack().getType().equals(Material.BARRIER)
                        || isDoubleJump(e.getItemDrop().getItemStack()))
                    e.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent e) {
        for (int i = 0; i < e.getDrops().size(); i++) {
            if (isSpeed(e.getDrops().get(i))) {
                e.getDrops().remove(i);
                break;
            } else if (isDoubleJump(e.getDrops().get(i))) {
                e.getDrops().remove(i);
                break;
            }
        }
    }

    public ItemStack getPointsItem() {
        ItemStack item = new ItemStack(Material.IRON_NUGGET);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(Component.text("Жетон"));
        meta.lore(List.of(Component.text(SomeUtil.randstr(4))));
        item.setItemMeta(meta);
        return item;
    }
}
