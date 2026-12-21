package ru.themixray.mainplugin.trade;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.*;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.util.CustomTextures;
import ru.themixray.mainplugin.util.SomeUtil;
import ru.themixray.mainplugin.util.LegacyColor;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class TradeListener implements Listener {
    public JavaPlugin plugin;
    public List<trading> trades = new ArrayList<>();

    public TradeListener(JavaPlugin plugin) {
        this.plugin = plugin;
        new TradeCommand(plugin,this);
        plugin.getServer().getPluginManager().registerEvents(this,plugin);
    }

    @EventHandler
    public void onInvMove(InventoryMoveItemEvent e) {
        for (trading t:trades) {
            if (t.buyer_inventory.equals(e.getDestination()) ||
                t.seller_inventory.equals(e.getDestination()) ||
                t.buyer_inventory.equals(e.getSource()) ||
                t.seller_inventory.equals(e.getSource())) {
                e.setCancelled(true);
                return;
            }
        }
    }

    @EventHandler
    public void onInvClick(InventoryClickEvent e) {
        for (trading t:trades) {
            if (t.buyer_inventory.equals(e.getClickedInventory())) {
                e.setCancelled(true);
                if (e.getSlot() == index(List.of(3,5))) {
                    t.buyer_accept = !t.buyer_accept;
                    ItemStack item;
                    if (t.buyer_accept)
                        item = acceptItem();
                    else item = denyItem();
                    t.buyer_inventory.setItem(index(List.of(3, 5)), item);
                    t.buyer.updateInventory();
                    t.seller_inventory.setItem(index(List.of(3, 5)), item);
                    t.seller.updateInventory();

                    if (t.seller_accept && t.buyer_accept) t.successfulClose();
                    return;
                } else {
                    List<Integer> c = cords(e.getSlot());
                    if (c.get(0) < 4 && c.get(1) < 4) {
                        t.seller_inventory.setItem(e.getSlot(),e.getCursor());
                        t.seller.updateInventory();
                        t.denyItems();
                        e.setCancelled(false);
                    } else {
                        e.setCancelled(true);
                        return;
                    }
                }
            } else if (t.seller_inventory.equals(e.getClickedInventory())) {
                e.setCancelled(true);
                if (e.getSlot() == index(List.of(5,5))) {
                    t.seller_accept = !t.seller_accept;
                    ItemStack item;
                    if (t.seller_accept)
                        item = acceptItem();
                    else item = denyItem();
                    t.buyer_inventory.setItem(index(List.of(5, 5)), item);
                    t.buyer.updateInventory();
                    t.seller_inventory.setItem(index(List.of(5, 5)), item);
                    t.seller.updateInventory();

                    if (t.seller_accept && t.buyer_accept) t.successfulClose();
                    return;
                } else {
                    List<Integer> c = cords(e.getSlot());
                    if (c.get(0) > 4 && c.get(0) < 9 && c.get(1) <= 3) {
                        t.buyer_inventory.setItem(e.getSlot(),e.getCursor());
                        t.buyer.updateInventory();
                        t.denyItems();
                        e.setCancelled(false);
                    } else {
                        e.setCancelled(true);
                        return;
                    }
                }
            }
        }
    }

    @EventHandler
    public void onInvClose(InventoryCloseEvent e) {
        for (trading t:trades) {
            if (t.buyer_inventory.equals(e.getInventory()) ||
                t.seller_inventory.equals(e.getInventory())) {
                t.failedClose();
                return;
            }
        }
    }

    @EventHandler
    public void onInvDrag(InventoryDragEvent e) {
        for (trading t:trades) {
            if (t.buyer_inventory.equals(e.getInventory())) {
                for (Map.Entry<Integer,ItemStack> en:e.getNewItems().entrySet()) {
                    List<Integer> c = cords(en.getKey());
                    if (c.get(0) < 4 && c.get(1) < 4) {
                        t.seller_inventory.setItem(en.getKey(),en.getValue());
                        t.seller.updateInventory();
                        t.denyItems();
                        e.setCancelled(false);
                    } else {
                        e.setCancelled(true);
                        return;
                    }
                }
            } else if (t.seller_inventory.equals(e.getInventory())) {
                for (Map.Entry<Integer,ItemStack> en:e.getNewItems().entrySet()) {
                    List<Integer> c = cords(en.getKey());
                    if (c.get(0) > 4 && c.get(0) < 9 && c.get(1) <= 3) {
                        t.buyer_inventory.setItem(en.getKey(),en.getValue());
                        t.buyer.updateInventory();
                        t.denyItems();
                        e.setCancelled(false);
                    } else {
                        e.setCancelled(true);
                        return;
                    }
                }
            }
        }
    }

    public List<Integer> cords(int i) {
        for (int y = 0; y < 6; y++)
            for (int x = 0; x < 9; x++)
                if (y * 9 + x == i) return List.of(x, y);
        return List.of(0,0);
    }

    public int index(List<Integer> l) {
        return l.get(1)*9+l.get(0);
    }

    public ItemStack acceptItem() {
        ItemStack item = new ItemStack(Material.LIME_DYE);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(LegacyColor.GREEN +"Согласен");
        item.setItemMeta(meta);
        return CustomTextures.me.setCustomModel(item,"yes");
    }

    public ItemStack denyItem() {
        ItemStack item = new ItemStack(Material.RED_DYE);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(LegacyColor.RED +"Не согласен");
        item.setItemMeta(meta);
        return CustomTextures.me.setCustomModel(item,"no");
    }

    public void startTrade(Player buyer,Player seller) {
        trades.add(new TradeListener.trading(buyer,seller));
    }

    public class trading {
        public Inventory buyer_inventory;
        public Inventory seller_inventory;
        public boolean buyer_accept = false;
        public boolean seller_accept = false;
        public Player buyer;
        public Player seller;

        public trading(Player buyer,
                       Player seller) {
            if (MainPlugin.me.resourcepack.hasResourcePack(buyer))
                buyer_inventory = Bukkit.createInventory(null,6*9,CustomTextures.me.getCustomMenu("trade-left"));
            else buyer_inventory = Bukkit.createInventory(null,6*9,"Трейд меню");

            if (MainPlugin.me.resourcepack.hasResourcePack(seller))
                seller_inventory = Bukkit.createInventory(null,6*9,CustomTextures.me.getCustomMenu("trade-right"));
            else seller_inventory = Bukkit.createInventory(null,6*9,"Трейд меню");

            ItemStack none_item = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
            ItemMeta none_meta = none_item.getItemMeta();
            none_meta.setDisplayName(LegacyColor.GRAY +"Пусто");
            none_item.setItemMeta(none_meta);

            buyer_inventory.setItem(index(List.of(3,5)),denyItem());
            buyer_inventory.setItem(index(List.of(5,5)),denyItem());

            if (!MainPlugin.me.resourcepack.hasResourcePack(buyer)) {
                for (int i = 0; i < 6; i++)
                    buyer_inventory.setItem(index(List.of(4, i)), none_item);
                for (int i = 0; i < 9; i++)
                    buyer_inventory.setItem(index(List.of(i, 4)), none_item);
                for (int i = 0; i < 3; i++)
                    buyer_inventory.setItem(index(List.of(i, 5)), none_item);
                for (int i = 0; i < 3; i++)
                    buyer_inventory.setItem(index(List.of(6 + i, 5)), none_item);
            }

            seller_inventory.setItem(index(List.of(3,5)),denyItem());
            seller_inventory.setItem(index(List.of(5,5)),denyItem());

            if (!MainPlugin.me.resourcepack.hasResourcePack(seller)) {
                for (int i = 0; i < 6; i++)
                    seller_inventory.setItem(index(List.of(4, i)), none_item);
                for (int i = 0; i < 9; i++)
                    seller_inventory.setItem(index(List.of(i, 4)), none_item);
                for (int i = 0; i < 3; i++)
                    seller_inventory.setItem(index(List.of(i, 5)), none_item);
                for (int i = 0; i < 3; i++)
                    seller_inventory.setItem(index(List.of(6 + i, 5)), none_item);
            }

            this.buyer = buyer;
            this.seller = seller;

            this.buyer.openInventory(buyer_inventory);
            this.seller.openInventory(seller_inventory);
        }

        public void denyItems() {
            buyer_accept = false;
            seller_accept = false;

            ItemStack item = denyItem();

            buyer_inventory.setItem(index(List.of(5, 5)), item);
            buyer_inventory.setItem(index(List.of(3, 5)), item);
            buyer.updateInventory();

            seller_inventory.setItem(index(List.of(5, 5)), item);
            seller_inventory.setItem(index(List.of(3, 5)), item);
            seller.updateInventory();
        }

        public void successfulClose() {
            for (int x = 0; x < 4; x++) {
                for (int y = 0; y < 4; y++) {
                    ItemStack item = buyer_inventory.getItem(index(List.of(x,y)));
                    if (item != null) SomeUtil.giveItem(seller, item);
                }
            }

            for (int x = 5; x < 9; x++) {
                for (int y = 0; y < 4; y++) {
                    ItemStack item = seller_inventory.getItem(index(List.of(x,y)));
                    if (item != null) SomeUtil.giveItem(buyer, item);
                }
            }
            close();
        }

        public void failedClose() {
            for (int x = 0; x < 4; x++) {
                for (int y = 0; y < 4; y++) {
                    ItemStack item = buyer_inventory.getItem(index(List.of(x,y)));
                    if (item != null) SomeUtil.giveItem(buyer, item);
                }
            }

            for (int x = 5; x < 9; x++) {
                for (int y = 0; y < 4; y++) {
                    ItemStack item = seller_inventory.getItem(index(List.of(x,y)));
                    if (item != null) SomeUtil.giveItem(seller, item);
                }
            }
            close();
        }

        public void close() {
            trades.remove(this);
            buyer.closeInventory();
            seller.closeInventory();
        }
    }
}
