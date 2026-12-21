package ru.themixray.mainplugin.minigames.hidenseek;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.events.PacketContainer;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.*;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import ru.themixray.mainplugin.MainPlugin;

import java.util.ArrayList;
import java.util.List;

import static ru.themixray.mainplugin.util.SomeUtil.randint;

public class HidingPlayerInfo {
    private final HidenseekMinigame hideNSeekMinigame;
    public ArmorStand entity;
    public FallingBlock fall;
    public Slime hitbox;
    public BlockData blockdata;
    public Location block;
    public HidenseekPlayer player;
    public boolean attached;
    public BukkitTask attach_task;
    public BukkitTask velocity_task;
    public BukkitTask live_task;
    public BukkitTask remove_task;
    public boolean can_attach;

    public HidingPlayerInfo(HidenseekMinigame hideNSeekMinigame, HidenseekPlayer p) {
        this.hideNSeekMinigame = hideNSeekMinigame;
        this.player = p;
        this.attached = false;
        this.fall = null;
        this.entity = null;
        this.block = null;
        this.hitbox = null;
        this.can_attach = true;
        this.blockdata = hideNSeekMinigame.default_blocks.get(
                randint(0, hideNSeekMinigame.default_blocks.size() - 1)).createBlockData();
        this.velocity_task = new BukkitRunnable() {
            public void run() {
                if (entity != null && player.player != null)
                    entity.setVelocity(player.player.getVelocity());
            }
        }.runTaskTimer(hideNSeekMinigame.plugin, 0, 1);
        this.live_task = new BukkitRunnable() {
            public void run() {
                fall.setTicksLived(100);
            }
        }.runTaskTimer(hideNSeekMinigame.plugin, 400, 400);
        this.remove_task = new BukkitRunnable() {
            public void run() {
                if (attached) {
                    PacketContainer c = MainPlugin.manager.createPacket(PacketType.Play.Server.ENTITY_DESTROY);
                    c.getModifier().write(0, new IntArrayList(new int[]{
                            entity.getEntityId(), fall.getEntityId(),
                            player.player.getEntityId(), hitbox.getEntityId()}));

                    for (Player p : entity.getWorld().getPlayers()) {
                        if (!p.getUniqueId().equals(player.player.getUniqueId())) {
                            MainPlugin.manager.sendServerPacket(p, c);
                        }
                    }
                }
            }
        }.runTaskTimer(hideNSeekMinigame.plugin, 60, 60);
    }

    public void moveEntity(Location l) {
        entity.eject();
        entity.teleport(l);
        entity.addPassenger(fall);
        entity.addPassenger(hitbox);
    }

    public void spawnEntity(Location l) {
        entity = player.player.getWorld().spawn(l, ArmorStand.class, (a) -> {
            a.setVisible(false);
            a.setMarker(true);
            a.setGravity(false);
            a.setCanMove(true);
            a.setCanTick(false);
        });

        fall = player.player.getWorld().spawnFallingBlock(l, blockdata);
        fall.setGravity(false);
        fall.setSilent(true);
        fall.setHurtEntities(false);
        fall.setDropItem(false);

        hitbox = player.player.getWorld().spawn(l, Slime.class, (s) -> {
            s.setInvisible(true);
            s.setGravity(false);
            s.setAI(false);
            s.setSize(2);
            s.setSilent(true);
            s.setPersistent(true);
        });

        entity.addPassenger(fall);
        entity.addPassenger(hitbox);

        PacketContainer c = MainPlugin.manager.createPacket(PacketType.Play.Server.ENTITY_DESTROY);
        c.getModifier().write(0, new IntArrayList(new int[]{hitbox.getEntityId()}));
        MainPlugin.manager.sendServerPacket(player.player, c);
    }

