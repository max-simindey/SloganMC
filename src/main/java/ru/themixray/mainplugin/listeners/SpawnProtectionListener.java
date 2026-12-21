package ru.themixray.mainplugin.listeners;

import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockCanBuildEvent;
import org.bukkit.event.block.BlockPistonExtendEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.ExplosionPrimeEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.player.PlayerBucketEmptyEvent;
import org.bukkit.event.player.PlayerBucketFillEvent;
import org.bukkit.event.player.PlayerTakeLecternBookEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import ru.themixray.mainplugin.util.ConfigReader;

import java.util.List;
import java.util.Objects;

import static org.bukkit.Bukkit.getWorld;
import static ru.themixray.mainplugin.util.SendLog.sendError;

public class SpawnProtectionListener implements Listener {
    public JavaPlugin plugin;
    public final List<Location> lszv;
    public FileConfiguration file;
    public ConfigReader conf;

    public SpawnProtectionListener(JavaPlugin plugin) {
        this.plugin = plugin;
        this.conf = new ConfigReader(this.plugin, "./", "spawn.yml");
        this.conf.saveDefaultConfig();
        this.file = conf.getConfig();
        lszv = lsz();
        plugin.getServer().getPluginManager().registerEvents(this, plugin);
    }

    public List<Location> getLszvClone() {
        return List.of(lszv.get(0).clone(),lszv.get(1).clone());
    }

    @EventHandler
    public void onTNTActivate(ExplosionPrimeEvent event) {
        List<Location> zwtntr = getLszvClone();
        zwtntr.get(0).setX(zwtntr.get(0).getX() - event.getRadius() - 2);
        zwtntr.get(0).setZ(zwtntr.get(0).getZ() - event.getRadius() - 2);
        zwtntr.get(1).setX(zwtntr.get(1).getX() + event.getRadius() + 2);
        zwtntr.get(1).setZ(zwtntr.get(1).getZ() + event.getRadius() + 2);
        event.setCancelled(inZone(event.getEntity().getLocation(), zwtntr));
    }

    @EventHandler
    public void onDamage(EntityDamageByEntityEvent event) {
        if (event.getDamager() instanceof Player) {
            Player pd = (Player) event.getDamager();
            ItemStack ipd = pd.getInventory().getItemInMainHand();
            if (pd.hasPermission("mainplugin.use_adminstick") &&
                    ipd.getType() == Material.STICK && Objects.equals(
                    ipd.getItemMeta().getDisplayName(), "палка-убивалка")) {
                event.getEntity().remove();
                return;
            }
        }
        if (inPrivate(event.getEntity())) {
            if (!(event.getEntity() instanceof Player)) {
                boolean cancel = true;
                Entity damager = event.getDamager();
                if (damager instanceof Player) {
                    Player pdr = (Player) event.getDamager();
                    if (!pdr.isOp() || pdr.getGameMode() == GameMode.SURVIVAL) {
                        pdr.damage(event.getFinalDamage());
                        sendError(pdr,"Тут нельзя бить животных!");
                    } else {
                        cancel = false;
                    }
                }
                event.setCancelled(cancel);
            } else if (event.getDamager() instanceof Monster) {
                ((Monster) event.getDamager()).damage(event.getFinalDamage());
                event.setCancelled(true);
            } else if (event.getDamager() instanceof Arrow) {
                Damageable damager = (Damageable) ((Arrow) event.getDamager()).getShooter();
                Entity damaged = event.getEntity();
                if (damager instanceof Player) {
                    if (!(damaged instanceof Player)) {
                        Player pdr = (Player) damager;
                        if (!pdr.isOp() || pdr.getGameMode() == GameMode.SURVIVAL) {
                            pdr.damage(event.getFinalDamage());
                            sendError(pdr,"Тут нельзя бить животных!");
                            event.setCancelled(true);
                        } else {
                            event.setCancelled(false);
                        }
                    }
                } else if (damager instanceof Monster) {
                    damager.damage(event.getFinalDamage());
                    event.setCancelled(true);
                }
            }
        }
    }

    @EventHandler
    public void onArrowHit(ProjectileHitEvent event) {
        try {
            if (List.of("test", "hub").contains(event.getEntity().getWorld().getName())) {
                Arrow arrow = (Arrow) event.getEntity();
                Player player = ((Player) arrow.getShooter());
                String name = player.getInventory()
                        .getItemInMainHand()
                        .getItemMeta()
                        .getDisplayName();
                if (Objects.equals(name, "лук-телепортатор")) {
                    if (event.getHitBlock() != null) {
                        Location loc = arrow.getLocation();
                        loc.setDirection(player.getLocation().getDirection());
                        player.teleport(loc);
                        event.setCancelled(true);
                    } else if (event.getHitEntity() != null) {
                        Location loc = player.getLocation();
                        player.teleport(event.getHitEntity().getLocation());
                        event.getHitEntity().teleport(loc);
                        event.setCancelled(true);
                    }
                }
            }
        } catch (Exception exc) {
        }
    }

