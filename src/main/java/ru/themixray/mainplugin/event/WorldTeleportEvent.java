package ru.themixray.mainplugin.event;

import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import ru.themixray.mainplugin.worlds.WorldInfo;
import ru.themixray.mainplugin.worlds.WorldSection;

public class WorldTeleportEvent extends Event {
    private static final HandlerList HANDLERS = new HandlerList();
    private final Player player;
    private final WorldInfo from;
    private final WorldInfo to;
    private final WorldSection fromSection;
    private final WorldSection toSection;

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public WorldTeleportEvent(Player player,
                              WorldInfo from,
                              WorldInfo to,
                              WorldSection fromSection,
                              WorldSection toSection) {
        this.player = player;
        this.from = from;
        this.to = to;
        this.fromSection = fromSection;
        this.toSection = toSection;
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

}

