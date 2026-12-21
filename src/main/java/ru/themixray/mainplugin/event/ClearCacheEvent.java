package ru.themixray.mainplugin.event;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import ru.themixray.mainplugin.MainPlugin;

import java.util.*;

public class ClearCacheEvent extends Event {
    private static final HandlerList HANDLERS = new HandlerList();

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public List<Player> players;
    public Set<String> players_name;

    public List<Player> getPlayers() {
        return players;
    }

    public Set<String> getPlayersName() {
        return players_name;
    }

    public ClearCacheEvent() {
        MainPlugin.me.getLogger().info("Clearing cache...");
        players = (List<Player>) Bukkit.getOnlinePlayers();
        players_name = new HashSet<>();
        for (Player p: players) players_name.add(p.getName());
    }
}
