package ru.themixray.mainplugin.minigames.capybara;

import org.bukkit.Material;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class GardenFood {
    private final CapybaraMinigame capybaraMinigame;
    private Material block_type;
    private Material item_type;
    private List<GardenUpgrade> upgrades;
    private int cost;

    public GardenFood(CapybaraMinigame capybaraMinigame, Map raw) {
        this.capybaraMinigame = capybaraMinigame;
        block_type = Material.getMaterial(((String) raw.get("block_type")).toUpperCase());
        item_type = Material.getMaterial(((String) raw.get("item_type")).toUpperCase());
        cost = (int) raw.get("cost");
        upgrades = new ArrayList<>();
        for (Object o : (List<Object>) raw.get("upgrades"))
            upgrades.add(new GardenUpgrade(capybaraMinigame, (Map) o));
    }

    public int getCost() {
        return cost;
    }

    public Material getBlockType() {
        return block_type;
    }

    public Material getItemType() {
        return item_type;
    }

    public List<GardenUpgrade> getUpgrades() {
        return upgrades;
    }
}
