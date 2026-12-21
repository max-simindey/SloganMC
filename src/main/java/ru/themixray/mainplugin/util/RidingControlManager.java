package ru.themixray.mainplugin.util;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.events.ListenerPriority;
import com.comphenix.protocol.events.PacketAdapter;
import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.events.PacketEvent;
import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Sittable;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Vector;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.event.ClearCacheEvent;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

public class RidingControlManager implements Listener {
    public JavaPlugin plugin;
    public Map<Player,Entity> vehicles;

    public RidingControlManager(JavaPlugin plugin) {
        this.plugin = plugin;
        this.vehicles = new HashMap<>();

        MainPlugin.manager.addPacketListener(new PacketAdapter(plugin, ListenerPriority.NORMAL, PacketType.Play.Client.STEER_VEHICLE) {
            @Override
            public void onPacketReceiving(PacketEvent event) {
                if (event.getPacketType() == PacketType.Play.Client.STEER_VEHICLE) {
                    PacketContainer pc = event.getPacket();
                    Player player = event.getPlayer();
                    Entity vehicle = player.getVehicle();
                    if (vehicles.containsKey(player) && vehicles.get(player).equals(vehicle)) {
                        if (!(vehicle instanceof Sittable) || !((Sittable)vehicle).isSitting()) {
                            float side = pc.getFloat().read(0);
                            float forw = pc.getFloat().read(1);
                            boolean jump = pc.getBooleans().read(0);

                            Vector vel = getVelocityVector(vehicle.getVelocity(), player, side, forw);
                            vehicle.setVelocity(vel);
                            if (jump && vehicle.isOnGround()) {
                                vehicle.setVelocity(vehicle.getVelocity().setY(0.5));
                            }
                            vehicle.setRotation(player.getEyeLocation().getYaw(), player.getEyeLocation().getPitch());
                        }
                    }
                }
            }
        });

        Bukkit.getPluginManager().registerEvents(this,plugin);
    }

    private Vector getVelocityVector(Vector vector, Player player, float side, float forw) {
        vector.setX(0.0);
        vector.setZ(0.0);
        Vector mot = new Vector(forw * -1.0, 0, side);

        if (mot.length() > 0.0) {
            mot.rotateAroundY(Math.toRadians(player.getLocation().getYaw() * -1.0F + 90.0F));
            mot.normalize().multiply(0.25F);
        }
        return mot.add(vector);
    }

    @EventHandler
    public void onClear(ClearCacheEvent e) {
        for (Player p:new HashSet<>(vehicles.keySet()))
            if (!e.getPlayersName().contains(p.getName()))
                vehicles.remove(p);
        MainPlugin.me.getLogger().info("Cleared riding control cache!");
    }
}
