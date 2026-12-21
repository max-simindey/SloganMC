package ru.themixray.mainplugin.util.gadgets;

import org.bukkit.entity.Player;

public interface GadgetUse {
    void run(Player p, Gadget g);
    boolean canUse(Player p, Gadget g);
}
