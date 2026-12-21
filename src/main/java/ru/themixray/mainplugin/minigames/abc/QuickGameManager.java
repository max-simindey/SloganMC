package ru.themixray.mainplugin.minigames.abc;

import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class QuickGameManager {
    public static List<Minigame> getQuickGames() {
        List<Minigame> ng = new ArrayList<>(Minigames.getMinigames());
        Collections.shuffle(ng);
        ng.sort(Comparator.comparingInt(Minigame::getMaxProcessOnline));
        Collections.reverse(ng);
        return ng;
    }

    public static void teleportToGame(Player p) {
        if (p.getWorld().getName().equals("hub")) {
            List<Minigame> ng = getQuickGames();
            for (Minigame q : ng)
                if (q.joinPlayer(p))
                    return;
        }
    }
}
