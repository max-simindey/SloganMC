package ru.themixray.mainplugin.event;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import ru.themixray.mainplugin.worlds.WorldInfo;
import ru.themixray.mainplugin.worlds.WorldSection;

public class WorldPreTeleportEvent extends Event {
    private static final HandlerList HANDLERS = new HandlerList();
    private final Player player;
    private final WorldInfo from;
    private final WorldInfo to;
    private final WorldSection fromSection;
    private final WorldSection toSection;
    private final boolean isLast;
    private boolean isCancelled;
    private Location loc;

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public WorldPreTeleportEvent(Player player,
                                 WorldInfo from,
                                 WorldInfo to,
                                 WorldSection fromSection,
                                 WorldSection toSection,
                                 Location loc,
                                 boolean isLast) {
        this.player = player;
        this.from = from;
        this.to = to;
        this.fromSection = fromSection;
        this.toSection = toSection;
        this.loc = loc;
        this.isLast = isLast;
        this.isCancelled = false;
    }

    public Player getPlayer() {
        return player;
    }

    public WorldInfo getFrom() {
        return from;
    }
    public WorldInfo getTo() {
        return to;
    }

    public WorldSection getFromSection() {
        return fromSection;
    }
    public WorldSection getToSection() {
        return toSection;
    }

    public Location getLocation() {
        return loc;
    }
    public void setLocation(Location loc) {
        this.loc = loc;
    }

    public void setCancelled(boolean cancel) {
        this.isCancelled = cancel;
    }

    public boolean isLast() {
        return isLast;
    }
    public boolean isCancelled() {
        return isCancelled;
    }
}

