package ru.themixray.mainplugin.minigames.colorbattle;

import com.xxmicloxx.NoteBlockAPI.model.*;
import net.kyori.adventure.text.Component;
import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Sound;
import org.bukkit.*;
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
import org.bukkit.scheduler.BukkitRunnable;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.event.WorldPreTeleportEvent;
import ru.themixray.mainplugin.minigames.abc.Minigame;
import ru.themixray.mainplugin.minigames.abc.Minigames;
import ru.themixray.mainplugin.minigames.abc.points.PointsType;
import ru.themixray.mainplugin.scoreboard.ScoreMenu;
import ru.themixray.mainplugin.util.*;
import ru.themixray.mainplugin.util.*;
import ru.themixray.mainplugin.util.menu.ButtonMenu;

import java.io.File;
import java.nio.file.Paths;
import java.util.*;

import static ru.themixray.mainplugin.util.Icons.money;
import static ru.themixray.mainplugin.util.Icons.points;
import static ru.themixray.mainplugin.util.SendLog.focus;
import static ru.themixray.mainplugin.util.SendLog.sendError;
import static ru.themixray.mainplugin.util.SomeUtil.randint;

public class ColorbattleMinigame implements Listener, Minigame {
    public JavaPlugin plugin;
    public FileConfiguration file;
    public List<ColorbattleWorld> worlds;
    public List<ColorbattleProcess> processes;
    public Song[] songs;
    public List<Picture> pictures;

    public static final int norm_players = 8;
    public static final int max_players = 16;

    public ColorbattleMinigame(JavaPlugin plugin) {
        this.plugin = plugin;
        ConfigReader conf = new ConfigReader(plugin,"./", "colorbattle.yml");
        conf.saveDefaultConfig();
        file = conf.getConfig();

        File dir = Paths.get(plugin.getDataFolder().getPath(),"pictures").toFile();

        pictures = new ArrayList<>();
        for (File f : dir.listFiles())
            pictures.add(new Picture(f));

        worlds = new ArrayList<>();
        Map<String,Object> wmsv = file.getValues(false);
        for (Map.Entry<String,Object> m:wmsv.entrySet())
            worlds.add(new ColorbattleWorld(this, m.getKey(),(MemorySection)m.getValue()));

        processes = new ArrayList<>();

        Minigames.registerMinigame(this);

        Bukkit.getServer().getPluginManager()
                .registerEvents(this, plugin);

        MainPlugin.me.onDisable.add(()->{
            for (ColorbattleProcess p:new ArrayList<>(processes)) p.delete();
        });

        songs = MainPlugin.me.tntrun.songs;
    }

