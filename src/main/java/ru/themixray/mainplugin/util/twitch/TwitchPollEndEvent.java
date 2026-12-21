package ru.themixray.mainplugin.util.twitch;

import com.github.twitch4j.eventsub.domain.PollChoice;
import com.github.twitch4j.eventsub.domain.PollStatus;
import com.github.twitch4j.eventsub.events.ChannelPollEndEvent;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

import java.util.List;

public class TwitchPollEndEvent extends Event {
    private final ChannelPollEndEvent event;

    private static final HandlerList HANDLERS = new HandlerList();

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }

    public TwitchPollEndEvent(ChannelPollEndEvent event) {
        this.event = event;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public String getID() {
        return event.getPollId();
    }
    public List<PollChoice> getChoices() {
        return event.getChoices();
    }
    public PollStatus getStatus() {
        return event.getStatus();
    }
}
