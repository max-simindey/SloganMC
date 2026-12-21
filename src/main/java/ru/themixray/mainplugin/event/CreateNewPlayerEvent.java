package ru.themixray.mainplugin.event;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import ru.themixray.mainplugin.listeners.PlayerManager;

public class CreateNewPlayerEvent extends Event {
    private static final HandlerList HANDLERS = new HandlerList();
    private final Player player;
    private final String raw_player;
    private final PlayerManager.PlayerField field;

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public CreateNewPlayerEvent(String player_name, PlayerManager.PlayerField field) {
        this.raw_player = player_name;
        this.player = Bukkit.getPlayer(raw_player);
        this.field = field;
    }

    public Player getPlayer() {
        return player;
    }
    public String getPlayerName() {
        return raw_player;
    }
    public PlayerManager.PlayerField getField() {
        return field;
    }
}
