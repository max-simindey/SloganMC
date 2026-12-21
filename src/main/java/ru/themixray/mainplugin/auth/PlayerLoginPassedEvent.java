package ru.themixray.mainplugin.auth;

import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class PlayerLoginPassedEvent extends Event implements Cancellable {
    private static final HandlerList HANDLERS = new HandlerList();

    private Player player;
    private boolean registered;
    private AuthSession session;

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public PlayerLoginPassedEvent(Player player,
                                  boolean registered,
                                  AuthSession session) {
        this.player = player;
        this.registered = registered;
        this.session = session;
    }

    public Player getPlayer() {
        return player;
    }
    public AuthSession getAccount() {
        return session;
    }
    public boolean isRegistered() {
        return registered;
    }

    private boolean cancelled = false;

    @Override
    public boolean isCancelled() {
        return cancelled;
    }

    @Override
    public void setCancelled(boolean cancel) {
        cancelled = cancel;
    }
}