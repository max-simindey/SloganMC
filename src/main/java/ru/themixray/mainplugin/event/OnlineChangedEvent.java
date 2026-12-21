package ru.themixray.mainplugin.event;

import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class OnlineChangedEvent extends Event {
    private static final HandlerList HANDLERS = new HandlerList();
    private final int online;

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public OnlineChangedEvent(int online) {
        this.online = online;
    }

    public int getOnline() {
        return online;
    }
}
