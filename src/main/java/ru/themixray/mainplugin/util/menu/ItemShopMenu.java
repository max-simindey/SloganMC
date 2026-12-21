package ru.themixray.mainplugin.util.menu;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.money.MoneyBalance;
import ru.themixray.mainplugin.util.SomeUtil;
import ru.themixray.mainplugin.util.LegacyColor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static ru.themixray.mainplugin.util.Icons.money;

public abstract class ItemShopMenu extends ShopMenu {
    public ItemShopMenu(String title) {
        super(title);
    }

    public void add(Player player, ItemStack item, int cost) {
        Map<String,Object> data = new HashMap<>();
        data.put("cost",cost);
        int b = MainPlugin.me.player.getPlayer(player.getName()).getBalance();
        List<String> lore = item.getLore();
        if (lore == null) lore = new ArrayList<>();

        lore.addAll(List.of(LegacyColor.YELLOW + "Цена: " + LegacyColor.GOLD + LegacyColor.BOLD + cost+ LegacyColor.WHITE +money(player)));
        if (b < cost) lore.addAll(List.of("", LegacyColor.RED + "У вас недостаточно монет!"));

        add(item, data,
            item.getItemMeta().getDisplayName(),
            lore.toArray(new String[]{}));
    }


    @Override
    public abstract void onOpen(Player player);

    @Override
    public boolean onClick(Player player, ItemStack item, Map<String, Object> data) {
        MoneyBalance b = MainPlugin.me.money.getBalance(player.getName());
        int cost = (int) data.get("cost");
        if (b.count < cost) return false;
        b.minus(cost);
        SomeUtil.giveItem(player, 
                SomeUtil.renameItem(
                        item,item.getItemMeta().getDisplayName()
                ));
        return true;
    }
}
