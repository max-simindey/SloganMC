package ru.themixray.mainplugin.advancements;

import net.roxeez.advancement.Advancement;
import net.roxeez.advancement.AdvancementCreator;
import net.roxeez.advancement.Context;
import net.roxeez.advancement.trigger.TriggerType;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Statistic;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.plugin.java.JavaPlugin;

public class Death100TimesAdvancement implements AdvancementCreator, Listener {
    public static final String ID = "death_100_times";

    public JavaPlugin plugin;
    public CustomAdvancements main;

    public Death100TimesAdvancement(CustomAdvancements main) {
        this.main = main;
        this.plugin = main.plugin;
        plugin.getServer().getPluginManager()
                .registerEvents(this,plugin);
    }

    public Advancement create(Context context) {
        Advancement advancement = new Advancement(context.getPlugin(), ID);

        advancement.setDisplay(x -> {
            x.setTitle("Press F");
            x.setDescription("Умереть 100 раз");
            x.setAnnounce(true);
            x.setToast(true);
            x.setIcon(Material.WITHER_ROSE);
        });

        advancement.setParent(new NamespacedKey(context.getPlugin(), Damage1HPAdvancement.ID));
        advancement.addCriteria(ID, TriggerType.IMPOSSIBLE, trigger -> {});

        return advancement;
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent e) {
        Player p = e.getEntity();
        if (p.getStatistic(Statistic.DEATHS)+1 >= 100) {
            main.grantAdvancement(p,ID);
        }
    }
}