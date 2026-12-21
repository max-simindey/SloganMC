package ru.themixray.mainplugin.minigames.abc;

import org.bukkit.entity.Player;

public interface ProcessPlayer {
    Player getPlayer();
    String getName();

    boolean isDead();
    boolean isLeft();
}
