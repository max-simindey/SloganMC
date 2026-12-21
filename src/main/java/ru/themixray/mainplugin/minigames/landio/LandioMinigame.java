package ru.themixray.mainplugin.minigames.landio;

import com.google.common.primitives.Ints;
import com.xxmicloxx.NoteBlockAPI.model.Playlist;
import com.xxmicloxx.NoteBlockAPI.model.RepeatMode;
import com.xxmicloxx.NoteBlockAPI.model.SoundCategory;
import com.xxmicloxx.NoteBlockAPI.songplayer.RadioSongPlayer;
import net.kyori.adventure.text.TextComponent;
import org.bukkit.*;
import org.bukkit.entity.Item;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.*;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.event.WorldTeleportEvent;
import ru.themixray.mainplugin.minigames.abc.Minigame;
import ru.themixray.mainplugin.minigames.abc.Minigames;
import ru.themixray.mainplugin.minigames.abc.Process;
import ru.themixray.mainplugin.minigames.abc.points.PointsType;
import ru.themixray.mainplugin.scoreboard.ScoreMenu;
import ru.themixray.mainplugin.util.CustomTextures;
import ru.themixray.mainplugin.util.SomeUtil;
import ru.themixray.mainplugin.util.LegacyColor;

import java.text.SimpleDateFormat;
import java.util.*;

import static ru.themixray.mainplugin.util.Icons.points;

public class LandioMinigame implements Listener, Minigame {
    private JavaPlugin plugin;

    public List<Land> lands;
    public static World world;

    public final ItemStack spawn_item;
    public RadioSongPlayer rsp;

    public static final int default_y = 50;
    public static final int default_limit = 100;
    public static final Material default_material = Material.GRAY_WOOL;
    public static final int default_map_size = 103*103;

