package ru.themixray.mainplugin.pose;

import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.Bisected;
import org.bukkit.block.data.type.*;
import org.bukkit.command.CommandExecutor;
import org.bukkit.entity.*;
import org.bukkit.entity.Entity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerToggleSneakEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.event.entity.EntityDismountEvent;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.event.PlayerSitEvent;
import ru.themixray.mainplugin.minigames.abc.Minigames;
import ru.themixray.mainplugin.util.SendLog;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.bukkit.Bukkit.getPlayer;
import static org.bukkit.Bukkit.getServer;

public class PoseListener implements Listener {
    private JavaPlugin plugin;
//    public Map<String,layEntry> layers;
    public Map<String,ArmorStand> chairs;
    public Map<String,Location> was_loc;
    public CommandExecutor sit_cmd;
    public CommandExecutor lay_cmd;

    public PoseListener(JavaPlugin plugin) {
        this.plugin = plugin;

//        layers = new HashMap<>();
        chairs = new HashMap<>();
        was_loc = new HashMap<>();

        sit_cmd = new SitCommand(this);
        plugin.getCommand("sit").setExecutor(sit_cmd);

        lay_cmd = new LayCommand(this);
        plugin.getCommand("lay").setExecutor(lay_cmd);

        MainPlugin.me.onDisable.add(()->{
            for(Player p:getServer().getOnlinePlayers())unsit(p);
        });

        Bukkit.getPluginManager().registerEvents(this,plugin);
    }

    public void sit(Player player) {
        if (inMinigame(player)) {
            SendLog.sendError(player, "Вы не можете использовать "+SendLog.focus("/sit")+" тут!");
            return;
        }
        if (player.isSneaking()) return;
        if (player.getLocation().add(0,-1,0).getBlock().getType().isAir()) return;

        Location l = player.getLocation().clone();

        Block thb = player.getLocation().getBlock();
        if (thb.getBlockData() instanceof GlassPane ||
            thb.getBlockData() instanceof Fence ||
            thb.getBlockData() instanceof Gate ||
            thb.getBlockData() instanceof Wall ||
            thb.getType().equals(Material.IRON_BARS)) return;

        ArmorStand e = player.getWorld()
                .spawn(player.getLocation().add(0,-0.2,0),
                        ArmorStand.class,(ArmorStand a)->{
                            a.setCustomName("SITARROW");
                            a.setCustomNameVisible(false);
                            a.setVisible(false);
                            a.setAI(false);
                            a.setGravity(false);
                            a.setSilent(true);
                            a.setTicksLived(999999999);
                            a.setCanPickupItems(false);
                            a.setArrowCooldown(0);
                            a.setCollidable(false);
                            a.setInvulnerable(true);
                            a.setSmall(true);
                            a.setMarker(true);
                            a.setPersistent(true);
                        });

        e.addPassenger(player);

        chairs.put(player.getName(),e);

        Bukkit.getPluginManager().callEvent(new PlayerSitEvent(player,e,l));
    }

    public void sit(Player player,Location loc) {
        if (inMinigame(player)) return;
        if (player.isSneaking()) return;
        Location block_loc = loc.getBlock().getLocation().add(0.5,0,0.5);
        BlockFace facing = ((Stairs)block_loc.getBlock().getBlockData()).getFacing();
        if (facing.equals(BlockFace.SOUTH)) block_loc.setYaw(180);
        else if (facing.equals(BlockFace.NORTH)) block_loc.setYaw(0);
        else if (facing.equals(BlockFace.EAST)) block_loc.setYaw(90);
        else if (facing.equals(BlockFace.WEST)) block_loc.setYaw(-90);

        ArmorStand e = player.getWorld()
                .spawn(block_loc.add(0,0.3,0),
                ArmorStand.class,(ArmorStand a)->{
                    a.setCustomName("SITARROW");
                    a.setCustomNameVisible(false);
                    a.setVisible(false);
                    a.setAI(false);
                    a.setGravity(false);
                    a.setSilent(true);
                    a.setTicksLived(999999999);
                    a.setCanPickupItems(false);
                    a.setArrowCooldown(0);
                    a.setCollidable(false);
                    a.setInvulnerable(true);
                    a.setSmall(true);
                    a.setMarker(true);
                    a.setPersistent(true);
                });

        e.addPassenger(player);

        chairs.put(player.getName(),e);
    }

    public void unsit(Player p) {
        for (String k: chairs.keySet()) {
            if (k.equals(p.getName())) {
                ArmorStand a = chairs.get(k);
                a.removePassenger(p);
                Location ldm = a.getLocation().getBlock()
                        .getLocation().add(0.5,1,0.5);
                new BukkitRunnable() {
                    public void run() {
                        ldm.setYaw(p.getLocation().getYaw());
                        ldm.setPitch(p.getLocation().getPitch());
                        p.teleport(ldm);
                    }
                }.runTaskLater(plugin,1);
                a.remove();
                chairs.remove(k);
                break;
            }
        }
    }

