package ru.themixray.mainplugin.everyday;

import de.tr7zw.nbtapi.NBTItem;
//import net.minecraft.nbt.NBTTagCompound;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.util.CustomTextures;
import ru.themixray.mainplugin.util.SomeUtil;
import ru.themixray.mainplugin.util.LegacyColor;

import java.util.ArrayList;
import java.util.List;

public class GumListener implements Listener {
    private JavaPlugin plugin;

    public List<String> texts;

    public GumListener(JavaPlugin plugin) {
        this.plugin = plugin;

        texts = MainPlugin.me.file.getStringList("anekdots");

        plugin.getServer().getPluginManager().registerEvents(this,plugin);
    }

    @EventHandler
    public void onEat(PlayerItemConsumeEvent e) {
        Player p = e.getPlayer();
        ItemStack item = e.getItem();
        if (item.getType().equals(Material.SUSPICIOUS_STEW)) {
            if (isGum(item)) {
                e.setReplacement(getPaper(item));
            }
        }
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent e) {
        if (e.getAction().isRightClick() && e.getHand() != null) {
            if (e.getHand().equals(EquipmentSlot.HAND)) {
                ItemStack item = e.getItem();
                if (item != null && item.getType().equals(Material.BOWL)) {
                    ItemStack wrap = item.clone();
                    if (isGum(item)) {
                        Player p = e.getPlayer();
                        for (int i = 0; i < p.getInventory().getSize(); i++) {
                            ItemStack s = p.getInventory().getItem(i);
                            if (s != null && s.isSimilar(item)) {
                                if (item.getAmount() - 1 > 0) {
                                    item.setAmount(item.getAmount() - 1);
                                    p.getInventory().setItem(i, item);
                                } else {
                                    p.getInventory().setItem(i, null);
                                }
                                SomeUtil.giveItem(p, getGum(wrap));
                                break;
                            }
                        }
                    }
                }
            }
        }
    }

    public boolean isGum(ItemStack item) {
        NBTItem nmsItem = new NBTItem(item);
        return nmsItem.getKeys().contains("AnekdotIndex");
    }

    public ItemStack getPaper(ItemStack gum) {
        if (!isGum(gum)) return null;
        int index = new NBTItem(gum).getInteger("AnekdotIndex");
        ItemStack item = new ItemStack(Material.PAPER);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(LegacyColor.WHITE +"Анекдот");
        String text = texts.get(index);
        String[] breaks = MainPlugin.me.scoreboard.addLinebreaks(text,30).split("\n");
        List<String> lore = new ArrayList<>();
        for (String s:breaks) lore.add(LegacyColor.WHITE +s);
        meta.setLore(lore);
        item.setItemMeta(meta);
        return item;
    }

    public ItemStack getGum(ItemStack wrap) {
        if (!isGum(wrap)) return null;
        int index = new NBTItem(wrap).getInteger("AnekdotIndex");
        NBTItem nmsItem = new NBTItem(new ItemStack(Material.SUSPICIOUS_STEW));
        nmsItem.setInteger("AnekdotIndex",index);
        ItemStack item = nmsItem.getItem();
        CustomTextures.me.setCustomModel(item, "gum");
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(LegacyColor.WHITE +"Жвачка");
        item.setItemMeta(meta);
        return item;
    }

    public ItemStack getViewGum() {
        ItemStack item = new ItemStack(Material.BOWL);
        CustomTextures.me.setCustomModel(item, "wrap_gum");
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(LegacyColor.RED +"Жвачка Турба");
        item.setItemMeta(meta);
        return item;
    }

    public ItemStack getWrapGum(int index) {
        NBTItem nmsItem = new NBTItem(new ItemStack(Material.BOWL));
        nmsItem.setInteger("AnekdotIndex",index);
        ItemStack item = nmsItem.getItem();
        CustomTextures.me.setCustomModel(item, "wrap_gum");
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(LegacyColor.RED +"Жвачка Турба");
        meta.setLore(List.of(LegacyColor.DARK_RED +"Номер "+(index+1)));
        item.setItemMeta(meta);
        return item;
    }

    public ItemStack getWrapGum() {
        return getWrapGum(SomeUtil.randint(0,texts.size()-1));
    }
}
