package ru.themixray.mainplugin.worlds;

import com.destroystokyo.paper.event.entity.CreeperIgniteEvent;
import io.papermc.paper.advancement.AdvancementDisplay;
import io.papermc.paper.event.entity.EntityMoveEvent;
import io.papermc.paper.event.player.PlayerFlowerPotManipulateEvent;
import io.papermc.paper.event.player.PlayerOpenSignEvent;
import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.chat.TranslatableComponent;
import org.bukkit.*;
import org.bukkit.advancement.AdvancementProgress;
import org.bukkit.block.data.type.Snow;
import org.bukkit.block.data.type.TrapDoor;
import org.bukkit.configuration.MemorySection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.*;
import org.bukkit.event.entity.*;
import org.bukkit.event.hanging.HangingBreakByEntityEvent;
import org.bukkit.event.hanging.HangingPlaceEvent;
import org.bukkit.event.player.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.commands.BuildersCommand;
import ru.themixray.mainplugin.event.WorldPreTeleportEvent;
import ru.themixray.mainplugin.event.WorldTeleportEvent;
import ru.themixray.mainplugin.listeners.SavesManager;
import ru.themixray.mainplugin.util.ConfigReader;
import ru.themixray.mainplugin.util.LegacyColor;

import java.util.*;

import static ru.themixray.mainplugin.privileges.RolesManager.updatePermissions;

public class WorldsManager implements Listener {
    private JavaPlugin plugin;
    public List<WorldSection> worlds = new ArrayList<>();
    public List<String> temp_worlds = new ArrayList<>();

    public WorldsManager(JavaPlugin plugin) {
        this.plugin = plugin;
        plugin.getServer().getPluginManager().registerEvents(this,plugin);

        ConfigReader conf = new ConfigReader(plugin,
                "./","worlds.yml");
        conf.saveDefaultConfig();
        FileConfiguration file = conf.getConfig();

        Map<String,Object> values = file.getValues(false);
        for (String k:values.keySet()) {
            MemorySection section = (MemorySection) values.get(k);
            List<WorldInfo> lw = new ArrayList<>();
            Map<String,Object> vlw = ((MemorySection)section.get("worlds")).getValues(false);
            for (String k1:vlw.keySet()) {
                MemorySection s1 = (MemorySection) vlw.get(k1);
                if (s1.contains("yaw") && s1.contains("pitch")) {
                    lw.add(new WorldInfo(k1,
                            s1.getDouble("x"),
                            s1.getDouble("y"),
                            s1.getDouble("z"),
                            (float)s1.getDouble("yaw"),
                            (float)s1.getDouble("pitch")));
                } else {
                    lw.add(new WorldInfo(k1,
                            s1.getDouble("x"),
                            s1.getDouble("y"),
                            s1.getDouble("z")));
                }
            }
            worlds.add(new WorldSection(k, lw,
                    section.getStringList("permissions"),
                    section.getBoolean("force_teleport"),
                    section.getBoolean("private"),
                    section.getBoolean("force_clear"),
                    section.getString("permission"),
                    section.getString("permission_text"),
                    section.getBoolean("builder_world"),
                    section.getBoolean("advancements"),
                    section.get("link"),
                    section.getInt("void-height",-66)));
        }

        for (Player p:Bukkit.getOnlinePlayers()) startWorld(p);

        for (World w:Bukkit.getWorlds()) {
            WorldSection ws = getSection(w.getName());
            if (ws != null && ws.isAdvancements() && !w.getGameRuleValue(GameRule.ANNOUNCE_ADVANCEMENTS))
                w.setGameRule(GameRule.ANNOUNCE_ADVANCEMENTS, true);
            else if (w.getGameRuleValue(GameRule.ANNOUNCE_ADVANCEMENTS))
                w.setGameRule(GameRule.ANNOUNCE_ADVANCEMENTS, false);
            if (w.getGameRuleValue(GameRule.PLAYERS_SLEEPING_PERCENTAGE) == 100)
                w.setGameRule(GameRule.PLAYERS_SLEEPING_PERCENTAGE, 35);
        }

        new BukkitRunnable() {
            @Override
            public void run() {
                for (World w:Bukkit.getWorlds()) {
                    if (w.getPlayerCount() > 0) {
                        w.setGameRule(GameRule.REDUCED_DEBUG_INFO,
                            w.getGameRuleValue(GameRule.REDUCED_DEBUG_INFO));
                    }
                }
            }
        }.runTaskTimer(plugin,20*5,20*5);
    }

