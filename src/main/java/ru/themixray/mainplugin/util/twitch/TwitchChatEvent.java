package ru.themixray.mainplugin.util.twitch;

import com.github.twitch4j.chat.events.channel.ChannelMessageEvent;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class TwitchChatEvent extends Event {
    private final ChannelMessageEvent event;

    private static final HandlerList HANDLERS = new HandlerList();

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }

    public TwitchChatEvent(ChannelMessageEvent event) {
        this.event = event;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public String getNonce() {
        return event.getNonce();
    }
    public String getUserID() {
        return event.getUser().getId();
    }
    public String getUsername() {
        return event.getUser().getName();
    }
    public String getMessage() {
        return event.getMessage();
    }
}
