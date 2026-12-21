package ru.themixray.mainplugin.advancements;

import net.roxeez.advancement.Advancement;
import net.roxeez.advancement.AdvancementCreator;
import net.roxeez.advancement.Context;
import net.roxeez.advancement.trigger.TriggerType;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.entity.WanderingTrader;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

public class TraderBuyAdvancement implements AdvancementCreator, Listener {
    public static final String ID = "trader_buy";

    public JavaPlugin plugin;
    public CustomAdvancements main;

    public TraderBuyAdvancement(CustomAdvancements main) {
        this.main = main;
        this.plugin = main.plugin;
        plugin.getServer().getPluginManager()
                .registerEvents(this,plugin);
    }

    public @NotNull Advancement create(Context context) {
        Advancement advancement = new Advancement(context.getPlugin(), ID);

        advancement.setDisplay(x -> {
            x.setTitle("Наконец-то");
            x.setDescription("Открыть торги странствующего торговца");
            x.setAnnounce(true);
            x.setToast(true);
            x.setIcon(Material.EMERALD);
        });

        advancement.setParent(new NamespacedKey(context.getPlugin(), RootAdvancement.ID));
        advancement.addCriteria(ID, TriggerType.IMPOSSIBLE, trigger -> {});

        return advancement;
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent e) {
        if (e.getInventory().getType() != InventoryType.MERCHANT) return;
        if (!(e.getInventory().getHolder() instanceof WanderingTrader)) return;
        Player p = (Player) e.getPlayer();
        main.grantAdvancement(p,ID);
    }

}