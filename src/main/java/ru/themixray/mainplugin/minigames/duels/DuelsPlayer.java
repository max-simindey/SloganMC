package ru.themixray.mainplugin.minigames.duels;

import org.bukkit.entity.Player;
import ru.themixray.mainplugin.minigames.abc.ProcessPlayer;

public class DuelsPlayer implements ProcessPlayer {
    public Player player;
    public boolean dead;
    public boolean left;

    public DuelsPlayer(Player player,
                       boolean dead,
                       boolean left) {
        this.player = player;
        this.dead = dead;
        this.left = left;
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