    @EventHandler
    public void onPickup(EntityPickupItemEvent e) {
        LivingEntity entity = e.getEntity();
        if (entity instanceof Player) {
            Player player = (Player) entity;
            ItemStack item = e.getItem().getItemStack();
            ColorbattleProcess p = getProcess(player);
            if (p != null) {
                if (item.getType().equals(Material.IRON_NUGGET) && item.getItemMeta() != null &&
                        ((net.kyori.adventure.text.TextComponent) item.getItemMeta().displayName()).content().equals("Жетон")) {
                    MainPlugin.me.points.plusPoints(player, PointsType.COLORBATTLE,1);
                    player.playSound(player.getLocation(),Sound.ENTITY_EXPERIENCE_ORB_PICKUP,1,1);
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
        ColorbattleProcess p = getProcess(pl);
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
        ColorbattleProcess p = getProcess(pl);
        if (p != null) {
            p.quit(pl,true);
        }
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent e) {
        Player pl = e.getEntity();
        ColorbattleProcess p = getProcess(pl);
        if (p != null) p.death(pl);
    }

    @EventHandler
    public void onFood(FoodLevelChangeEvent e) {
        Player pl = (Player)e.getEntity();
        ColorbattleProcess p = getProcess(pl);
        if (p != null) {
            e.setCancelled(true);
        }
    }

    @EventHandler
    public void onDamage(EntityDamageEvent e) {
        if (e.getEntity() instanceof Player) {
            Player pl = (Player) e.getEntity();
            ColorbattleProcess p = getProcess(pl);
            if (p != null) e.setCancelled(true);
        }
    }

    @EventHandler
    public void onBreak(BlockBreakEvent e) {
        Player pl = e.getPlayer();
        ColorbattleProcess p = getProcess(pl);
        if (p != null) e.setCancelled(true);
    }

    @EventHandler
    public void onPlace(BlockCanBuildEvent e) {
        Player pl = e.getPlayer();
        ColorbattleProcess p = getProcess(pl);
        if (p != null) e.setBuildable(false);
    }

    @EventHandler
    public void onWorldTP(WorldPreTeleportEvent e) {
        Player pl = e.getPlayer();
        ColorbattleProcess p = getProcess(pl);
        if (p != null) {
            if (!p.isStarted() || p.getPlayer(pl) != null && p.getPlayer(pl).dead) p.quit(pl,false);
            else if (p.getPlayer(pl) != null && !p.getPlayer(pl).dead) {p.death(pl); p.quit(pl,false);}
        }
    }

    @EventHandler
    public void onMove(PlayerMoveEvent e) {
        Player pl = e.getPlayer();
        ColorbattleProcess p = getProcess(pl);
        if (p != null) {
            if (p.prop.kill_y == e.getTo().getBlockY() ||
                    !p.prop.limits.contains(e.getTo().toVector())) {
                if (p.started && !p.finished) {
                    if (!p.getPlayer(pl).dead && !p.getPlayer(pl).left) {
                        p.death(pl);
                    }
                } else if (!p.started) {
                    p.respawn(pl);
                }
            }
        }
    }

    @Override
    public boolean joinPlayer(Player p) {
        if (Minigames.inMinigame(p)) return false;

        for (ColorbattleProcess sp:processes)
            if (sp.joinPlayer(p))
                return true;

        ColorbattleProcess sgp = new ColorbattleProcess(this,
                worlds.get(randint(0,worlds.size()-1)));
        processes.add(sgp);
        return sgp.joinPlayer(p);
    }
    
    public ColorbattleProcess getProcess(World w) {
        for (ColorbattleProcess s:processes) 
            if (s.getWorld().equals(w))
                return s;
        return null;
    }

    public ColorbattleProcess getProcess(Player p) {
        for (ColorbattleProcess sp : processes) {
            for (ColorbattlePlayer pl : sp.getPlayers()) {
                if (pl.isLeft()) return null;
                if (pl.uuid.equals(p.getUniqueId())) {
                    return sp;
                }
            }
        }
        return null;
    }

    @Override
    public boolean joinToFriend(Player player, Player friend) {
        if (Minigames.inMinigame(player)) return false;

        ColorbattleProcess process = getProcess(friend);
        return process != null && process.joinPlayer(player);
    }

    @Override
    public boolean quitToHub(Player player) {
        ColorbattleProcess process = getProcess(player);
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
        ColorbattleProcess process = getProcess(p);

        scoreboard.set(LegacyColor.GRAY + "Колорбаттл");
        scoreboard.set("");
        scoreboard.set(LegacyColor.GOLD + "Ранг: " + LegacyColor.WHITE + MainPlugin.me.points.getRankSymbol(MainPlugin.me.points.getRank(p, PointsType.COLORBATTLE)));
        scoreboard.set(LegacyColor.DARK_AQUA + "Жетоны: " + LegacyColor.AQUA + MainPlugin.me.points.getPoints(p, PointsType.COLORBATTLE)+points(p));
        if (process.started) {
            scoreboard.set(LegacyColor.DARK_GREEN + "Сложность: " + LegacyColor.GREEN + ((int)process.difficulty)+"%");
            scoreboard.set("");
            int c0 = 0;
            for (ColorbattlePlayer pl : process.players)
                if (!pl.dead && !pl.left) c0++;
            scoreboard.set(LegacyColor.YELLOW + c0 + LegacyColor.GOLD + " / " +
                    LegacyColor.YELLOW + process.players.size() + LegacyColor.GOLD + " игроков");
        } else {
            scoreboard.set("");
            scoreboard.set(LegacyColor.YELLOW + process.players.size() + LegacyColor.GOLD + " / " +
                    LegacyColor.YELLOW + ColorbattleMinigame.max_players + LegacyColor.GOLD + " игроков");
            scoreboard.set("");
            scoreboard.set(LegacyColor.GRAY + "Выйти в хаб: /hub");
        }
        return scoreboard;
    }

    @Override
    public void sendMenu(Player player) {
        ButtonMenu menu = new ButtonMenu("Меню "+ LegacyColor.GRAY +"колорбаттла",3,plugin);

        menu.add((p) -> {
                    ColorbattleProcess pin = getProcess(p);
                    if (pin.finished||!pin.started) {
                        pin.quit(p,true);
                    } else {
                        sendError(p,"нет");
                    }
                    return true;
                },new ItemStack(Material.NETHER_STAR),4,1,
                LegacyColor.YELLOW +"Хаб", LegacyColor.GOLD +"Телепортироваться в хаб");

        menu.add((p) -> {
            ColorbattleProcess pin = getProcess(p);
            if (!pin.started && pin.getPlayersNonLeft().size() >= 2) {
                if (p.hasPermission("mainplugin.start_minigame")) {
                    pin.start();
                } else if (MainPlugin.me.points.getPoints(p, PointsType.COLORBATTLE) >= 5){
                    MainPlugin.me.points.minusPoints(p, PointsType.COLORBATTLE, 5);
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
        for (ColorbattleProcess process : processes) {
            if (!process.isStarted()) continue;
            int now = process.getPlayers(true, false).size();
            if (now > max) max = now;
        }
        return max;
    }

    @Override
    public int getTotalOnline() {
        int online = 0;
        for (ColorbattleProcess process : processes) {
            if (!process.isStarted()) continue;
            online += process.getPlayers(true, false).size();
        }
        return online;
    }

    @Override
    public String getName() {
        return "colorbattle";
    }

    public void sendActionBarTitle(Player p,String t) {
        p.spigot().sendMessage(ChatMessageType.ACTION_BAR,new TextComponent(t));
    }

    public boolean isDoubleJump(ItemStack item) {
        return item != null && item.getItemMeta() != null && item.getItemMeta().getDisplayName().equals(
                LegacyColor.GREEN + "Двойной прыжок" + LegacyColor.GRAY + " - " + LegacyColor.AQUA + LegacyColor.BOLD +"20"+points())
                && item.getType().equals(Material.SLIME_BALL);
    }

    public void setDoubleJump(PlayerInventory inv,Player p) {
        ItemStack speed;
        int balance = MainPlugin.me.points.getPoints(p, PointsType.COLORBATTLE);
        if (balance >= 20) {
            speed = new ItemStack(Material.SLIME_BALL);
            ItemMeta meta = speed.getItemMeta();
            meta.setDisplayName(LegacyColor.GREEN + "Двойной прыжок" + LegacyColor.GRAY + " - " + LegacyColor.AQUA + LegacyColor.BOLD +"20"+points());
            speed.setItemMeta(meta);
        } else {
            speed = new ItemStack(Material.BARRIER);
            ItemMeta meta = speed.getItemMeta();
            meta.setDisplayName(LegacyColor.RED + "Двойной прыжок" + LegacyColor.GRAY + " - " + LegacyColor.AQUA + LegacyColor.BOLD +"20"+points());
            speed.setItemMeta(meta);
        }

        inv.setItem(0,speed);
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent e) {
        Player pl = e.getPlayer();
        ColorbattleProcess p = getProcess(pl);
        if (p != null) {
            if (p.started) {
                if (isDoubleJump(e.getItem()) && pl.getCooldown(Material.SLIME_BALL) <= 0) {
                    MainPlugin.me.points.minusPoints(pl, PointsType.COLORBATTLE, 20);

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
                    setDoubleJump(pl.getInventory(),pl);
                }
            }
        }
    }

    @EventHandler
    public void onSwap(PlayerSwapHandItemsEvent e) {
        Player pl = e.getPlayer();
        ColorbattleProcess p = getProcess(pl);
        if (p != null) {
            if (p.started) {
                e.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onItemMove(InventoryDragEvent e) {
        Player pl = (Player) e.getWhoClicked();
        ColorbattleProcess p = getProcess(pl);
        if (p != null) {
            if (p.started) {
                if (isDoubleJump(e.getOldCursor()) ||
                        e.getOldCursor().getType().equals(Material.BARRIER) ||
                        e.getInventorySlots().contains(4)) e.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onItemClick(InventoryClickEvent e) {
        Player pl = (Player) e.getWhoClicked();
        ColorbattleProcess p = getProcess(pl);
        if (p != null) {
            if (p.started) {
                if (e.getCurrentItem() == null ||
                        e.getCurrentItem().getType().equals(Material.BARRIER) ||
                        isDoubleJump(e.getCurrentItem()) ||
                        e.getSlot() == 4)
                    e.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onItemDrop(PlayerDropItemEvent e) {
        Player pl = e.getPlayer();
        ColorbattleProcess p = getProcess(pl);
        if (p != null) {
            if (p.started) {
                e.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent e) {
        for (int i = 0; i < e.getDrops().size(); i++) {
            if (isDoubleJump(e.getDrops().get(i))) {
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
