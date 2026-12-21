package ru.themixray.mainplugin.minigames.abc;

import org.bukkit.entity.Player;
import ru.themixray.mainplugin.util.CustomTextures;
import ru.themixray.mainplugin.util.LegacyColor;

import java.util.List;

public interface Process {
    boolean isFinished();
    boolean isStarted();

    boolean joinPlayer(Player player);
    void quitPlayer(Player player);
    void killPlayer(Player player);

    ProcessPlayer getPlayer(Player player);
    List<? extends ProcessPlayer> getPlayers();
    List<? extends ProcessPlayer> getPlayers(boolean not_left, boolean not_dead);

    void start();
    void finish();
    void delete();

    static void sendJoinMessage(Process process, int max_players, Player player) {
        List<? extends ProcessPlayer> players = process.getPlayers(true, false);

        for (ProcessPlayer pl : players)
            pl.getPlayer().sendMessage(
                    CustomTextures.me.getCustomChar("chat/join") + " " +
                    LegacyColor.WHITE + player.getName() + LegacyColor.GRAY + " присоединился к игре " + LegacyColor.WHITE +
                            "(" + (players.size() + 1) + "/" +max_players + ")");
    }

    static void sendQuitMessage(Process process, int max_players, Player player) {
        List<? extends ProcessPlayer> players = process.getPlayers(true, false);

        for (ProcessPlayer pl : players)
            pl.getPlayer().sendMessage(
                    CustomTextures.me.getCustomChar("chat/quit") + " " +
                            LegacyColor.WHITE + player.getName() + LegacyColor.GRAY + " вышел из игры " + LegacyColor.WHITE +
                            "(" + (players.size()) + "/" +max_players + ")");
    }
}
