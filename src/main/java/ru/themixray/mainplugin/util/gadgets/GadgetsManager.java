package ru.themixray.mainplugin.util.gadgets;

import org.bukkit.entity.Player;

import java.util.List;

public class GadgetsManager {
    public List<Gadget> gadgets;

    public GadgetsManager(Gadget... gadgets) {
        this.gadgets = List.of(gadgets);
    }

    public void updateGadgets(Player p) {
        for (Gadget g:gadgets) g.update(p);
    }

    public void useGadget(Player p, int index) {
        for (Gadget g:gadgets) {
            if (g.index == index) {
                g.use(p);
                break;
            }
        }
    }
}
