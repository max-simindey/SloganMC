package ru.themixray.mainplugin.event;

import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.bukkit.scoreboard.Scoreboard;

public class ScoreboardCreateEvent extends Event {
    private static final HandlerList HANDLERS = new HandlerList();
    private final Player player;
    private final Scoreboard sb;

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public ScoreboardCreateEvent(Player player,
                                 Scoreboard sb) {
        this.player = player;
        this.sb = sb;
    }

    public Player getPlayer() {
        return player;
    }
    public Scoreboard getScoreboard() {
        return sb;
    }
}

