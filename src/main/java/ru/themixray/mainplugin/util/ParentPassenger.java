package ru.themixray.mainplugin.util;

import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.event.entity.EntityDismountEvent;
import org.bukkit.event.entity.EntityMountEvent;

import java.util.*;

public class ParentPassenger implements Listener {
    // passenger -> parent
    public Map<UUID, UUID> passengers = new HashMap<>();

    public ParentPassenger(JavaPlugin plugin) {
        Bukkit.getPluginManager().registerEvents(this,plugin);
    }

    @EventHandler
    public void onMount(EntityMountEvent e) {
        passengers.put(e.getEntity().getUniqueId(),e.getMount().getUniqueId());
    }

    @EventHandler
    public void onDismount(EntityDismountEvent e) {
        passengers.remove(e.getEntity().getUniqueId());
    }

    public List<UUID> getPassengers(UUID u) {
        List<UUID> ids = new ArrayList<>();
        for (Map.Entry<UUID,UUID> en:passengers.entrySet())
            if (en.getValue().equals(u))
                ids.add(en.getKey());
        return ids;
    }

    public UUID getParent(UUID u) {
        return passengers.get(u);
    }
}
