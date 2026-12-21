package ru.themixray.mainplugin.listeners;

import org.bukkit.Material;
import org.bukkit.configuration.MemorySection;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.PrepareAnvilEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import ru.themixray.mainplugin.util.CustomTextures;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class RenamingItemsListener implements Listener {
    private JavaPlugin plugin;
    private List<RenamingItem> items;

    public RenamingItemsListener(JavaPlugin plugin) {
        this.plugin = plugin;

        items = new ArrayList<>();

        MemorySection s = (MemorySection) plugin.getConfig().get("renaming");
        for (Map.Entry<String,Object> e:s.getValues(false).entrySet()) {
            MemorySection s1 = (MemorySection) e.getValue();
            items.add(new RenamingItem(e.getKey(),s1.getString("name"),
                Material.getMaterial(s1.getString("item").toUpperCase())));
        }

        plugin.getServer().getPluginManager().registerEvents(this,plugin);
    }

    public class RenamingItem {
        public String cit;
        public String name;
        public Material item;

        public RenamingItem(String cit, String name, Material item) {
            this.cit = cit;
            this.name = name;
            this.item = item;
        }
    }

    public RenamingItem getItem(String name,Material item) {
        for (RenamingItem i:items) {
            if (i.item.equals(item) && name.contains(i.name)) {
                return i;
            }
        }
        return null;
    }

    @EventHandler
    public void onAnvil(PrepareAnvilEvent e) {
        String n = e.getInventory().getResult().getItemMeta().getDisplayName();
        ItemStack i = e.getInventory().getFirstItem();
        if (i != null) {
            if (e.getResult() != null) {
                RenamingItem r = getItem(n.toLowerCase(), i.getType());
                if (r != null) {
                    e.setResult(CustomTextures.me.setCustomModel(e.getResult(), r.cit));
                }
            }
        }
    }
}
