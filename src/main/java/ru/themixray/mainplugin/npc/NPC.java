package ru.themixray.mainplugin.npc;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.wrappers.WrappedDataValue;
import com.comphenix.protocol.wrappers.WrappedDataWatcher;
import com.comphenix.protocol.wrappers.WrappedWatchableObject;
import com.mojang.datafixers.util.Pair;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetEquipmentPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Pose;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.craftbukkit.v1_21_R5.inventory.CraftItemStack;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.json.simple.JSONArray;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;
import ru.themixray.mainplugin.MainPlugin;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class NPC {
    private final NPCManager npcManager;
    private final int id;

    private boolean look_loaded = false;
    private boolean skin_loaded = false;
    private boolean name_loaded = false;
    private boolean loc_loaded = false;
    private boolean event_loaded = false;

    private boolean look;
    private String[] skin;
    private String name;
    private Location loc;
    private String event;

    private ServerPlayer serverPlayer;
    private List<Player> playersShowed;

    public NPC(NPCManager npcManager, int id) {
        this.npcManager = npcManager;
        this.id = id;
    }

    public int getEntityId() {
        return serverPlayer.getId();
    }

    public ServerPlayer getServerPlayer() {
        return serverPlayer;
    }

    public void loadNPC() {
        serverPlayer = NPCManager.createServerPlayer(getLocation(), getName(), getSkin());
        playersShowed = new ArrayList<>();

        removeScore(getName());
    }

    public void showTo(Player player) {
        if (player.isOnline()) {
            NPCManager.sendSpawnPacket(serverPlayer, player);
            playersShowed.add(player);
        } else {
            playersShowed.remove(player);
        }
    }

    public void hideTo(Player player) {
        if (player.isOnline())
            NPCManager.sendRemovePacket(serverPlayer, player);
        playersShowed.remove(player);
    }

    public void setHidden(Player player) {
        playersShowed.remove(player);
    }

    public boolean isShowed(Player player) {
        return playersShowed.contains(player);
    }

    public List<Player> getPlayers() {
        return playersShowed;
    }

    public void removeScore(String n) {
        MainPlugin.me.scoreboard.removeRow(n);
        for (Player p : Bukkit.getOnlinePlayers()) MainPlugin.me.scoreboard.update(p);
    }

    public int getId() {
        return id;
    }

    public String getEvent() {
        if (!event_loaded)
            try {
                PreparedStatement st = npcManager.db.conn.prepareStatement("SELECT event FROM npc WHERE id=?");
                st.setLong(1, id);
                ResultSet rs = st.executeQuery();
                if (rs.next()) {
                    event = rs.getString("event");
                    event_loaded = true;
                }
                st.closeOnCompletion();
            } catch (SQLException exc) {
                exc.printStackTrace();
            }
        return event;
    }

    public String getName() {
        if (!name_loaded)
            try {
                PreparedStatement st = npcManager.db.conn.prepareStatement("SELECT name FROM npc WHERE id=?");
                st.setLong(1, id);
                ResultSet rs = st.executeQuery();
                if (rs.next()) {
                    name = rs.getString("name");
                    name_loaded = true;
                }
                st.closeOnCompletion();
            } catch (SQLException exc) {
                exc.printStackTrace();
            }
        return name;
    }

    public String[] getSkin() {
        if (!skin_loaded)
            try {
                PreparedStatement st = npcManager.db.conn.prepareStatement("SELECT skin FROM npc WHERE id=?");
                st.setLong(1, id);
                ResultSet rs = st.executeQuery();
                if (rs.next()) {
                    JSONArray s = (JSONArray) new JSONParser().parse(rs.getString("skin"));
                    String[] sk = new String[2];
                    for (int i = 0; i < s.size(); i++)
                        sk[i] = (String) s.get(i);
                    skin = sk;
                    skin_loaded = true;
                }
                st.closeOnCompletion();
            } catch (SQLException exc) {
                exc.printStackTrace();
            } catch (ParseException e) {
                e.printStackTrace();
            }
        return skin;
    }

    public Location getLocation() {
        if (!loc_loaded)
            try {
                PreparedStatement st = npcManager.db.conn.prepareStatement("SELECT x,y,z,yaw,pitch,world FROM npc WHERE id=?");
                st.setLong(1, id);
                ResultSet rs = st.executeQuery();
                if (rs.next()) {
                    loc = new Location(
                            Bukkit.getWorld(rs.getString("world")),
                            rs.getDouble("x"), rs.getDouble("y"),
                            rs.getDouble("z"), (float) rs.getDouble("yaw"),
                            (float) rs.getDouble("pitch"));
                    loc_loaded = true;
                }
                st.closeOnCompletion();
            } catch (SQLException exc) {
                exc.printStackTrace();
            }
        return loc;
    }

    public boolean getLookAtPlayer() {
        if (!look_loaded)
            try {
                PreparedStatement st = npcManager.db.conn.prepareStatement("SELECT look FROM npc WHERE id=?");
                st.setLong(1, id);
                ResultSet rs = st.executeQuery();
                if (rs.next()) {
                    look = rs.getInt("look") != 0;
                    look_loaded = true;
                }
                st.closeOnCompletion();
            } catch (SQLException exc) {
                exc.printStackTrace();
            }
        return look;
    }

    public void setEvent(String e) {
        try {
            PreparedStatement st = npcManager.db.conn.prepareStatement("UPDATE npc SET event=? WHERE id=?");
            st.setString(1, e);
            st.setLong(2, id);
            st.executeUpdate();
            st.closeOnCompletion();
        } catch (SQLException exc) {
            exc.printStackTrace();
        }
        this.event = e;
        this.event_loaded = true;
    }

    public void setName(String n) {
        try {
            PreparedStatement st = npcManager.db.conn.prepareStatement("UPDATE npc SET name=? WHERE id=?");
            st.setString(1, n);
            st.setLong(2, id);
            st.executeUpdate();
            st.closeOnCompletion();
        } catch (SQLException exc) {
            exc.printStackTrace();
        }
        this.name = n;
        this.name_loaded = true;

        serverPlayer.setCustomName(Component.literal(name));
        for (Player p:playersShowed)
            NPCManager.sendRenamePacket(serverPlayer, name, p);
    }

    public void setSkin(String value, String signature) {
        try {
            PreparedStatement st = npcManager.db.conn.prepareStatement("UPDATE npc SET skin=? WHERE id=?");
            st.setString(1, JSONArray.toJSONString(List.of(value, signature)));
            st.setLong(2, id);
            st.executeUpdate();
            st.closeOnCompletion();
        } catch (SQLException exc) {
            exc.printStackTrace();
        }
        this.skin = new String[]{value, signature};
        this.skin_loaded = true;

        reload();
    }

    public void setLocation(Location l) {
        try {
            PreparedStatement st = npcManager.db.conn.prepareStatement("UPDATE npc SET x=?,y=?,z=?,yaw=?,pitch=?,world=? WHERE id=?");
            st.setDouble(1, l.getX());
            st.setDouble(2, l.getY());
            st.setDouble(3, l.getZ());
            st.setFloat(4, l.getYaw());
            st.setFloat(5, l.getPitch());
            st.setString(6, l.getWorld().getName());
            st.setLong(7, id);
            st.executeUpdate();
            st.closeOnCompletion();
        } catch (SQLException exc) {
            exc.printStackTrace();
        }
        this.loc = l;
        this.loc_loaded = true;

        serverPlayer.setPos(l.getX(), l.getY(), l.getZ());
        serverPlayer.setXRot(l.getPitch());
        serverPlayer.setYRot(l.getYaw());
        for (Player p:playersShowed)
            NPCManager.sendTeleportPacket(serverPlayer, loc, p);
    }

    public void setLookAtPlayer(boolean b) {
        try {
            PreparedStatement st = npcManager.db.conn.prepareStatement("UPDATE npc SET look=? WHERE id=?");
            st.setInt(1, (b ? 1 : 0));
            st.setLong(2, id);
            st.executeUpdate();
            st.closeOnCompletion();
        } catch (SQLException exc) {
            exc.printStackTrace();
        }
        this.look = b;
        this.look_loaded = true;
    }

    public void equipItem(EquipmentSlot slot, ItemStack item, Player player) {
        net.minecraft.world.item.ItemStack nms_item = CraftItemStack.asNMSCopy(item);

        ClientboundSetEquipmentPacket packet = new ClientboundSetEquipmentPacket(
                serverPlayer.getId(), List.of(new Pair<>(slot, nms_item)));

        NPCManager.sendPackets(player, packet);
    }

    public void equipItem(EquipmentSlot slot, ItemStack item) {
        net.minecraft.world.item.ItemStack nms_item = CraftItemStack.asNMSCopy(item);

        serverPlayer.setItemSlot(slot, nms_item);

        ClientboundSetEquipmentPacket packet = new ClientboundSetEquipmentPacket(
            serverPlayer.getId(), List.of(new Pair<>(slot, nms_item)));

        for (Player p:playersShowed)
            NPCManager.sendPackets(p, packet);
    }

    public void sendHeadRotation(float yaw, float pitch, Player player) {
        NPCManager.sendHeadPacket(serverPlayer, yaw, pitch, player);
    }

    public void sendHeadRotation(float yaw, float pitch) {
        for (Player p:playersShowed)
            NPCManager.sendHeadPacket(serverPlayer, yaw, pitch, p);
    }

    public void sendSneaking(boolean sneaking, Player player) {
        sendSneaking(sneaking, List.of(player));
    }

    public void sendSneaking(boolean sneaking) {
        sendSneaking(sneaking, getPlayers());
    }

    private void sendSneaking(boolean sneaking, List<Player> players) {
        PacketContainer packet2 = new PacketContainer(PacketType.Play.Server.ENTITY_METADATA);
        packet2.getIntegers().write(0, serverPlayer.getId());

        WrappedDataWatcher watcher = WrappedDataWatcher.getEntityWatcher(serverPlayer.getBukkitEntity()).deepClone();
        watcher.setObject(new WrappedDataWatcher.WrappedDataWatcherObject(6,
                WrappedDataWatcher.Registry.get(Pose.class)), sneaking ? Pose.CROUCHING : Pose.STANDING);

        List<WrappedDataValue> data = new ArrayList<>();
        for (WrappedWatchableObject w:watcher.getWatchableObjects()) {
            if (w == null) continue;

            WrappedDataWatcher.WrappedDataWatcherObject watcherObject = w.getWatcherObject();

            data.add(new WrappedDataValue(
                    watcherObject.getIndex(),
                    watcherObject.getSerializer(),
                    w.getRawValue()));
        }

        packet2.getDataValueCollectionModifier().write(0, data);

        for (Player p:players)
            MainPlugin.manager.sendServerPacket(p, packet2);
    }

    public void reload() {
        for (Player p:playersShowed) {
            NPCManager.sendRemovePacket(serverPlayer, p);
            NPCManager.sendSpawnPacket(serverPlayer, p);
        }
    }

    public void remove() {
        for (Player p:playersShowed)
            NPCManager.sendRemovePacket(serverPlayer, p);
        serverPlayer.remove(Entity.RemovalReason.KILLED);
        try {
            PreparedStatement st = npcManager.db.conn.prepareStatement("DELETE FROM npc WHERE id=?");
            st.setLong(1, getId());
            st.executeUpdate();
            st.closeOnCompletion();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        npcManager.npcs.remove(this);
    }
}
