package ru.themixray.mainplugin.minigames.abc;

import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Minigames {
    private static Map<String, Minigame> minigames = new HashMap<>();

    public static void registerMinigame(Minigame minigame) {
        minigames.put(minigame.getName(), minigame);
    }

    public static List<Minigame> getMinigames() {
        return new ArrayList<>(minigames.values());
    }

    public static Minigame getMinigame(String name) {
        return minigames.get(name);
    }

    public static boolean inMinigame(Player player) {
        for (Minigame m : minigames.values())
            if (m.hasPlayer(player))
                return true;
        return false;
    }

    public static Minigame getMinigame(Player player) {
        for (Minigame m : minigames.values())
            if (m.hasPlayer(player))
                return m;
        return null;
    }

    public static Process getProcess(Player player) {
        Minigame m = getMinigame(player);
        if (m != null) return m.getProcess(player);
        return null;
    }

    public static void joinMinigame(Minigame minigame, Player player) {
        minigame.joinPlayer(player);
    }

    public static void joinMinigame(String minigame, Player player) {
        joinMinigame(getMinigame(minigame), player);
    }
}
