package ru.themixray.mainplugin.util.menu;

import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.*;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.util.CustomTextures;

import java.util.*;

public class ButtonMenu implements Listener {
    public Sound sound;
    public List<button> btns = new ArrayList<>();
    List<String> viewing = new ArrayList<>();
    public String name;
    public int rows;
    public JavaPlugin plugin;
    public boolean default_menu = true;
    public int max_stack_size = 64;

    public ButtonMenu(String name, int rows, JavaPlugin plugin) {
        this(name,rows,Sound.UI_BUTTON_CLICK,plugin);
    }

    public ButtonMenu(String name, int rows,Sound s, JavaPlugin plugin) {
        this.name = name;
        this.rows = rows;
        this.sound = s;
        this.plugin = plugin;
        MainPlugin.me.onDisable.add(()->{
            for (Player p : this.getViewers()) close(p);
        });
        Bukkit.getPluginManager().registerEvents(this, plugin);
    }

    public Inventory generate(Player p) {
        Inventory inv = Bukkit.createInventory(p, rows*9, name);
        inv.setMaxStackSize(max_stack_size);
        for (button b:btns) {
//            System.out.println(b);
            for (int x = b.x; x < (b.x + b.width); x++) {
                for (int y = b.y; y < (b.y + b.height); y++) {
                    ItemStack item = getItem(b.item, b.name, b.lore);
                    inv.setItem(y * 9 + x,item);
//                    System.out.println(item);
                }
            }
        }
        return inv;
    }

    public void close(Player p) {
        if (p.getOpenInventory().getTitle().equals(name))
            p.closeInventory();
    }

    public List<Player> getViewers() {
        List<Player> viewers = new ArrayList<>();
        for (String s : viewing)
            viewers.add(Bukkit.getPlayer(s));
        return viewers;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent e) {
        if (viewing.contains(e.getWhoClicked().getName())) {
            if (e.isShiftClick()) {
                e.setCancelled(true);
                return;
            }
            Inventory destInvent = e.getInventory();
            int slotClicked = e.getRawSlot();
            if (slotClicked < destInvent.getSize()){
                e.setCancelled(true);
                Player p = (Player) e.getWhoClicked();
                if (slotClicked >= 0) {
                    button b = getButton(slotClicked);
                    if (b != null) {
                        close(p);
                        p.playSound(p.getLocation(), sound, 1, 1);
                        if (!b.cb.run(p, b, e.getClick())) open(p);
                    }
                }
            }
        }
    }

    public button getButton(int x,int y) {
        for (button b : btns) {
            if (x >= b.x
                    && y >= b.y
                    && x < b.x+b.width
                    && y < b.y+b.height) {
                return b;
            }
        }
        return null;
    }

    public button getButton(int slot) {
        int x = (slot - (slot / 9) * 9);
        int y = slot / 9;
        for (button b : btns) {
            if (x >= b.x
                    && y >= b.y
                    && x < b.x+b.width
                    && y < b.y+b.height) {
                return b;
            }
        }
        return null;
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        if (viewing.contains(event.getPlayer().getName()))
            viewing.remove(event.getPlayer().getName());
    }

    @EventHandler
    public void onInventoryDrag(InventoryDragEvent event) {
        if (viewing.contains(event.getWhoClicked().getName())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onInventoryPickupItem(InventoryPickupItemEvent event) {
        List<HumanEntity> p = event.getInventory().getViewers();
        for (String s:viewing) {
            if (p.contains(Bukkit.getPlayer(s))) {
                event.setCancelled(true);
                return;
            }
        }
    }

    @EventHandler
    public void onInventoryMoveItem(InventoryMoveItemEvent e) {
        if (!(e.getInitiator().getHolder() instanceof Player)) return;
        String n = ((Player)e.getInitiator().getHolder()).getName();

        for (String s:viewing) {
            if (n.equals(s)) {
                e.setCancelled(true);
                return;
            }
        }
    }

    public InventoryView open(Player p,boolean default_menu) {
        this.default_menu = default_menu;
        return open(p);
    }

    public InventoryView open(Player p) {
        if (this.default_menu)
            if (MainPlugin.me.resourcepack.hasResourcePack(p))
                name = CustomTextures.me.getCustomMenu("menu");
        InventoryView view = p.openInventory(generate(p));
        viewing.add(p.getName());
        return view;
    }

    public void add(onClick cb,
                    ItemStack item,
                    int x,
                    int y,
                    String name,
                    String... lore) {
        this.btns.add(new button(cb,item,x,y,
        1,1,name,lore,null));
    }

    public void add(onClick cb,
                    ItemStack item,
                    int x,
                    int y,
                    int width,
                    int height,
                    String name,
                    String... lore) {
        this.btns.add(new button(cb,item,x,y,
                width,height,name,lore,null));
    }

    public void add(button btn) {
        this.btns.add(btn);
    }

    public static class button {
        public onClick cb;
        public int x;
        public int y;
        public int width;
        public int height;
        public String name;
        public String[] lore;
        public ItemStack item;
        public Map<String,Object> data;

        public button(onClick cb,
                      ItemStack item,
                      int x,
                      int y,
                      int width,
                      int height,
                      String name,
                      String[] lore,
                      Map<String,Object> data) {
            this.cb = cb;
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.name = name;
            this.lore = lore;
            this.item = item;
            this.data = data;
        }

        public button(onClick cb,
                      ItemStack item,
                      int x,
                      int y,
                      String name,
                      String[] lore,
                      Map<String,Object> data) {
            this.cb = cb;
            this.x = x;
            this.y = y;
            this.width = 1;
            this.height = 1;
            this.name = name;
            this.lore = lore;
            this.item = item;
            this.data = data;
        }

        public button clone() {
            return new button(
                    cb,
                    item.clone(),
                    x,y,
                    width,
                    height,
                    name,
                    lore,
                    data == null ? null : new HashMap<>(data));
        }
    }

    public interface onClick {
        default boolean run(Player p, button b, ClickType ct) {
            return run(p);
        }
        boolean run(Player p);
    }

    private ItemStack getItem(ItemStack item, String name, String... lore) {
        ItemMeta im = item.getItemMeta();
        im.setDisplayName(name);
        im.setLore(Arrays.asList(lore));
        item.setItemMeta(im);
        return item;
    }
}