    public boolean isSit(Player player) {
        for (String k: chairs.keySet()) {
            if (k.equals(player.getName())) {
                return true;
            }
        }
        return false;
    }

//    public class layEntry {
//        public final EntityPlayer entityPlayer;
//        public final DataWatcher dataWatcher;
//
//        public layEntry(EntityPlayer entityPlayer,
//                        DataWatcher dataWatcher) {
//            this.entityPlayer = entityPlayer;
//            this.dataWatcher = dataWatcher;
//        }

//        public void show(Player receiver) {
//            ((CraftPlayer) receiver).getHandle().c
//                    .a(new PacketPlayOutSpawnEntity(entityPlayer));
//            ((CraftPlayer) receiver).getHandle().c.a(
//                new PacketPlayOutEntityMetadata(entityPlayer.ag, dataWatcher, true));
//        }
//    }

    @EventHandler
    public void onDismount(EntityDismountEvent event) {
        if (event.getEntity() instanceof Player) {
            for (String k : chairs.keySet()) {
                if (chairs.get(k).getUniqueId().equals(
                        event.getDismounted().getUniqueId())) {
                    unsit(getPlayer(k));
                    return;
                }
            }
        }
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent e) {
        if (e.getAction() == Action.RIGHT_CLICK_BLOCK) {
            Player p = e.getPlayer();
            if (p.getInventory().getItemInMainHand().getType().isAir()) {
                Block b = e.getClickedBlock();
                if (b != null && b.getBlockData() instanceof Stairs) {
                    Stairs s = (Stairs) b.getBlockData();
                    if (s.getHalf() == Bisected.Half.BOTTOM) {
                        if (!inMinigame(p)) {
                            if (!isSit(p)) {
                                if (b.getY()-1 <= p.getLocation().getBlockY() &&
                                    b.getY()+1 >= p.getLocation().getBlockY()) {
                                    Location loc = e.getClickedBlock().getLocation();
                                    loc.setX(loc.getX() + 0.5);
                                    loc.setY(loc.getY() + 0.5);
                                    loc.setZ(loc.getZ() + 0.5);
                                    loc.setYaw(p.getLocation().getYaw());
                                    loc.setPitch(p.getLocation().getPitch());
                                    if (b.getLocation().add(0,1,0).getBlock().getType().equals(Material.AIR)) {
                                        sit(p, loc);
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    public boolean inMinigame(Player p) {
        return Minigames.inMinigame(p);
    }

    @EventHandler
    public void onInteractEntity(PlayerInteractAtEntityEvent event) {
        Entity crd = event.getRightClicked();
        Player p = event.getPlayer();
        if (p.getGameMode().equals(GameMode.CREATIVE) || p.getGameMode().equals(GameMode.SURVIVAL)) {
            if (crd != null && !event.isCancelled()) {
                if (p.getWorld().getName().endsWith("hub")) {
                    if (p.getInventory().getItemInMainHand().getType().isAir()) {
                        if (!List.of(new EntityType[]{
                                EntityType.ITEM_FRAME,
                                EntityType.PAINTING,
                                EntityType.ARROW,
                                EntityType.AREA_EFFECT_CLOUD,
                                EntityType.ITEM,
                                EntityType.DRAGON_FIREBALL,
                                EntityType.ENDER_PEARL,
                                EntityType.END_CRYSTAL,
                                EntityType.FISHING_BOBBER,
                                EntityType.FIREBALL,
                                EntityType.FIREWORK_ROCKET,
                                EntityType.FALLING_BLOCK,
                                EntityType.MINECART,
                                EntityType.COMMAND_BLOCK_MINECART,
                                EntityType.FURNACE_MINECART,
                                EntityType.HOPPER_MINECART,
                                EntityType.TNT_MINECART,
                                EntityType.SPAWNER_MINECART,
                                EntityType.EGG,
                                EntityType.LIGHTNING_BOLT,
                                EntityType.EXPERIENCE_ORB,
                                EntityType.SMALL_FIREBALL,
                                EntityType.SNOWBALL,
                                EntityType.SPLASH_POTION,
                                EntityType.SPECTRAL_ARROW,
                                EntityType.EXPERIENCE_BOTTLE,
                                EntityType.UNKNOWN
                        }).contains(crd.getType())) {
                            if (!inMinigame(p)) {
                                if (crd.getPassengers().size() == 0) {
                                    crd.addPassenger(p);
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    @EventHandler
    public void onDamage(EntityDamageByEntityEvent e) {
        Entity crd = e.getDamager();
        Entity p = e.getEntity();
        if (crd != null)
            if (crd.getPassengers().contains(p))
                crd.removePassenger(p);
    }

    @EventHandler
    public void onShift(PlayerToggleSneakEvent e) {
        Player p = e.getPlayer();
        if (e.isSneaking())
            for (Entity en:p.getPassengers())
                p.removePassenger(en);
    }

    @EventHandler
    public void onLeave(PlayerQuitEvent e) {
        unsit(e.getPlayer());
    }
}
