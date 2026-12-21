package ru.themixray.mainplugin.util.gadgets;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class Gadget {
    public final int index;
    public final int cooldown;
    public final ItemStack item;
    private final ItemStack blocked_item;
    private final GadgetUse use_runnable;

    public Gadget(int index, int cooldown, GadgetUse use, Material m, String name, String blocked_name) {
        this.index = index;
        this.use_runnable = use;
        this.cooldown = cooldown;

        ItemStack item = new ItemStack(m);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(name);
        item.setItemMeta(meta);
        this.item = item;

        item = new ItemStack(Material.BARRIER);
        meta = item.getItemMeta();
        meta.setDisplayName(blocked_name);
        item.setItemMeta(meta);
        this.blocked_item = item;
    }

    public Gadget(int index, int cooldown, GadgetUse use, ItemStack item, String blocked_name) {
        this.index = index;
        this.use_runnable = use;
        this.cooldown = cooldown;
        this.item = item;

        ItemStack item1 = new ItemStack(Material.BARRIER);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(blocked_name);
        item.setItemMeta(meta);
        this.blocked_item = item1;
    }

    public boolean canUse(Player p) {
        return p.getCooldown(item.getType()) <= 0 && use_runnable.canUse(p,this);
    }

    public void use(Player p) {
        if (canUse(p)) {
            use_runnable.run(p,this);
            p.setCooldown(item.getType(),cooldown);
            update(p);
        }
    }

    public void update(Player p) {
        p.getInventory().setItem(index, (canUse(p))?item:blocked_item);
    }
}
