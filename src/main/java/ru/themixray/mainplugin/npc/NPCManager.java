package ru.themixray.mainplugin.npc;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.events.ListenerPriority;
import com.comphenix.protocol.events.PacketAdapter;
import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.events.PacketEvent;
import com.comphenix.protocol.wrappers.WrappedDataValue;
import com.comphenix.protocol.wrappers.WrappedDataWatcher;
import com.comphenix.protocol.wrappers.WrappedWatchableObject;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import io.netty.channel.socket.nio.NioSocketChannel;
import io.netty.util.AttributeKey;
import net.minecraft.network.Connection;
import net.minecraft.network.ConnectionProtocol;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.game.*;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.craftbukkit.v1_21_R5.CraftServer;
import org.bukkit.craftbukkit.v1_21_R5.CraftWorld;
import org.bukkit.craftbukkit.v1_21_R5.entity.CraftPlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.json.simple.JSONArray;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.util.SQLReader;
import ru.themixray.mainplugin.util.SkinFinder;
import ru.themixray.mainplugin.util.SomeUtil;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.*;

public class NPCManager implements Listener {
    public NPCEvents events;
    public JavaPlugin plugin;
    public List<NPC> npcs;

    public final Random random;
    public final SQLReader db;

    public List<Player> interact_timeouts = new ArrayList<>();

    public final int VIEW_DISTANCE = 32;
    public final int INTERACT_TIMEOUT = 10;

    public NPCManager(JavaPlugin plugin) {
        this.plugin = plugin;
        new NPCCommand(plugin,this);
        plugin.getServer().getPluginManager().registerEvents(this,plugin);

        this.events = new NPCEvents(plugin);
        this.random = new Random();

        npcs = new ArrayList<>();

        db = MainPlugin.me.database;

        try {
            Statement st = db.conn.createStatement();
            ResultSet rs = st.executeQuery("SELECT id FROM npc");
            while (rs.next()) npcs.add(new NPC(this, rs.getInt("id")));
            st.closeOnCompletion();
        } catch (SQLException exc) {
            exc.printStackTrace();
        }

        for (NPC n:npcs) n.loadNPC();

        MainPlugin.me.onDisable.add(()->{
            events.saveAll();
        });

        MainPlugin.manager.addPacketListener(new PacketAdapter(
                plugin, ListenerPriority.NORMAL, PacketType.Play.Client.USE_ENTITY) {
            @Override
            public void onPacketReceiving(PacketEvent event) {
                if (event.getPacketType() != PacketType.Play.Client.USE_ENTITY) return;

                Player player = event.getPlayer();
                PacketContainer packet = event.getPacket();

                int entityID = packet.getIntegers().read(0);

                if (interact_timeouts.contains(player)) return;

                for (NPC npc : getNPCs())
                    if (npc.getEntityId() == entityID)
                        new BukkitRunnable() {
                            public void run() {
                                events.getEvent(npc.getEvent()).onClick(player, npc);
                            }
                        }.runTaskLater(plugin, 1);

                interact_timeouts.add(player);

                new BukkitRunnable() {
                    public void run() {
                        interact_timeouts.remove(player);
                    }
                }.runTaskLater(plugin, INTERACT_TIMEOUT);
            }
        });
    }

    @EventHandler
    public void onTeleport(PlayerTeleportEvent e) {
        Player player = e.getPlayer();

        new BukkitRunnable() {
            public void run() {
                if (e.getFrom().getWorld() != e.getTo().getWorld()) {
                    for (NPC n:getNPCs()) {
                        World w = n.getLocation().getWorld();
                        if (w.equals(e.getFrom().getWorld()))
                            n.setHidden(e.getPlayer());
                        if (w.equals(e.getTo().getWorld()))
                            n.showTo(player);
                    }
                }
            }
        }.runTaskLater(plugin, 1);
    }

