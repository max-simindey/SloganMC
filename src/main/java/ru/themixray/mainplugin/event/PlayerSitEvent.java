package ru.themixray.mainplugin.event;

import org.bukkit.Location;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class PlayerSitEvent extends Event {
    private static final HandlerList HANDLERS = new HandlerList();
    private final Player player;
    private final Location location;
    private final ArmorStand armorStand;

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public PlayerSitEvent(Player player, ArmorStand armorStand, Location location) {
        this.player = player;
        this.location = location;
        this.armorStand = armorStand;
    }

    public Player getPlayer() {
        return player;
    }
    public ArmorStand getArmorStand() {
        return armorStand;
    }
    public Location getLocation() {
        return location;
    }
}
