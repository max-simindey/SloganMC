package ru.themixray.mainplugin.advancements;

import net.roxeez.advancement.Advancement;
import net.roxeez.advancement.AdvancementCreator;
import net.roxeez.advancement.Context;
import net.roxeez.advancement.trigger.TriggerType;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.plugin.java.JavaPlugin;

public class UseBrewingStandAdvancement implements AdvancementCreator, Listener {
    public static final String ID = "use_brewing_stand";

    public JavaPlugin plugin;
    public CustomAdvancements main;

    public UseBrewingStandAdvancement(CustomAdvancements main) {
        this.main = main;
        this.plugin = main.plugin;
        plugin.getServer().getPluginManager()
                .registerEvents(this,plugin);
    }

    public Advancement create(Context context) {
        Advancement advancement = new Advancement(context.getPlugin(), ID);

        advancement.setDisplay(x -> {
            x.setTitle("Зельеварение");
            x.setDescription("Использовать зельеварку");
            x.setAnnounce(true);
            x.setToast(true);
            x.setIcon(Material.BREWING_STAND);
        });

        advancement.setParent(new NamespacedKey(context.getPlugin(), Damage1HPAdvancement.ID));
        advancement.addCriteria(ID, TriggerType.IMPOSSIBLE, trigger -> {});

        return advancement;
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent e) {
        Block b = e.getClickedBlock();
        if (b != null) {
            if (b.getType().equals(Material.BREWING_STAND)) {
                Player p = e.getPlayer();
                main.grantAdvancement(e.getPlayer(),ID);
            }
        }
    }
}