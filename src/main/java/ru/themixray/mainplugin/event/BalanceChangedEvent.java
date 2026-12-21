package ru.themixray.mainplugin.event;

import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class BalanceChangedEvent extends Event {
    private static final HandlerList HANDLERS = new HandlerList();
    private final Player player;
    private final int from;
    private final int to;

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public BalanceChangedEvent(Player player,int from,int to) {
        this.player = player;
        this.from = from;
        this.to = to;
    }

    public Player getPlayer() {
        return player;
    }

    public int getFrom() {
        return from;
    }
    public int getTo() {
        return to;
    }
}