    public LandioMinigame(JavaPlugin plugin) {
        this.plugin = plugin;

        lands = new ArrayList<>();

        spawn_item = new ItemStack(Material.TURTLE_SCUTE);
        ItemMeta meta = spawn_item.getItemMeta();
        meta.setDisplayName(LegacyColor.GREEN +"Начать игру");
        spawn_item.setItemMeta(meta);
        CustomTextures.me.setCustomModel(spawn_item,"play");

        world = Bukkit.getWorld("landio");

        rsp = new RadioSongPlayer(new Playlist(MainPlugin.me.tntrun.songs), SoundCategory.RECORDS);
        rsp.setRepeatMode(RepeatMode.ALL);
        rsp.setPlaying(true);

        Minigames.registerMinigame(this);

        MainPlugin.me.onDisable.add(() -> {
            for (Land l : lands)
                l.remove();
        });

        new BukkitRunnable() {
            public void run() {
                for (Land l:lands) {
                    if (!l.spectator) {
                        l.player.addPotionEffect(new PotionEffect(
                            PotionEffectType.JUMP_BOOST,20*60,250,
                            false,false,false));
                    }
                }
            }
        }.runTaskTimer(plugin,20*60,20*60);

        new BukkitRunnable() {
            public double game_time = 0;
            public void run() {
                if (game_time >= 290) {
                    long m = 300000 - (long) (game_time * 1000);
                    String t = "";
                    if (m > 60000) {
                        t = LegacyColor.RED + "Осталось: " +
                                LegacyColor.BOLD + new SimpleDateFormat("mm").format(new Date(m)) + LegacyColor.RED + "мин " +
                                LegacyColor.BOLD + new SimpleDateFormat("ss").format(new Date(m)) + LegacyColor.RED + "сек";
                    } else {
                        t = LegacyColor.RED + "Осталось: " +
                                LegacyColor.BOLD + new SimpleDateFormat("ss").format(new Date(m)) + LegacyColor.RED + "сек";
                    }

                    for (Land l : lands) SomeUtil.sendActionBar(l.player, t);
                } else if (game_time >= 270) {
                    long m = 300000 - (long) (game_time * 1000);
                    String t = "";
                    if (m > 60000) {
                        t = LegacyColor.YELLOW + "Осталось: " +
                                LegacyColor.BOLD + new SimpleDateFormat("mm").format(new Date(m)) + LegacyColor.YELLOW + "мин " +
                                LegacyColor.BOLD + new SimpleDateFormat("ss").format(new Date(m)) + LegacyColor.YELLOW + "сек";
                    } else {
                        t = LegacyColor.YELLOW + "Осталось: " +
                                LegacyColor.BOLD + new SimpleDateFormat("ss").format(new Date(m)) + LegacyColor.YELLOW + "сек";
                    }

                    for (Land l : lands) SomeUtil.sendActionBar(l.player, LegacyColor.YELLOW + t);
                }
                game_time++;
                if (game_time >= 300) {
                    game_time = 0;

                    List<Land> places = getPlaces(1);
                    places.removeIf((l) -> l.spectator);
                    if (places.size() > 0) {
                        Player winner = places.get(0).player;
                        MainPlugin.me.points.plusRank(winner, PointsType.LANDIO, 1);
                        for (Land l : lands) {
                            l.kill("Конец игры!", false);
                            l.player.sendTitle(LegacyColor.GREEN + "Конец игры!",
                                    LegacyColor.YELLOW + winner.getName() + LegacyColor.GOLD + " выиграл(а)",
                                    5, 10 * 20 - 10, 5);
                        }
                    }
                }
            }
        }.runTaskTimer(plugin,20,20);

        new BukkitRunnable() {
            public void run() {
                List<Land> not_spectator = new ArrayList<>(lands);
                not_spectator.removeIf((l) -> l.spectator);
                int points = not_spectator.size();
                List<Integer> xs = Ints.asList(SomeUtil.randints(points,0,default_limit));
                List<Integer> zs = Ints.asList(SomeUtil.randints(points,0,default_limit));

                List<Item> entities = new ArrayList<>();
                for (int f = 0; f < points; f++) {
                    Item i = world.dropItem(new Location(world,(int)(xs.get(f)-(default_limit/2)),
                                    default_y+1,(int)(zs.get(f)-(default_limit/2))).toCenterLocation(),
                            MainPlugin.me.tntrun.getPointsItem());
                    entities.add(i);
                }
                new BukkitRunnable() {
                    public void run() {
                        for (Item i:entities) {
                            i.remove();
                        }
                    }
                }.runTaskLater(plugin,300);
            }
        }.runTaskTimer(plugin,200,200);

        Bukkit.getServer().getPluginManager()
                .registerEvents(this, plugin);
    }

