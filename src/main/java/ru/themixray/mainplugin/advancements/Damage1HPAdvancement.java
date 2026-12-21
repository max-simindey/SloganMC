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
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.plugin.java.JavaPlugin;

public class Damage1HPAdvancement implements AdvancementCreator, Listener {
    public static final String ID = "damage_1_hp";

    public JavaPlugin plugin;
    public CustomAdvancements main;

    public Damage1HPAdvancement(CustomAdvancements main) {
        this.main = main;
        this.plugin = main.plugin;
        plugin.getServer().getPluginManager()
            .registerEvents(this,plugin);
    }

    public Advancement create(Context context) {
        Advancement advancement = new Advancement(context.getPlugin(), ID);

        advancement.setDisplay(x -> {
            x.setTitle("Повезло повезло");
            x.setDescription("Удариться чтобы осталось 1 хп");
            x.setAnnounce(true);
            x.setToast(true);
            x.setIcon(Material.ROSE_BUSH);
        });

        advancement.setParent(new NamespacedKey(context.getPlugin(), Get10LevelAdvancement.ID));
        advancement.addCriteria("damage_1_hp", TriggerType.IMPOSSIBLE, trigger -> {});

        return advancement;
    }

    @EventHandler
    public void onDamage(EntityDamageEvent e) {
        if (e.getEntity() instanceof Player) {
            Player p = (Player) e.getEntity();
            if (e.getFinalDamage()+1 == p.getHealth()) {
                main.grantAdvancement(p,ID);
            }
        }
    }
}