    @EventHandler
    public void onLecternBookTake(PlayerTakeLecternBookEvent event) {
        if (!event.getPlayer().isOp() ||
                event.getPlayer().getGameMode()
                        == GameMode.SURVIVAL) {
            if (inPrivate(event.getLectern().getLocation())) {
                sendError(event.getPlayer(),"Нельзя забирать эту книгу!");
                event.getPlayer().damage(1);
                event.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        if (!event.getPlayer().isOp() ||
                event.getPlayer().getGameMode()
                        == GameMode.SURVIVAL) {
            if (inPrivate(event.getBlock())) {
                sendError(event.getPlayer(),"Нельзя тут ломать блоки!");
                event.getPlayer().damage(1);
                event.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onBlockPlace(BlockPlaceEvent event) {
        if (!event.getPlayer().isOp() ||
                event.getPlayer().getGameMode()
                        == GameMode.SURVIVAL) {
            if (inPrivate(event.getBlock())) {
                sendError(event.getPlayer(),"Нельзя тут ставить блоки!");
                event.getPlayer().damage(1);
                event.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onBlockPlace(BlockCanBuildEvent e) {
        if (!e.getPlayer().isOp() ||
                e.getPlayer().getGameMode()
                        == GameMode.SURVIVAL) {
            if (inPrivate(e.getBlock())) {
                e.setBuildable(false);
            }
        }
    }

    @EventHandler
    public void onPistonMove(BlockPistonExtendEvent event) {
        for (Block b : event.getBlocks()) {
            if (inPrivate(b.getLocation())) {
                event.getBlock().setType(Material.AIR);
                event.setCancelled(true);
                break;
            }
        }
    }

    @EventHandler
    public void onPourBucket(PlayerBucketEmptyEvent event) {
        if (!event.getPlayer().isOp() ||
                event.getPlayer().getGameMode()
                        == GameMode.SURVIVAL) {
            List<Location> zwtntr = getLszvClone();
            zwtntr.get(0).setX(zwtntr.get(0).getX() - 17);
            zwtntr.get(0).setZ(zwtntr.get(0).getZ() - 17);
            zwtntr.get(1).setX(zwtntr.get(1).getX() + 17);
            zwtntr.get(1).setZ(zwtntr.get(1).getZ() + 17);
            if (inPrivate(event.getBlock())) {
                sendError(event.getPlayer(),"Нельзя тут разливать жидкости!");
                event.getPlayer().damage(1);
                event.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onFillBucket(PlayerBucketFillEvent event) {
        if (!event.getPlayer().isOp() ||
                event.getPlayer().getGameMode()
                        == GameMode.SURVIVAL) {
            if (inPrivate(event.getBlock().getLocation())) {
                sendError(event.getPlayer(),"Нельзя тут забирать жидкости!");
                event.getPlayer().damage(1);
                event.setCancelled(true);
            }
        }
    }

    private List<Location> lsz() {
        World w = getWorld(file.getString("world"));
        Location loc1 = new Location(w,
                file.getInt("zone.pos1.x"),
                file.getInt("zone.pos1.y"),
                file.getInt("zone.pos1.z"));
        Location loc2 = new Location(w,
                file.getInt("zone.pos2.x"),
                file.getInt("zone.pos2.y"),
                file.getInt("zone.pos2.z"));
        int x1 = loc1.getBlockX();
        int y1 = loc1.getBlockY();
        int z1 = loc1.getBlockZ();
        int x2 = loc2.getBlockX();
        int y2 = loc2.getBlockY();
        int z2 = loc2.getBlockZ();
        int xn, yn, zn, xx, yx, zx;
        if (x1 > x2) {
            xn = x2;
            xx = x1;
        } else {
            xn = x1;
            xx = x2;
        }
        if (y1 > y2) {
            yn = y2;
            yx = y1;
        } else {
            yn = y1;
            yx = y2;
        }
        if (z1 > z2) {
            zn = z2;
            zx = z1;
        } else {
            zn = z1;
            zx = z2;
        }
        return List.of(
            new Location(w, xn - 30, -70, zn - 30),
            new Location(w, xx + 30, 360, zx + 30));
    }

    private boolean inZone(Location pos, List<Location> zone) {
        return zone.get(0).getWorld().equals(pos.getWorld()) &&
                pos.getX() >= zone.get(0).getX() &&
                pos.getX() <= zone.get(1).getX() &&
                pos.getY() >= zone.get(0).getY() &&
                pos.getY() <= zone.get(1).getY() &&
                pos.getZ() >= zone.get(0).getZ() &&
                pos.getZ() <= zone.get(1).getZ();
    }
    private boolean inPrivate(Location pos) {
        return inZone(pos, getLszvClone());
    }
    private boolean inPrivate(Entity pos) {
        return inZone(pos.getLocation(), getLszvClone());
    }
    private boolean inPrivate(Block pos) {
        return inZone(pos.getLocation(), getLszvClone());
    }
}
