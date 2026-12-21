package ru.themixray.mainplugin.minigames.colorbattle;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import ru.themixray.mainplugin.minigames.abc.ProcessPlayer;

import java.util.UUID;

public class ColorbattlePlayer implements ProcessPlayer {
    public final UUID uuid;
    public final Player player;
    public boolean dead = false;
    public boolean left = false;
    public int death_place = -1;

    public ColorbattlePlayer(Player p) {
        player = p;
        uuid = p.getUniqueId();
    }

    public ColorbattlePlayer(UUID p) {
        uuid = p;
        player = Bukkit.getPlayer(p);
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
