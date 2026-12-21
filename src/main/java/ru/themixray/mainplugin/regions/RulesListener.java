package ru.themixray.mainplugin.regions;

import com.destroystokyo.paper.event.entity.CreeperIgniteEvent;
import io.papermc.paper.event.player.PlayerFlowerPotManipulateEvent;
import io.papermc.paper.event.player.PlayerOpenSignEvent;
import org.bukkit.Location;
import org.bukkit.entity.EntityType;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.*;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.ExplosionPrimeEvent;
import org.bukkit.event.hanging.HangingBreakByEntityEvent;
import org.bukkit.event.hanging.HangingPlaceEvent;
import org.bukkit.event.player.*;
import ru.themixray.mainplugin.MainPlugin;

import static org.bukkit.Bukkit.getServer;

public class RulesListener implements Listener {
    public RegionManager mngr;

    public RulesListener(RegionManager mngr) {
        this.mngr = mngr;

        getServer().getPluginManager()
            .registerEvents(this, MainPlugin.me);
    }

    public Region getRegion(Location loc, String player) {
        Region region = mngr.getRegion(loc);
        if (!RegionManager.isSurvival(loc.getWorld())) return null;
        if (region == null || region.getOwners().contains(player)) return null;
        return region;
    }

    @EventHandler
    public void onBoneMeal(BlockFertilizeEvent e) {
        if (e.getPlayer() == null) return;

        Region r = getRegion(
                e.getBlock().getLocation(),
                e.getPlayer().getName());

        if (r == null) return;

        if (!r.getRules().get("interact"))
            e.setCancelled(true);
    }

    @EventHandler
    public void onBreak(BlockBreakEvent e) {
        Region r = getRegion(
                e.getBlock().getLocation(),
                e.getPlayer().getName());

        if (r == null) return;

        if (!r.getRules().get("break_block"))
            e.setCancelled(true);
    }

    @EventHandler
    public void onEditSign(PlayerOpenSignEvent e) {
        Region r = getRegion(
                e.getSign().getLocation(),
                e.getPlayer().getName());

        if (r == null) return;

        if (!r.getRules().get("interact"))
            e.setCancelled(true);
    }

    @EventHandler
    public void onCreeper(CreeperIgniteEvent e) {
        Region r = getRegion(
                e.getEntity().getLocation(),
                e.getEntity().getName());

        if (r == null) return;

        if (!r.getRules().get("break_block"))
            e.setCancelled(true);
    }

    @EventHandler
    public void onExplode(ExplosionPrimeEvent e) {
        Region r = getRegion(
                e.getEntity().getLocation(),
                e.getEntity().getName());

        if (r == null) return;

        if (!r.getRules().get("break_block"))
            e.setCancelled(true);
    }

    @EventHandler
    public void onExplode(BlockExplodeEvent e) {
        Region r = getRegion(
                e.getBlock().getLocation(),
                null);

        if (r == null) return;

        if (!r.getRules().get("break_block"))
            e.setCancelled(true);
    }

    @EventHandler
    public void onHangingBreak(HangingBreakByEntityEvent e) {
        Region r = getRegion(
                e.getEntity().getLocation(),
                e.getRemover().getName());

        if (r == null) return;

        if (!r.getRules().get("break_block"))
            e.setCancelled(true);
    }

    @EventHandler
    public void onFlowerPot(PlayerFlowerPotManipulateEvent e) {
        Region r = getRegion(
                e.getFlowerpot().getLocation(),
                e.getPlayer().getName());

        if (r == null) return;

        if (!r.getRules().get("interact"))
            e.setCancelled(true);
    }

    @EventHandler
    public void onPlace(BlockPlaceEvent e) {
        Region r = getRegion(
                e.getBlock().getLocation(),
                e.getPlayer().getName());

        if (r == null) return;

        if (!r.getRules().get("place_block")) {
            e.setCancelled(true);
            e.setBuild(false);
        }
    }

    @EventHandler
    public void onPlace(BlockCanBuildEvent e) {
        if (e.getPlayer() == null) return;

        Region r = getRegion(
                e.getBlock().getLocation(),
                e.getPlayer().getName());

        if (r == null) return;

        if (!r.getRules().get("place_block"))
            e.setBuildable(false);
    }

    @EventHandler
    public void onDamage(EntityDamageByEntityEvent e) {
        Region r = getRegion(e.getEntity().getLocation(),
                e.getDamager().getName());

        if (r == null) return;

        Rules u = r.getRules();

        if ((!u.get("damage_players") && e.getEntity().getType().equals(EntityType.PLAYER)) ||
            (!u.get("damage_entities") && !e.getEntity().getType().equals(EntityType.PLAYER)))
            e.setCancelled(true);
    }

    @EventHandler
    public void onPourBucket(PlayerBucketEmptyEvent e) {
        Region r = getRegion(
                e.getBlock().getLocation(),
                e.getPlayer().getName());

        if (r == null) return;

        if (!r.getRules().get("place_block"))
            e.setCancelled(true);
    }

    @EventHandler
    public void onFillBucket(PlayerBucketFillEvent e) {
        Region r = getRegion(
                e.getBlock().getLocation(),
                e.getPlayer().getName());

        if (r == null) return;

        if (!r.getRules().get("break_block"))
            e.setCancelled(true);
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent e) {
        if (e.getClickedBlock() == null) return;

        Region r = getRegion(
                e.getClickedBlock().getLocation(),
                e.getPlayer().getName());

        if (r == null) return;

        if (!r.getRules().get("interact"))
            e.setCancelled(true);
    }

    @EventHandler
    public void onArmorStand(PlayerArmorStandManipulateEvent e) {
        Region r = getRegion(
                e.getRightClicked().getLocation(),
                e.getPlayer().getName());

        if (r == null) return;

        if (!r.getRules().get("interact"))
            e.setCancelled(true);
    }

    @EventHandler
    public void onLecternBookTake(PlayerTakeLecternBookEvent e) {
        Region r = getRegion(
                e.getLectern().getLocation(),
                e.getPlayer().getName());

        if (r == null) return;

        if (!r.getRules().get("interact"))
            e.setCancelled(true);
    }

    @EventHandler
    public void onBreakHanging(HangingBreakByEntityEvent e) {
        Region r = getRegion(
                e.getEntity().getLocation(),
                e.getRemover().getName());

        if (r == null) return;

        if (!r.getRules().get("break_block"))
            e.setCancelled(true);
    }

    @EventHandler
    public void onPlaceHanging(HangingPlaceEvent e) {
        if (e.getPlayer() == null) return;

        Region r = getRegion(
                e.getEntity().getLocation(),
                e.getPlayer().getName());

        if (r == null) return;

        if (!r.getRules().get("break_block"))
            e.setCancelled(true);
    }
}
