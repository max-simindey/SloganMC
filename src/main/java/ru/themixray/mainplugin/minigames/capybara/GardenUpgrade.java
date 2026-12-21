package ru.themixray.mainplugin.minigames.capybara;

import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class GardenUpgrade {
    private final CapybaraMinigame capybaraMinigame;
    private int price;
    private Vector upgrade;
    private List<Vector> blocks;

    public GardenUpgrade(CapybaraMinigame capybaraMinigame, Map raw) {
        this.capybaraMinigame = capybaraMinigame;
        price = (int) raw.get("price");
        upgrade = capybaraMinigame.integersToVector((String) raw.get("upgrade"));
        blocks = new ArrayList<>();
        for (Object b : (List<Object>) raw.get("blocks"))
            blocks.add(capybaraMinigame.integersToVector((String) b));
    }

    public int getPrice() {
        return price;
    }

    public Vector getUpgrade() {
        return upgrade;
    }

    public List<Vector> getBlocks() {
        return blocks;
    }
}
