package ru.themixray.mainplugin.event;

import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class ResourcePackLoadedEvent extends Event {
    private static final HandlerList HANDLERS = new HandlerList();
    private final Player player;
    private final boolean has_resourcepack;

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public ResourcePackLoadedEvent(Player player, boolean has_resourcepack) {
        this.player = player;
        this.has_resourcepack = has_resourcepack;
    }

    public Player getPlayer() {
        return player;
    }
    public boolean hasResourcePack() {
        return has_resourcepack;
    }
}
