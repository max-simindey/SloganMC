package ru.themixray.mainplugin.minigames.abc;

import org.bukkit.World;
import org.bukkit.entity.Player;
import ru.themixray.mainplugin.scoreboard.ScoreMenu;

public interface Minigame {
    String getName();

    Process getProcess(Player player);
    Process getProcess(World world);

    boolean joinPlayer(Player player);
    boolean joinToFriend(Player player, Player friend);

    boolean quitToHub(Player player);

    boolean hasPlayer(Player player);

    ScoreMenu updateScoreboard(Player player, ScoreMenu menu);
    void sendMenu(Player player);

    int getMaxProcessOnline();
    int getTotalOnline();
}
