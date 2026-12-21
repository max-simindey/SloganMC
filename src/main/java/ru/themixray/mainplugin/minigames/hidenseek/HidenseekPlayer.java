package ru.themixray.mainplugin.minigames.hidenseek;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import ru.themixray.mainplugin.minigames.abc.ProcessPlayer;

import java.util.UUID;

public class HidenseekPlayer implements ProcessPlayer {
    public final UUID uuid;
    public final Player player;
    public boolean dead = false;
    public boolean left = false;
    public boolean seeker = false;
    public HidingPlayerInfo hiding = null;
    public int kills = 0;

    public HidenseekPlayer(Player p) {
        this.player = p;
        this.uuid = p.getUniqueId();
    }

    public HidenseekPlayer(UUID p) {
        this.uuid = p;
        this.player = Bukkit.getPlayer(p);
    }

    @Override
    public Player getPlayer() {
        return player;
    }

    @Override
    public String getName() {
        return player.getName();
    }

    @Override
    public boolean isDead() {
        return dead;
    }

    @Override
    public boolean isLeft() {
        return left;
    }
}