    @EventHandler
    public void onMove(PlayerMoveEvent e) {
        Location loc = e.getTo();
        Player player = e.getPlayer();

        for (NPC n:getNPCs()) {
            if (n.getLocation().getWorld().equals(loc.getWorld())) {
                if (n.getLocation().distance(loc) > VIEW_DISTANCE) {
                    if (n.isShowed(player)) n.hideTo(player);
                } else {
                    if (!n.isShowed(player)) n.showTo(player);

                    if (n.getLookAtPlayer()) {
                        for (Player p : n.getPlayers()) {
                            Location l = SomeUtil.lookAt(n.getServerPlayer().getBukkitEntity().getEyeLocation(), p.getEyeLocation());
                            sendHeadPacket(n.getServerPlayer(), l.getYaw(), l.getPitch(), p);
                        }
                    }
                }
            }
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        for (NPC n:getNPCs())
            n.setHidden(e.getPlayer());
    }

    public NPC getNPC(int index) {
        for (NPC n:npcs)
            if (n.getId() == index)
                return n;
        return null;
    }

    public NPC getNPC(String nickname) {
        for (NPC n:npcs)
            if (n.getName().equals(nickname))
                return n;
        return null;
    }

    public List<NPC> getNPCs() {
        return npcs;
    }

    public NPC createNPC(String nick,
                         String skin,
                         String event,
                         Location loc,
                         boolean look) {
        try {
            String sql = "INSERT INTO npc (x,y,z,yaw,pitch,world,name,skin,event,look) VALUES (?,?,?,?,?,?,?,?,?,?)";
            PreparedStatement ps = db.conn.prepareStatement(sql, new String[] { "id" });
            ps.setDouble(1,loc.getX());
            ps.setDouble(2,loc.getY());
            ps.setDouble(3,loc.getZ());
            ps.setDouble(4,loc.getYaw());
            ps.setDouble(5,loc.getPitch());
            ps.setString(6,loc.getWorld().getName());
            ps.setString(7,nick);
            ps.setString(8,JSONArray.toJSONString(List.of(SkinFinder.getFromName(skin))));
            ps.setString(9,event);
            ps.setInt(10,(look ? 1 : 0));

            if (ps.executeUpdate() > 0) {
                ResultSet generatedKeys = ps.getGeneratedKeys();
                if (generatedKeys.next()) {
                    int li = generatedKeys.getInt(1);
                    ps.closeOnCompletion();

                    NPC n = new NPC(this, li);
                    n.loadNPC();
                    npcs.add(n);

                    return n;
                }
            }
            ps.closeOnCompletion();
        } catch (SQLException exc) {
            exc.printStackTrace();
        }
        return null;
    }

    public NPC cloneNPC(NPC nc) {
        try {
            String sql = "INSERT INTO npc (x,y,z,yaw,pitch,world,name,skin,event,look) VALUES (?,?,?,?,?,?,?,?,?,?)";
            PreparedStatement ps = db.conn.prepareStatement(sql, new String[] { "id" });
            Location loc = nc.getLocation();

            ps.setDouble(1,loc.getX());
            ps.setDouble(2,loc.getY());
            ps.setDouble(3,loc.getZ());
            ps.setDouble(4,loc.getYaw());
            ps.setDouble(5,loc.getPitch());
            ps.setString(6,loc.getWorld().getName());
            ps.setString(7,nc.getName());
            ps.setString(8,JSONArray.toJSONString(List.of(nc.getSkin())));
            ps.setString(9,nc.getEvent());
            ps.setInt(10,(nc.getLookAtPlayer() ? 1 : 0));

            if (ps.executeUpdate() > 0) {
                ResultSet generatedKeys = ps.getGeneratedKeys();
                if (generatedKeys.next()) {
                    int li = generatedKeys.getInt(1);
                    ps.closeOnCompletion();

                    NPC n = new NPC(this, li);
                    n.loadNPC();
                    npcs.add(n);

                    return n;
                }
            }
            ps.closeOnCompletion();
        } catch (SQLException exc) {
            exc.printStackTrace();
        }
        return null;
    }

    public static ServerPlayer createServerPlayer(Location location, String name, String[] skin) {
        MinecraftServer minecraftServer = ((CraftServer) Bukkit.getServer()).getServer();
        ServerLevel worldServer = ((CraftWorld) location.getWorld()).getHandle();

        GameProfile gameProfile = new GameProfile(UUID.randomUUID(), name);

        gameProfile.getProperties().put("textures", new Property("textures", skin[0], skin[1]));

        ServerPlayer npc = new ServerPlayer(minecraftServer, worldServer, gameProfile, ClientInformation.createDefault());
        npc.setPos(location.getX(), location.getY(), location.getZ());
        npc.setXRot(location.getPitch());
        npc.setYRot(location.getYaw());

        Connection connection = new Connection(PacketFlow.SERVERBOUND);

        NioSocketChannel socketChannel = new NioSocketChannel();
        socketChannel.attr(AttributeKey.valueOf("serverbound_protocol")).set(ConnectionProtocol.PLAY);
        socketChannel.attr(AttributeKey.valueOf("clientbound_protocol")).set(ConnectionProtocol.PLAY);

        connection.channel = socketChannel;

        npc.connection = new ServerGamePacketListenerImpl(
            minecraftServer,
            connection,
            npc,
            CommonListenerCookie.createInitial(gameProfile, true)
        );

        npc.getEntityData().set(new EntityDataAccessor<>(17, EntityDataSerializers.BYTE), (byte) 127);

        return npc;
    }

    public static void sendPackets(Player p, Packet<?>... packets) {
        for (Packet<?> packet:packets)
            ((CraftPlayer) p).getHandle().connection.send(packet);
    }

    public static void sendSpawnPacket(ServerPlayer npc, Player player) {
        sendPackets(player,
            new ClientboundPlayerInfoUpdatePacket(ClientboundPlayerInfoUpdatePacket.Action.ADD_PLAYER, npc),
            new ClientboundPlayerInfoUpdatePacket(ClientboundPlayerInfoUpdatePacket.Action.UPDATE_DISPLAY_NAME, npc),
            new ClientboundAddEntityPacket(npc, new ServerEntity(npc.level(), npc, 0, false, o -> {}, (o, uuids) -> {}, Set.of()))
        );

        PacketContainer packet2 = new PacketContainer(PacketType.Play.Server.ENTITY_METADATA);
        packet2.getIntegers().write(0, npc.getId());

        WrappedDataWatcher watcher = WrappedDataWatcher.getEntityWatcher(npc.getBukkitEntity()).deepClone();
        watcher.setObject(new WrappedDataWatcher.WrappedDataWatcherObject(17, WrappedDataWatcher.Registry.get(Byte.class)), (byte) 127);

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

        MainPlugin.manager.sendServerPacket(player, packet2);

        sendHeadPacket(npc, npc.getYRot(), npc.getXRot(), player);

        new BukkitRunnable() {
            @Override
            public void run() {
                sendHeadPacket(npc, npc.getYRot(), npc.getXRot(), player);
//                sendPackets(player,
//                        new ClientboundRotateHeadPacket(npc, (byte) ((int) (npc.getYHeadRot() * 256.0F / 360.0F))),
//                        new ClientboundMoveEntityPacket.Rot(npc.getId(),
//                                (byte) (npc.getYRot() * 256.0F / 360.0F),
//                                (byte) (npc.getXRot() * 256.0F / 360.0F),
//                                npc.onGround())
//                );
            }
        }.runTaskLater(MainPlugin.me, 10);
    }

    public static void sendRemovePacket(ServerPlayer npc, Player player) {
        sendPackets(player,new ClientboundRemoveEntitiesPacket(npc.getId()));
    }

    public static void sendRenamePacket(ServerPlayer npc, String name, Player player) {
        MainPlugin.manager.sendServerPacket(player, SomeUtil.changeNamePacket(name, npc.getBukkitEntity()));
    }

    public static void sendTeleportPacket(ServerPlayer npc, Location loc, Player player) {
        MainPlugin.manager.sendServerPacket(player, SomeUtil.changeTeleportPacket(loc, npc.getBukkitEntity()));
    }

    public static void sendHeadPacket(ServerPlayer npc, float yaw, float pitch, Player player) {
        PacketContainer packet2 = new PacketContainer(PacketType.Play.Server.REL_ENTITY_MOVE_LOOK);
        packet2.getIntegers().write(0, npc.getId());

        packet2.getShorts().write(0, (short) 0);
        packet2.getShorts().write(1, (short) 0);
        packet2.getShorts().write(2, (short) 0);

        packet2.getBytes().write(0, (byte) ((int) (yaw * 256.0F / 360.0F)));
        packet2.getBytes().write(1, (byte) ((int) (pitch * 256.0F / 360.0F)));

        packet2.getBooleans().write(0, npc.onGround());

        MainPlugin.manager.sendServerPacket(player, packet2);

        sendPackets(player, new ClientboundRotateHeadPacket(npc, (byte) ((int) (yaw * 256.0F / 360.0F))));
    }
}
