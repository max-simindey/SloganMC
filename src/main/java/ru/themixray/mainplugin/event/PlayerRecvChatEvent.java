package ru.themixray.mainplugin.event;

import net.kyori.adventure.text.TextComponent;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

import java.util.ArrayList;
import java.util.List;

public class PlayerRecvChatEvent extends Event implements Cancellable {
    private static final HandlerList HANDLERS = new HandlerList();

    private final Player player;
    private final Player sender;
    private TextComponent message;
    private boolean isCancelled;

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public PlayerRecvChatEvent(Player player,
                               Player sender,
                               TextComponent msg) {
        this.player = player;
        this.sender = sender;
        this.message = msg;
        this.isCancelled = false;
    }

    public Player getSender() {
        return sender;
    }
    public Player getPlayer() {
        return player;
    }

    public TextComponent getMessage() {
        return message;
    }
    public void setMessage(TextComponent msg) {
        message = msg;
    }

    public void setCancelled(boolean cancel) {
        isCancelled = cancel;
    }
    public boolean isCancelled() {
        return isCancelled;
    }
}
