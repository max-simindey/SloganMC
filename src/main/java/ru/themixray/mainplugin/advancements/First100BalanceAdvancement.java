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
import org.bukkit.plugin.java.JavaPlugin;
import ru.themixray.mainplugin.event.BalanceChangedEvent;

public class First100BalanceAdvancement implements AdvancementCreator, Listener {
    public static final String ID = "first_100_balance";

    public JavaPlugin plugin;
    public CustomAdvancements main;

    public First100BalanceAdvancement(CustomAdvancements main) {
        this.main = main;
        this.plugin = main.plugin;
        plugin.getServer().getPluginManager()
                .registerEvents(this,plugin);
    }

    public Advancement create(Context context) {
        Advancement advancement = new Advancement(context.getPlugin(), ID);

        advancement.setDisplay(x -> {
            x.setTitle("Богаче эль пачо");
            x.setDescription("Заработать первые 100 монет");
            x.setAnnounce(true);
            x.setToast(true);
            x.setIcon(Material.GOLD_NUGGET);
        });

        advancement.setParent(new NamespacedKey(context.getPlugin(), Get10LevelAdvancement.ID));
        advancement.addCriteria(ID, TriggerType.IMPOSSIBLE, trigger -> {});

        return advancement;
    }

    @EventHandler
    public void onMoney(BalanceChangedEvent e) {
        Player p = e.getPlayer();
        if (e.getTo() >= 100) {
            main.grantAdvancement(p,ID);
        }
    }
}