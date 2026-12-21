package ru.themixray.mainplugin.advancements;

import net.roxeez.advancement.Advancement;
import net.roxeez.advancement.AdvancementCreator;
import net.roxeez.advancement.Context;
import net.roxeez.advancement.trigger.TriggerType;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryPickupItemEvent;
import org.bukkit.plugin.java.JavaPlugin;

public class FirstNetheriteAdvancement implements AdvancementCreator, Listener {
    public static final String ID = "first_netherite";
    public JavaPlugin plugin;
    public CustomAdvancements main;

    public Material MATERIAL = Material.NETHERITE_INGOT;

    @EventHandler
    public void onClick(InventoryClickEvent e) {
        Player p = (Player) e.getWhoClicked();
        if (p.getInventory().contains(MATERIAL)) {
            main.grantAdvancement(p,ID);
        }
    }

    @EventHandler
    public void onPickup(InventoryPickupItemEvent e) {
        if (e.getInventory().getHolder() instanceof Player) {
            Player p = (Player) e.getInventory().getHolder();
            if (e.getInventory().contains(MATERIAL)) {
                main.grantAdvancement(p,ID);
            }
        }
    }

    public FirstNetheriteAdvancement(CustomAdvancements main) {
        this.main = main;
        this.plugin = main.plugin;
        plugin.getServer().getPluginManager()
                .registerEvents(this,plugin);
    }

    public Advancement create(Context context) {
        Advancement advancement = new Advancement(context.getPlugin(), ID);

        advancement.setParent(new NamespacedKey(context.getPlugin(), GetEnchantAdvancement.ID));

        advancement.setDisplay(x -> {
            x.setTitle("Незерит");
            x.setDescription("Сделать первый незерит");
            x.setAnnounce(true);
            x.setToast(true);
            x.setIcon(Material.NETHERITE_INGOT);
        });

        advancement.addCriteria(ID, TriggerType.IMPOSSIBLE, target -> {});

        return advancement;
    }
}