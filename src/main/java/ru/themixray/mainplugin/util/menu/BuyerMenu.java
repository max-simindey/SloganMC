package ru.themixray.mainplugin.util.menu;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.util.CustomTextures;

import java.util.*;

public abstract class BuyerMenu implements Listener {
    private Map<UUID, Inventory> inventories;

    public BuyerMenu(JavaPlugin plugin) {
        inventories = new HashMap<>();

        Bukkit.getPluginManager().registerEvents(this, plugin);
    }

    public void openBuyerMenu(Player p) {
        Inventory i = Bukkit.createInventory(null,getRows() * 9,
                MainPlugin.me.resourcepack.hasResourcePack(p) ?
                        CustomTextures.me.getCustomMenu("buyer_menu") :
                        getTitle());
        p.openInventory(i);
        inventories.put(p.getUniqueId(),i);
    }

    @EventHandler
    public void onCloseInventory(InventoryCloseEvent e) {
        Player p = (Player) e.getPlayer();
        if (inventories.containsValue(e.getInventory())) {
            List<ItemStack> items = new ArrayList<>(
                    Arrays.stream(e.getInventory().getContents()).filter(
                            (o) -> o != null && !o.isEmpty() && !o.getType().isAir()
                    ).toList()
            );
            if (!items.isEmpty()) onBuy(p, items);
        }
    }

    public abstract String getTitle();
    public abstract int getRows();

    public abstract void onBuy(Player player, List<ItemStack> items);
}
