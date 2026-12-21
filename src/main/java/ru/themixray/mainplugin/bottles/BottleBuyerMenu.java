package ru.themixray.mainplugin.bottles;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.util.SomeUtil;
import ru.themixray.mainplugin.util.menu.BuyerMenu;

import java.util.List;

public class BottleBuyerMenu extends BuyerMenu {
    private final BottlesManager manager;

    public BottleBuyerMenu(JavaPlugin plugin, BottlesManager manager) {
        super(plugin);
        this.manager = manager;
    }

    @Override
    public String getTitle() {
        return "Скупщик бутылок";
    }

    @Override
    public int getRows() {
        return 3;
    }

    @Override
    public void onBuy(Player player, List<ItemStack> items) {
        float cost = 0;

        for (ItemStack item : items) {
            BottleType type = manager.getBottleType(item);

            if (type != null) {
                cost += type.getCost() * item.getAmount();
            } else {
                SomeUtil.giveItem(player, item);
            }
        }

        MainPlugin.me.money.getBalance(player.getName()).plus(Math.round(cost));
    }
}
