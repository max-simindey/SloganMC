package ru.themixray.mainplugin.bottles;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.event.ClearCacheEvent;
import ru.themixray.mainplugin.util.CustomTextures;
import ru.themixray.mainplugin.util.SomeUtil;
import ru.themixray.mainplugin.util.LegacyColor;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class BottlesManager implements Listener {
    private final Material model_type;
    private final World world;
    private final int respawn_timer;
    private final JavaPlugin plugin;

    private List<BottlePosition> positions;
    private BottleBuyerMenu buyer_menu;
    private BottleCommand command;

    public BottlesManager(JavaPlugin plugin) {
        this.plugin = plugin;

        this.positions = new ArrayList<>();

        this.world = Bukkit.getWorld("hub");
        this.model_type = Material.GLASS_BOTTLE;
        this.respawn_timer = 20 * 60 * 5; // 5 minutes

        this.buyer_menu = new BottleBuyerMenu(plugin, this);
        this.command = new BottleCommand(plugin, this);

        for (BottlePosition pos : getNotSpawnedPositions()) {
            spawnBottle(pos);
        }

        Bukkit.getPluginManager().registerEvents(this, plugin);
    }

    public BottleBuyerMenu getBuyerMenu() {
        return buyer_menu;
    }

    @EventHandler
    public void onInteract(PlayerInteractEntityEvent e) {
        Player player = e.getPlayer();
        Entity entity = e.getRightClicked();

        BottlePosition pos = getPosition(entity.getUniqueId());
        if (pos != null) {
            breakBottle(player, pos, entity);
            e.setCancelled(true);
        }
    }

    @EventHandler
    public void onDamage(EntityDamageByEntityEvent e) {
        Entity damager = e.getDamager();
        Entity entity = e.getEntity();

        if (damager instanceof Player player) {
            BottlePosition pos = getPosition(entity.getUniqueId());
            if (pos != null) {
                breakBottle(player, pos, entity);
                e.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onClear(ClearCacheEvent e) {
        positions.clear();
    }

    public World getWorld() {
        return world;
    }

    public BottlePosition createPosition(Location loc, BottleType type) {
        try {
            PreparedStatement st = MainPlugin.me.database.conn.prepareStatement(
                    "INSERT INTO bottles (uuid,loc_x,loc_y,loc_z,type) VALUES (?,?,?,?,?)", new String[]{"id"});
            st.setString(1, null);
            st.setDouble(2, loc.getX());
            st.setDouble(3, loc.getY());
            st.setDouble(4, loc.getZ());
            st.setInt(5, type.getId());

            if (st.executeUpdate() > 0) {
                ResultSet generatedKeys = st.getGeneratedKeys();
                if (generatedKeys.next()) {
                    int id = generatedKeys.getInt(1);
                    st.closeOnCompletion();

                    BottlePosition pos = new BottlePosition(id,null,loc,type);
                    this.positions.add(pos);
                    return pos;
                }
            }

            st.closeOnCompletion();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public void removePosition(BottlePosition pos) {
        try {
            PreparedStatement st = MainPlugin.me.database.conn.prepareStatement(
                    "DELETE FROM bottles WHERE id = ?");
            st.setInt(1, pos.getId());
            st.executeUpdate();
            st.closeOnCompletion();
        } catch (SQLException e) {
            e.printStackTrace();
        }

        this.positions.removeIf((p) -> p.getId() == pos.getId());
    }

    public void updatePosition(BottlePosition pos) {
        try {
            PreparedStatement st = MainPlugin.me.database.conn.prepareStatement(
                "UPDATE bottles SET uuid = ?, type = ?, loc_x = ?, loc_y = ?, loc_z = ? WHERE id = ?");
            st.setString(1, pos.getUuid() != null ? pos.getUuid().toString() : null);
            st.setInt(2, pos.getType().getId());
            st.setDouble(3, pos.getLocation().getX());
            st.setDouble(4, pos.getLocation().getY());
            st.setDouble(5, pos.getLocation().getZ());
            st.setInt(6, pos.getId());
            st.executeUpdate();
            st.closeOnCompletion();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public BottlePosition getPosition(UUID uuid) {
        for (BottlePosition pos : this.positions) {
            if (pos.getUuid() == uuid) {
                return pos;
            }
        }

        try {
            PreparedStatement st = MainPlugin.me.database.conn.prepareStatement(
                    "SELECT id, type, loc_x, loc_y, loc_z FROM bottles WHERE uuid = ?");
            st.setString(1, uuid.toString());
            ResultSet res = st.executeQuery();
            if (res.next()) {
                BottlePosition pos = new BottlePosition(
                        res.getInt("id"),
                        uuid,
                        new Location(world,
                                res.getDouble("loc_x"),
                                res.getDouble("loc_y"),
                                res.getDouble("loc_z")),
                        BottleType.getById(res.getInt("type"))
                );
                this.positions.add(pos);
                return pos;
            }
            st.closeOnCompletion();
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public BottlePosition getPosition(int id) {
        for (BottlePosition pos : this.positions) {
            if (pos.getId() == id) {
                return pos;
            }
        }

        try {
            PreparedStatement st = MainPlugin.me.database.conn.prepareStatement(
                    "SELECT uuid, type, loc_x, loc_y, loc_z FROM bottles WHERE id = ?");
            st.setInt(1, id);
            ResultSet res = st.executeQuery();
            if (res.next()) {
                BottlePosition pos = new BottlePosition(
                        id,
                        UUID.fromString(res.getString("uuid")),
                        new Location(world,
                                res.getDouble("loc_x"),
                                res.getDouble("loc_y"),
                                res.getDouble("loc_z")),
                        BottleType.getById(res.getInt("type"))
                );
                this.positions.add(pos);
                return pos;
            }
            st.closeOnCompletion();
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public List<BottlePosition> getNotSpawnedPositions() {
        List<BottlePosition> positions = new ArrayList<>();
        List<BottlePosition> found = new ArrayList<>();

        for (BottlePosition pos : this.positions) {
            if (pos.getUuid() == null) {
                positions.add(pos);
            }
        }

        try {
            PreparedStatement st = MainPlugin.me.database.conn.prepareStatement(
                "SELECT id, type, loc_x, loc_y, loc_z FROM bottles WHERE uuid IS NULL");
            ResultSet res = st.executeQuery();

            while (res.next()) {
                found.add(new BottlePosition(
                    res.getInt("id"),
                    null,
                    new Location(world,
                        res.getDouble("loc_x"),
                        res.getDouble("loc_y"),
                        res.getDouble("loc_z")),
                    BottleType.getById(res.getInt("type"))
                ));
            }

            st.closeOnCompletion();
        } catch (SQLException e) {
            e.printStackTrace();
        }

        positions.addAll(found);
        this.positions.addAll(found);

        return positions;
    }

    public ItemStack getItem(BottleType type) {
        ItemStack item = new ItemStack(model_type);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(type.getItemName());
        meta.setLore(List.of(LegacyColor.GRAY +"Редкость:", " "+type.getItemRarity()));
        item.setItemMeta(meta);
        return CustomTextures.me.setCustomModel(item,type.getModel());
    }

    public ItemStack getDisplayItem(BottleType type) {
        return CustomTextures.me.setCustomModel(new ItemStack(model_type), type.getModel());
    }

    public ArmorStand spawnBottle(BottlePosition pos) {
        Location loc = pos.getLocation().clone().add(0, -0.2, 0);

        if ((pos.getType().equals(BottleType.GREEN) ||
                pos.getType().equals(BottleType.RED))
                && SomeUtil.rand.nextInt(10) == 5) {
            pos.setType(BottleType.CAN);
        }

        ArmorStand armor = world.spawn(loc,
            ArmorStand.class,
            (ArmorStand a) -> {
                a.setSmall(true);
                a.setInvisible(true);
                a.setBasePlate(false);
                a.setGravity(false);
                a.getEquipment().setHelmet(getDisplayItem(pos.getType()), true);
                a.setDisabledSlots(
                        EquipmentSlot.HEAD,
                        EquipmentSlot.CHEST,
                        EquipmentSlot.FEET,
                        EquipmentSlot.HAND,
                        EquipmentSlot.LEGS,
                        EquipmentSlot.OFF_HAND
                );
                a.teleport(loc);
            });

        pos.setUuid(armor.getUniqueId());
        updatePosition(pos);

        return armor;
    }

    public boolean isBottle(Entity entity) {
        return getPosition(entity.getUniqueId()) != null;
    }

    public boolean isBottle(ItemStack item) {
        return getBottleType(item) != null;
    }

    public void breakBottle(Player player, BottlePosition pos, Entity armor) {
        MainPlugin.me.quests.progressQuest(player.getName(), "count_" + pos.getType().getModel());

        armor.remove();
        pos.setUuid(null);
        updatePosition(pos);
        world.dropItem(pos.getLocation().clone().add(0,0.1,0), getItem(pos.getType()));

        if (pos.getType().equals(BottleType.CAN)) {
            pos.setType(SomeUtil.randelem(List.of(BottleType.GREEN, BottleType.RED)));
        }

        new BukkitRunnable() {
            public void run() {
                spawnBottle(pos);
            }
        }.runTaskLater(plugin, respawn_timer);
    }

    public BottleType getBottleType(ItemStack item) {
        if (item.getType().equals(model_type)) {
            String cmd = CustomTextures.me.getCustomModel(item);
            if (cmd != null) {
                return BottleType.getByModel(cmd);
            }
        }
        return null;
    }
}