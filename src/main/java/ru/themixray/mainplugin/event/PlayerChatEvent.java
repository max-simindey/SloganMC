package ru.themixray.mainplugin.event;

import net.kyori.adventure.text.TextComponent;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

import java.util.ArrayList;
import java.util.List;

public class PlayerChatEvent extends Event {
    private static final HandlerList HANDLERS = new HandlerList();

    private final Player player;
    private List<Player> recipients;
    private TextComponent message;
    private boolean isCancelled;
    private final String raw_msg;

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public PlayerChatEvent(Player player,
                           TextComponent msg,
                           List<Player> recipients,
                           String raw_msg) {
        this.player = player;
        this.message = msg;
        this.recipients = recipients;
        this.raw_msg = raw_msg;
        this.isCancelled = false;
    }

    public Player getPlayer() {
        return player;
    }

    public List<Player> getRecipients() {
        return new ArrayList<>(recipients);
    }
    public void setRecipients(List<Player> list) {
        recipients = list;
    }

    public TextComponent getMessage() {
        return message;
    }
    public void setMessage(TextComponent msg) {
        message = msg;
    }

    public String getRawMessage() {
        return raw_msg;
    }

    public void setCancelled(boolean cancel) {
        isCancelled = cancel;
    }
    public boolean isCancelled() {
        return isCancelled;
    }
}