    public static void createWorlds(JavaPlugin plugin) {
        FileConfiguration file = new ConfigReader(plugin,
                "./","worlds.yml").getConfig();
        Map<String,Object> values = file.getValues(false);
        for (String k:values.keySet()) {
            for (String k1 : ((MemorySection) ((MemorySection) values.get(k)).get("worlds")).getKeys(false)) {
                WorldCreator wc = new WorldCreator(k1);
                if (k1.endsWith("_nether"))
                    wc.environment(World.Environment.NETHER);
                else if (k1.endsWith("_end"))
                    wc.environment(World.Environment.THE_END);
                Bukkit.createWorld(wc);
            }
        }
    }

    @EventHandler
    public void onDamage(EntityDamageEvent e) {
        WorldSection s = getSection(e.getEntity().getWorld().getName());
        if (s != null) {
            if (s.isPrivate() && !e.getCause().equals(EntityDamageEvent.DamageCause.VOID)) {
                e.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onMove(PlayerMoveEvent e) {
        WorldSection s = getSection(e.getPlayer().getWorld().getName());
        if (s != null) {
            if (e.getTo().getY() < s.getVoidHeight()) {
                WorldInfo w = getWorld(e.getTo().getWorld().getName());
                if (w != null) e.setTo(w.toLocation());
            }
        }
    }

    @EventHandler
    public void onEntityMove(EntityMoveEvent e) {
        WorldSection s = getSection(e.getEntity().getWorld().getName());
        if (s != null && e.getTo().getY() < s.getVoidHeight() - 10)
            e.getEntity().damage(e.getEntity().getHealth());
    }
    
    @EventHandler
    public void onBoneMeal(BlockFertilizeEvent e) {
        WorldSection s = getSection(e.getBlock().getWorld().getName());
        if (s != null && s.isPrivate() && !e.getPlayer().isOp())
            e.setCancelled(true);
    }

    @EventHandler
    public void onFood(FoodLevelChangeEvent e) {
        WorldSection s = getSection(e.getEntity().getWorld().getName());
        if (s != null && s.isPrivate()) e.setCancelled(true);
    }

    @EventHandler
    public void onBreak(BlockBreakEvent e) {
        Player p = e.getPlayer();
        WorldSection s = getSection(p.getWorld().getName());
        if (s != null && s.isPrivate() && !p.isOp() &&
            (!p.hasPermission("mainplugin.break_worlds"))) {
            if (e.getBlock().getType().equals(Material.SNOW) && p.getWorld().getName().equals("hub")) {
                e.setDropItems(false);
                e.getBlock().getWorld().dropItem(e.getBlock().getLocation(),
                        new ItemStack(Material.SNOWBALL,3*((Snow)e.getBlock().getBlockData()).getLayers()));
            } else {
                e.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onEditSign(PlayerOpenSignEvent e) {
        Player p = e.getPlayer();
        WorldSection s = getSection(p.getWorld().getName());
        if (s != null && s.isPrivate() && !p.isOp() &&
                (!p.hasPermission("mainplugin.break_worlds")))
            e.setCancelled(true);
    }

    @EventHandler
    public void onEditSign(SignChangeEvent e) {
        Player p = e.getPlayer();
        WorldSection s = getSection(e.getBlock().getWorld().getName());
        if (s != null && s.isPrivate() && !p.isOp() &&
                (!p.hasPermission("mainplugin.break_worlds")))
            e.setCancelled(true);
    }

    @EventHandler
    public void onCreeper(CreeperIgniteEvent e) {
        Entity p = e.getEntity();
        WorldSection s = getSection(p.getWorld().getName());
        if (s != null && s.isPrivate() && !p.isOp() &&
                (!p.hasPermission("mainplugin.break_worlds")))
            e.setCancelled(true);
    }

    @EventHandler
    public void onExplode(ExplosionPrimeEvent e) {
        Entity p = e.getEntity();
        WorldSection s = getSection(p.getWorld().getName());
        if (s != null && s.isPrivate()) {
            e.setCancelled(true);
        }
    }

    @EventHandler
    public void onHangingBreak(HangingBreakByEntityEvent e) {
        Entity p = e.getRemover();
        WorldSection s = getSection(p.getWorld().getName());
        if (s != null && s.isPrivate() && !p.isOp() &&
                (!p.hasPermission("mainplugin.break_worlds")))
            e.setCancelled(true);
    }

    @EventHandler
    public void onFlowerPot(PlayerFlowerPotManipulateEvent e) {
        Player p = e.getPlayer();
        WorldSection s = getSection(p.getWorld().getName());
        if (s != null && s.isPrivate() && !p.isOp() &&
                (!p.hasPermission("mainplugin.break_worlds")))
            e.setCancelled(true);
    }

    @EventHandler
    public void onPlace(BlockPlaceEvent e) {
        Player p = e.getPlayer();
        WorldSection s = getSection(p.getWorld().getName());
        if (s != null && s.isPrivate() && !p.isOp() &&
            (!p.hasPermission("mainplugin.break_worlds"))) {
            e.setCancelled(true);
            e.setBuild(false);
        }
    }

    @EventHandler
    public void onPlace(BlockCanBuildEvent e) {
        Player p = e.getPlayer();
        WorldSection s = getSection(p.getWorld().getName());
        if (s != null && s.isPrivate() && !p.isOp() &&
                (!p.hasPermission("mainplugin.break_worlds"))) {
            e.setBuildable(false);
        }
    }

    @EventHandler
    public void onDamage(EntityDamageByEntityEvent e) {
        WorldSection s = getSection(e.getEntity().getWorld().getName());
        if (s != null && s.isPrivate() && !e.getDamager().isOp() &&
            (!e.getDamager().hasPermission("mainplugin.break_worlds"))) e.setCancelled(true);
    }

    @EventHandler
    public void onPourBucket(PlayerBucketEmptyEvent e) {
        Player p = e.getPlayer();
        WorldSection s = getSection(p.getWorld().getName());
        if (s != null && s.isPrivate() && !p.isOp() &&
            (!p.hasPermission("mainplugin.break_worlds"))) e.setCancelled(true);
    }

    @EventHandler
    public void onFillBucket(PlayerBucketFillEvent e) {
        Player p = e.getPlayer();
        WorldSection s = getSection(p.getWorld().getName());
        if (s != null && s.isPrivate() && !p.isOp() &&
            (!p.hasPermission("mainplugin.break_worlds"))) e.setCancelled(true);
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent e) {
        Player p = e.getPlayer();
        WorldSection s = getSection(p.getWorld().getName());
        if (s != null && s.isPrivate() && !p.isOp() &&
                (!p.hasPermission("mainplugin.break_worlds")) && ((e.getClickedBlock() != null &&
                e.getClickedBlock().getBlockData() instanceof TrapDoor &&
                e.getClickedBlock().getLocation().add(0,-1,0).getBlock().getType().equals(Material.LANTERN)) ||
                e.getItem() != null && (e.getItem().getType().name().endsWith("_SHOVEL") ||
                        e.getItem().getType().name().endsWith("_HOE")))) e.setCancelled(true);
    }

    @EventHandler
    public void onArmorStand(PlayerArmorStandManipulateEvent e) {
        Player p = e.getPlayer();
        WorldSection s = getSection(p.getWorld().getName());
        if (s != null && s.isPrivate() && !p.isOp() &&
                (!p.hasPermission("mainplugin.break_worlds"))) e.setCancelled(true);
    }

    @EventHandler
    public void onLecternBookTake(PlayerTakeLecternBookEvent e) {
        Player p = e.getPlayer();
        WorldSection s = getSection(p.getWorld().getName());
        if (s != null && s.isPrivate() && !p.isOp() &&
                (!p.hasPermission("mainplugin.break_worlds"))) e.setCancelled(true);
    }

    @EventHandler
    public void onBreakHanging(HangingBreakByEntityEvent e) {
        Entity en = e.getRemover();
        if (en instanceof Player) {
            Player p = (Player) en;
            WorldSection s = getSection(p.getWorld().getName());
            if (s != null && s.isPrivate() && !p.isOp() &&
                    (!p.hasPermission("mainplugin.break_worlds"))) e.setCancelled(true);
        }
    }

    @EventHandler
    public void onPlaceHanging(HangingPlaceEvent e) {
        Player p = e.getPlayer();
        WorldSection s = getSection(p.getWorld().getName());
        if (s != null && s.isPrivate() && !p.isOp() &&
                (!p.hasPermission("mainplugin.break_worlds"))) e.setCancelled(true);
    }

    @EventHandler
    public void onRespawn(PlayerRespawnEvent e) {
        if (e.getPlayer().getBedSpawnLocation() == null)
            e.getPlayer().setBedSpawnLocation(getStartWorldLocation());
        Location l;
        l = e.getPlayer().getBedSpawnLocation();
        if (l == null)
            if (getWorld(e.getPlayer().getWorld().getName()) != null) {
                WorldSection w = getSection(e.getPlayer().getWorld().getName());
                if (w.getLink() != null) {
                    l = getWorld(w.getLink().getOverworld()).toLocation();
                } else {
                    l = getWorld(e.getPlayer().getWorld().getName()).toLocation();
                }

            }
        if (l != null) e.setRespawnLocation(l);
    }

    @EventHandler
    public void onPortal(PlayerPortalEvent e) {
        WorldSection s = getSection(e.getFrom().getWorld().getName());
        if (s != null && s.getLink() != null) {

            String w = e.getTo().getWorld().getName();
            Location l = e.getTo().clone();
            if (w.equals("world_nether")) {
                l.setWorld(Bukkit.getWorld(s.getLink().getNether()));
            } else if (w.equals("world_the_end")) {

                if (s.getName().equals("vip_survival")) {
                    e.setCancelled(true);
                    e.setCanCreatePortal(false);
                    return;
                }

                l.setWorld(Bukkit.getWorld(s.getLink().getTheEnd()));
            } else if (w.equals("world"))
                l.setWorld(Bukkit.getWorld(s.getLink().getOverworld()));
            e.setTo(l);
        } else {
            e.setCancelled(true);
            e.setCanCreatePortal(false);
        }
    }

    @EventHandler
    public void onPortal(EntityPortalEvent e) {
        WorldSection s = getSection(e.getFrom().getWorld().getName());
        if (s != null && s.getLink() != null && e.getTo() != null) {
            String w = e.getTo().getWorld().getName();
            Location l = e.getTo().clone();
            if (w.equals("world_nether")) {
                l.setWorld(Bukkit.getWorld(s.getLink().getNether()));
            } else if (w.equals("world_the_end")) {

                if (s.getName().equals("vip_survival")) {
                    e.setCancelled(true);
                    return;
                }

                l.setWorld(Bukkit.getWorld(s.getLink().getTheEnd()));
            } else if (w.equals("world"))
                l.setWorld(Bukkit.getWorld(s.getLink().getOverworld()));
            e.setTo(l);
        } else {
            e.setCancelled(true);
        }
    }

    public void fixTabList(World world) {
        List<Player> world_players = world.getPlayers();
        List<Player> all_players = new ArrayList<>(Bukkit.getOnlinePlayers());

        for (Player world_player : world_players) {
            for (Player player : all_players) {
                if (player.getWorld().equals(world)) {
                    if (!world_player.canSee(player)) {
                        world_player.showPlayer(plugin, player);
                    }
                } else {
                    if (world_player.canSee(player)) {
                        world_player.hidePlayer(plugin, player);
                    }
                }
            }
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onTeleport(PlayerTeleportEvent e) {
        if (!e.getFrom().getWorld().getName().equals(e.getTo().getWorld().getName())) {
            Player p = e.getPlayer();
            SavesManager.lastSection ls = MainPlugin.me.saves.getSection(p.getName());

            SavesManager.lastLocation l;

            if (!temp_worlds.contains(e.getFrom().getWorld().getName())) {
                l = ls.getLocation(e.getFrom().getWorld().getName());
                if (l != null) l.setFromPlayer(p, e.getFrom());
            }

            if (!temp_worlds.contains(e.getTo().getWorld().getName())) {
                l = ls.getLocation(e.getTo().getWorld().getName());
                if (l != null) l.setToPlayer(p, false);
                if (e.getTo().getWorld().getName().equals("login"))
                    e.getPlayer().setGameMode(GameMode.ADVENTURE);
            }

            WorldSection ws = getSection(e.getTo().getWorld().getName());
            if (ws != null) updatePermissions(p, ws);
        }
    }

    @EventHandler
    public void onLeave(PlayerQuitEvent e) {
        preparePlayer(e.getPlayer());
        Player p = e.getPlayer();
        if (p.isInsideVehicle())
            p.leaveVehicle();
        if (p.isDead())
            p.spigot().respawn();
    }

    @EventHandler
    public void onAdvancement(PlayerAdvancementDoneEvent e) {
        Player p = e.getPlayer();
        WorldSection ws = getSection(p.getWorld().getName());
        e.message(null);
        if (ws == null || !ws.isAdvancements()) {
            AdvancementProgress a = p.getAdvancementProgress(e.getAdvancement());
            for (String s : a.getAwardedCriteria()) a.revokeCriteria(s);
        } else {
            try {
                AdvancementDisplay dis = e.getAdvancement().getDisplay();
                if (dis.doesAnnounceToChat()) {
                    String title = "";
                    String description = "";
                    if (dis.title() instanceof net.kyori.adventure.text.TextComponent) title = ((net.kyori.adventure.text.TextComponent) dis.title()).content();
                    else if (dis.title() instanceof net.kyori.adventure.text.TranslatableComponent) title = ((net.kyori.adventure.text.TranslatableComponent) dis.title()).key();
                    if (dis.description() instanceof net.kyori.adventure.text.TextComponent) description = ((net.kyori.adventure.text.TextComponent) dis.description()).content();
                    else if (dis.description() instanceof net.kyori.adventure.text.TranslatableComponent) description = ((net.kyori.adventure.text.TranslatableComponent) dis.description()).key();
                    World w = getWorld(p.getWorld().getName()).getWorld();
                    TextComponent text = new TextComponent(LegacyColor.YELLOW + p.getName() + LegacyColor.GOLD + " получил достижение ");
                    TextComponent adv = new TextComponent(LegacyColor.GREEN + "[");
                    TranslatableComponent tc = new TranslatableComponent(title);
                    tc.setColor(ChatColor.GREEN);
                    adv.addExtra(tc);
                    adv.addExtra(LegacyColor.GREEN + "]");
                    TranslatableComponent dc = new TranslatableComponent(description);
                    dc.setColor(ChatColor.DARK_GREEN);
                    adv.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT,new TranslatableComponent[]{dc}));
                    text.addExtra(adv);
                    for (Player pl : w.getPlayers()) pl.sendMessage(text);
                }
            } catch (NullPointerException exc) {}
        }
    }

    public void startWorld(Player p) {
        teleport(p,worlds.get(0).getWorlds().get(0).getWorldName());
    }
    public Location getStartWorldLocation() {
        return worlds.get(0).getWorlds().get(0).toLocation();
    }

    public Location getTeleportLocation(Player p,String world) {
        for (WorldSection ws:this.worlds) {
            for (WorldInfo w:ws.getWorlds()) {
                if (w.getWorldName().equals(world)) {
                    Location loc = w.toLocation();
                    SavesManager.lastSection ls = ((MainPlugin)this.plugin).saves.getSection(p.getName());
                    if (!ws.isForceTeleport()) {
                        SavesManager.lastLocation ll = ls.getLocationForce(w.getWorldName());
                        if (ll != null) {
                            return ll.getLoc();
                        } else {
                            return loc;
                        }
                    } else return loc;
                }
            }
        }
        return null;
    }

    public boolean teleport(Player p, String world) {
        return teleport(p,world,null,false);
    }

    public boolean teleport(Player p, String world, boolean force) {
        return teleport(p,world,null, force);
    }

    public boolean teleport(Player p, String world, Location location, boolean force) {
        for (WorldSection ws:this.worlds) {
            for (WorldInfo w:ws.getWorlds()) {
                if (w.getWorldName().equals(world)) {
                    if (ws.getPermission() != null) {
                        if (!p.hasPermission(ws.getPermission())) {
                            p.spigot().sendMessage(ChatMessageType.ACTION_BAR, new TextComponent(ws.getPermissionText()));
                            return false;
                        }
                    }
                    if (ws.isBuilderWorld()) {
                        if (!BuildersCommand.builders.contains(p.getName())) {
                            p.spigot().sendMessage(ChatMessageType.ACTION_BAR, new TextComponent(ws.getPermissionText()));
                            return false;
                        }
                    }

                    WorldSection fromSection = getSection(p.getWorld().getName());
                    WorldInfo fromWorld = getWorld(p.getWorld().getName());

                    if (fromWorld != null && fromWorld.getWorldName().equals(w.getWorldName())) {
                        Bukkit.getPluginManager().callEvent(
                                new WorldTeleportEvent(p,fromWorld,w,fromSection,ws));
                        return false;
                    }

                    Location loc = w.toLocation();

                    boolean isLast = false;

                    if (!ws.isForceTeleport()) {
                       SavesManager.lastLocation ll = MainPlugin.me.saves
                            .getSection(p.getName()).getLocationForce(w.getWorldName());
                       if (ll != null) {
                           loc = ll.getLoc();
                           isLast = true;
                       }
                    }

                    WorldPreTeleportEvent e = new WorldPreTeleportEvent(
                            p,fromWorld,w,fromSection,ws,loc,isLast);
                    Bukkit.getPluginManager().callEvent(e);
                    if (e.isCancelled()) return false;

                    updatePermissions(p, ws);

                    MainPlugin.me.removePassengers(p);

                    if (location != null) {
                        p.teleport(location);
                        MainPlugin.me.getLogger().info(p.getName()+" "+location);
                    } else {
                        p.teleport(e.getLocation());
                        MainPlugin.me.getLogger().info(p.getName()+" "+e.getLocation());
                    }

                    if (ws.isPrivate()) p.setFoodLevel(20);

                    Bukkit.getPluginManager().callEvent(
                        new WorldTeleportEvent(p,fromWorld,w,fromSection,ws));
                    return true;
                }
            }
        }
        return false;
    }

    public void preparePlayer(Player p) {
        WorldSection ws = getSection(p.getWorld().getName());
        if (ws != null) {
            MainPlugin.me.saves.setLast(p);
            updatePermissions(p, ws);
        }
    }

    public WorldSection getSection(String world) {
        for (WorldSection ws:worlds) {
            for (WorldInfo w:ws.getWorlds()) {
                if (w.getWorldName().equals(world)) {
                    return ws;
                }
            }
        }
        return null;
    }

    public WorldInfo getWorld(String world) {
        for (WorldSection ws:worlds) {
            for (WorldInfo w:ws.getWorlds()) {
                if (w.getWorldName().equals(world)) {
                    return w;
                }
            }
        }
        return null;
    }
}
