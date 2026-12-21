package ru.themixray.mainplugin.util.menu;

import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.util.CustomTextures;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public abstract class ShopMenu {
    public class ShopItem {
        public ItemStack item;
        public Map<String,Object> data;
        public String name;
        public String[] lore;

        public ShopItem(ItemStack item,
                        Map<String,Object> data,
                        String name,
                        String... lore) {
            this.item = item;
            this.data = data;
            this.name = name;
            this.lore = lore;
        }
    }

    public class ShopSplitter extends ShopItem {
        public ShopSplitter() {
            super(null,null,null, (String) null);
        }
    }

    public List<ShopItem> items;
    public String title;

    public ShopMenu(String title) {
        this.title = title;
        this.items = new ArrayList<>();
    }

    public void addSplitter() {
        items.add(new ShopSplitter());
    }

    public void add(ItemStack item,
                    Map<String,Object> data) {
        items.add(new ShopItem(item,data,
            item.getItemMeta().getDisplayName(),
            item.getItemMeta().getLore().toArray(new String[]{})));
    }

    public void add(ItemStack item,
                    Map<String,Object> data,
                    String name,
                    String... lore) {
        items.add(new ShopItem(item,data,name,lore));
    }

    public abstract void onOpen(Player player);
    public abstract boolean onClick(Player player, ItemStack item, Map<String,Object> data);

    public int getHeight() {
        int x = 0;
        int y = 0;
        for (ShopItem i:items) {
            if (i instanceof ShopSplitter) {
                y += 1;
                x = 0;
                continue;
            }

            x += 1;
            if (x == 9) {
                y += 1;
                x = 0;
            }
        }
        return y + 2;
    }

    public void open(Player p) {
        onOpen(p);
        ButtonMenu menu = new ButtonMenu(
                MainPlugin.me.resourcepack.hasResourcePack(p) ?
                CustomTextures.me.getCustomMenu("shop_menu") : title,
                getHeight(), MainPlugin.me);

        int x = 0;
        int y = 0;
        for (ShopItem i:items) {
            if (i instanceof ShopSplitter) {
                y += 1;
                x = 0;
                continue;
            }

            menu.add(new ButtonMenu.button(new ButtonMenu.onClick() {
                public boolean run(Player p, ButtonMenu.button b, ClickType ct) {
                    return onClick(p, b.item, b.data);
                }
                public boolean run(Player p) {
                    return false;
                }
            },i.item,x,y,i.name,i.lore,i.data));

            x += 1;
            if (x == 9) {
                y += 1;
                x = 0;
            }
        }

        menu.open(p,false);
    }
}
