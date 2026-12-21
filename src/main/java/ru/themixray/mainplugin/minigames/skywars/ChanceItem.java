package ru.themixray.mainplugin.minigames.skywars;

import org.bukkit.inventory.ItemStack;

import static ru.themixray.mainplugin.util.SomeUtil.randint;

public class ChanceItem {
    private final int chance;
    private final ItemStack item;

    public ChanceItem(ItemStack item, int chance) {
        this.chance = chance;
        this.item = item;
    }

    public boolean check() {
        return randint(0, 100) <= chance;
    }

    public ItemStack getItem() {
        return item;
    }
}