    public void sendPackets(Player p) {
        if (attached) {
            PacketContainer c = MainPlugin.manager.createPacket(PacketType.Play.Server.ENTITY_DESTROY);
            c.getModifier().write(0, new IntArrayList(new int[]{
                    entity.getEntityId(), fall.getEntityId(),
                    player.player.getEntityId(), hitbox.getEntityId()}));

            MainPlugin.manager.sendServerPacket(p, c);

            if (block != null)
                p.sendBlockChange(block, blockdata);
        } else {
            if (block != null)
                p.sendBlockChange(block, Material.AIR.createBlockData());
            MainPlugin.manager.updateEntity(fall, List.of(p));
            MainPlugin.manager.updateEntity(entity, List.of(p));
            MainPlugin.manager.updateEntity(player.player, List.of(p));
            MainPlugin.manager.updateEntity(hitbox, List.of(p));
        }

        PacketContainer c = MainPlugin.manager.createPacket(PacketType.Play.Server.ENTITY_DESTROY);
        c.getModifier().write(0, new IntArrayList(new int[]{hitbox.getEntityId()}));
        MainPlugin.manager.sendServerPacket(player.player, c);
    }

    public void remove() {
        if (velocity_task != null &&
                !velocity_task.isCancelled())
            velocity_task.cancel();

        if (live_task != null &&
                !live_task.isCancelled())
            live_task.cancel();

        if (remove_task != null &&
                !remove_task.isCancelled())
            remove_task.cancel();

        if (entity != null) {
            entity.remove();
            entity = null;
        }

        if (fall != null) {
            fall.remove();
            fall = null;
        }

        if (hitbox != null) {
            hitbox.remove();
            hitbox = null;
        }

        if (block != null) {
            block.getBlock().setType(Material.AIR);
            block = null;
        }
    }

    public void setMaterial(BlockData d) {
        blockdata = d;
        fall.remove();
        fall = player.player.getWorld().spawnFallingBlock(
                player.player.getLocation(), d);
        fall.setGravity(false);
        fall.setSilent(true);
        fall.setHurtEntities(false);
        fall.setDropItem(false);
        entity.addPassenger(fall);
    }

    public boolean canAttach(Location l) {
        if (entity != null) {
            Block b = l.getBlock();
            Location l0 = b.getLocation().add(0.5, 0.5, 0.5);
            if (b.getType().isAir()) {
                for (Entity e : entity.getWorld().getNearbyEntities(l0, 0.5, 0.5, 0.5)) {
                    if (!e.getType().equals(EntityType.PLAYER)) {
                        if ((e.getType().equals(EntityType.FALLING_BLOCK) &&
                                !e.getUniqueId().equals(fall.getUniqueId())) ||
                                (e.getType().equals(EntityType.ARMOR_STAND) &&
                                        !e.getUniqueId().equals(entity.getUniqueId()))) return false;
                    }
                }
                return can_attach;
            }
        }
        return false;
    }

    public void attach(Location l) {
        attached = true;
        block = l.getBlock().getLocation().add(0.5, 0, 0.5);
        moveEntity(block);

        PacketContainer c = MainPlugin.manager.createPacket(PacketType.Play.Server.ENTITY_DESTROY);
        c.getModifier().write(0, new IntArrayList(new int[]{
                entity.getEntityId(), fall.getEntityId(),
                player.player.getEntityId(), hitbox.getEntityId()}));

        for (Player p : entity.getWorld().getPlayers()) {
            if (!p.getUniqueId().equals(player.player.getUniqueId())) {
                MainPlugin.manager.sendServerPacket(p, c);
                p.sendBlockChange(block, blockdata);
            }
        }
    }

    public void unattach() {
        attached = false;

        List<Player> observers = new ArrayList<>();
        for (Player p : entity.getWorld().getPlayers()) {
            if (!p.getUniqueId().equals(player.player.getUniqueId())) {
                p.sendBlockChange(block, Material.AIR.createBlockData());
                observers.add(p);
            }
        }

        MainPlugin.manager.updateEntity(fall, observers);
        MainPlugin.manager.updateEntity(entity, observers);
        MainPlugin.manager.updateEntity(player.player, observers);
        MainPlugin.manager.updateEntity(hitbox, observers);

        block = null;
    }
}
