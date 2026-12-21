package ru.themixray.mainplugin.event;

import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class PlayerDonateEvent extends Event {
    private static final HandlerList HANDLERS = new HandlerList();
    private final DonateType type;
    private final double cost;
    private final String player;
    private final String donate;

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public PlayerDonateEvent(String name,String donate,DonateType type,double cost) {
        this.player = name;
        this.donate = donate;
        this.type = type;
        this.cost = cost;
    }

    public String getPlayer() {
        return player;
    }
    public String getDonate() {
        return donate;
    }
    public DonateType getType() {
        return type;
    }
    public double getCost() {
        return cost;
    }

    public enum DonateType {
        PRIVILEGE,
        BLINS;
    }
}
