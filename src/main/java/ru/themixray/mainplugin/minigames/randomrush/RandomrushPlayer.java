package ru.themixray.mainplugin.minigames.randomrush;

import org.bukkit.entity.Player;
import ru.themixray.mainplugin.minigames.abc.ProcessPlayer;

public class RandomrushPlayer implements ProcessPlayer {
    private Player player;
    private String name;
    private boolean left;
    private boolean dead;
    private int kills;

    public RandomrushPlayer(Player player) {
        this.player = player;
        this.name = player.getName();
        this.dead = false;
        this.left = false;
    }

    @Override
    public Player getPlayer() {
        return player;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public boolean isDead() {
        return dead;
    }

    @Override
    public boolean isLeft() {
        return left;
    }

    public int getKills() {
        return kills;
    }

    public void setKills(int kills) {
        this.kills = kills;
    }

    public void addKill() {
        this.kills++;
    }

    public void setDead(boolean dead) {
        this.dead = dead;
    }

    public void setLeft(boolean left) {
        this.left = left;
    }
}
