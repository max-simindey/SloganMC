package ru.themixray.mainplugin.minigames.colorbattle;

import org.bukkit.Sound;

import java.util.List;

public class CounterRunnable implements Runnable {
    private final ColorbattleMinigame colorbattleMinigame;
    public String text;
    public List<ColorbattlePlayer> players;
    public float pitch;

    public CounterRunnable(ColorbattleMinigame colorbattleMinigame, String s, List<ColorbattlePlayer> pr, float t) {
        this.colorbattleMinigame = colorbattleMinigame;
        text = s;
        players = pr;
        pitch = t;
    }

    @Override
    public void run() {
        for (ColorbattlePlayer p : players) {
            colorbattleMinigame.sendActionBarTitle(p.player, text);
            p.player.playSound(p.player.getLocation(), Sound.BLOCK_BONE_BLOCK_HIT, 10, pitch);
        }
    }
}