    @EventHandler
    public void onPickup(EntityPickupItemEvent e) {
        LivingEntity entity = e.getEntity();
        if (entity instanceof Player) {
            Player player = (Player) entity;
            ItemStack item = e.getItem().getItemStack();
            if (player.getWorld().equals(world)) {
                if (item.getType().equals(Material.IRON_NUGGET) && item.getItemMeta() != null &&
                        ((TextComponent) item.getItemMeta().displayName()).content().equals("Жетон")) {
                    MainPlugin.me.points.plusPoints(player, PointsType.LANDIO, 1);
                    player.playSound(player.getLocation(),Sound.ENTITY_EXPERIENCE_ORB_PICKUP,1,1);
                    setSpeed(player.getInventory(),player);
                    e.getItem().remove();
                    e.setCancelled(true);
                }
            }
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        Player p = e.getPlayer();
        if (p.getWorld().getName().equals(world.getName())) {
            Land l = getLand(e.getPlayer(),true);
            if (l != null) l.remove();
        }
    }

    @EventHandler
    public void onWorldTP(WorldTeleportEvent e) {
        if (e.getTo() != null && e.getTo().getWorldName().equals(world.getName())) {
            createLand(e.getPlayer());
        } else if (e.getFrom() != null && e.getFrom().getWorldName().equals(world.getName())) {
            Land l = getLand(e.getPlayer(),true);
            if (l != null) l.remove();
        }
    }

    @EventHandler
    public void onInventory(InventoryClickEvent e) {
        Land l = getLand((Player)e.getWhoClicked());
        if (l != null) {
            e.setCancelled(true);
            if (e.getCursor().isSimilar(spawn_item) ||
                   ( e.getCurrentItem() != null && e.getCurrentItem().isSimilar(spawn_item))) {
                if (l.spectator) {
                    l.spawn();
                }
            }
        }
    }

    @EventHandler
    public void onInventory(InventoryDragEvent e) {
        Land l = getLand((Player)e.getWhoClicked());
        if (l != null) {
            e.setCancelled(true);
        }
    }

    @EventHandler
    public void onDrop(PlayerDropItemEvent e) {
        Land l = getLand(e.getPlayer());
        if (l != null) {
            e.setCancelled(true);
        }
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent e) {
        Player pl = e.getPlayer();
        Land l = getLand(pl);
        if (l != null && e.getItem() != null && e.getHand().equals(EquipmentSlot.HAND)) {
            if (e.getItem().isSimilar(spawn_item)) {
                if (e.getAction().isRightClick()) {
                    if (l.spectator) {
                        l.spawn();
                    }
                }
            }
            if (!l.spectator) {
                if (isSpeed(e.getItem()) && pl.getCooldown(Material.FEATHER) <= 0) {
                    MainPlugin.me.points.minusPoints(pl, PointsType.LANDIO, 10);
                    pl.addPotionEffect(new PotionEffect(PotionEffectType.SPEED,200,4,false,false,false));
                    pl.setCooldown(Material.FEATHER,600);
                    setSpeed(pl.getInventory(),pl);
                }
            }
        }
    }

    @EventHandler
    public void onChangeHands(PlayerSwapHandItemsEvent e) {
        Land l = getLand(e.getPlayer());
        if (l != null) {
            e.setCancelled(true);
        }
    }

    @EventHandler
    public void onMove(PlayerMoveEvent e) {
        Land l = getLand(e.getPlayer());
        if (l != null) {
            if (!l.spectator) {
                if (e.getTo().getBlockX() <= 51 && e.getTo().getBlockX() >= -51 && e.getTo().getBlockZ() >= -51 && e.getTo().getBlockZ() <= 51) {
                    if (!e.getFrom().getBlock().getLocation().
                            equals(e.getTo().getBlock().getLocation())) {
                        Location from = e.getFrom().getBlock().getLocation().clone();
                        from.setY(default_y);
                        Location to = e.getTo().getBlock().getLocation().clone();
                        to.setY(default_y);
                        l.draw(from, to);
                    }
                }
            }
        }
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent e) {
        Land l = getLand(e.getPlayer());
        if (l != null) {
            if (!l.spectator) {
                l.kill("зловещая музыка",false);
            }
        }
    }

    public boolean isSpeed(ItemStack item) {
        return item != null && item.getItemMeta() != null && item.getItemMeta().getDisplayName().equals(
                (LegacyColor.WHITE + "Скорость" + LegacyColor.GRAY + " - " + LegacyColor.AQUA + LegacyColor.BOLD +"10"+points()))
                && item.getType().equals(Material.FEATHER);
    }

    public void setSpeed(PlayerInventory inv, Player p) {
        ItemStack speed;
        int balance = ((MainPlugin) plugin).points.getPoints(p, PointsType.LANDIO);
        if (balance >= 10) {
            speed = new ItemStack(Material.FEATHER);
            ItemMeta meta = speed.getItemMeta();
            meta.setDisplayName(LegacyColor.WHITE + "Скорость" + LegacyColor.GRAY + " - " + LegacyColor.AQUA + LegacyColor.BOLD +"10"+points());
            speed.setItemMeta(meta);
        } else {
            speed = new ItemStack(Material.BARRIER);
            ItemMeta meta = speed.getItemMeta();
            meta.setDisplayName(LegacyColor.RED + "Скорость" + LegacyColor.GRAY + " - " + LegacyColor.AQUA + LegacyColor.BOLD +"10"+points());
            speed.setItemMeta(meta);
        }

        inv.setItem(0,speed);
    }

    public Land createLand(Player p) {
        Land l = new Land(this,p);
        lands.add(l);
        return l;
    }

    public Land getLand(Player p,boolean force) {
        if (!p.getWorld().getName().equals(world.getName()) && !force)
            return null;
        for (Land l:lands) {
            if (l.player.equals(p)) {
                return l;
            }
        }
        return null;
    }

    public Land getLand(Player p) {
        return getLand(p,false);
    }

    public List<Land> getPlaces(int limit) {
        List<Land> places = new ArrayList<>(lands);
        places.sort((v1, v2) -> v2.getPercent() - v1.getPercent());
        if (places.size() > limit) return places.subList(0,limit);
        return places;
    }

    @Override
    public String getName() {
        return "landio";
    }

    @Override
    public Process getProcess(Player player) {
        return null;
    }

    @Override
    public Process getProcess(World world) {
        return null;
    }

    @Override
    public boolean joinPlayer(Player player) {
        if (Minigames.inMinigame(player)) return false;
        return MainPlugin.me.worlds.teleport(player, world.getName());
    }

    @Override
    public boolean joinToFriend(Player player, Player friend) {
        if (Minigames.inMinigame(player)) return false;
        if (!friend.getWorld().equals(world)) return false;
        return MainPlugin.me.worlds.teleport(player, world.getName());
    }

    @Override
    public boolean quitToHub(Player player) {
        return MainPlugin.me.worlds.teleport(player, "hub");
    }

    @Override
    public boolean hasPlayer(Player player) {
        return world.getPlayers().contains(player);
    }

    @Override
    public ScoreMenu updateScoreboard(Player p, ScoreMenu scoreboard) {
        Land land = getLand(p);

        if (land == null) return scoreboard;
        scoreboard.set(LegacyColor.GRAY + "Ланд.ио");
        scoreboard.set("");
        scoreboard.set(LegacyColor.GOLD + "Ранг: " + LegacyColor.WHITE + MainPlugin.me.points.getRankSymbol(MainPlugin.me.points.getRank(p, PointsType.LANDIO)));
        scoreboard.set(LegacyColor.DARK_AQUA + "Жетоны: " + LegacyColor.AQUA + MainPlugin.me.points.getPoints(p, PointsType.LANDIO)+points(p));
        scoreboard.set("");

        List<Land> places = MainPlugin.me.landio.getPlaces(5);

        for (int i = 0; i < 5; i++) {
            if (places.size() > i) {
                Land l = places.get(i);
                scoreboard.set(LegacyColor.GOLD +(i+1)+". "+ LegacyColor.GRAY +l.player.getName()+" "+ LegacyColor.WHITE +l.getPercent()+"%");
            } else {
                scoreboard.set(LegacyColor.GOLD +(i+1)+". "+ LegacyColor.GRAY +"... "+ LegacyColor.WHITE +"0%");
            }
        }

        if (!places.contains(land)) {
            scoreboard.set("");
            scoreboard.set(LegacyColor.GOLD + land.getPlace() + ". " + LegacyColor.GRAY + p.getName() + " " + LegacyColor.WHITE + land.getPercent() + "%");
        }

        if (land.spectator) {
            scoreboard.set("");
            scoreboard.set(LegacyColor.GRAY + "Выйти в хаб: /hub");
        }

        return scoreboard;
    }

    @Override
    public void sendMenu(Player player) {
        MainPlugin.me.menu.genDefaultHubMainMenu(player);
    }

    @Override
    public int getMaxProcessOnline() {
        return world.getPlayerCount();
    }

    @Override
    public int getTotalOnline() {
        return world.getPlayerCount();
    }
}
