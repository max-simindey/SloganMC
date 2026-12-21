package ru.themixray.mainplugin.minigames.bedwars;

import org.bukkit.util.Vector;

public class BedwarsIsland {
    public Vector spawn;
    public Vector left_trader;
    public Vector right_trader;

    public BedwarsIsland(
            Vector s,
            Vector lt,
            Vector rt) {
        spawn = s;
        left_trader = lt;
        right_trader = rt;
    }
}
