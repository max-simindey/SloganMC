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
import org.bukkit.event.player.PlayerExpChangeEvent;
import org.bukkit.plugin.java.JavaPlugin;

public class Get10LevelAdvancement implements AdvancementCreator, Listener {
    public static final String ID = "get_10_level";

    public JavaPlugin plugin;
    public CustomAdvancements main;

    public Get10LevelAdvancement(CustomAdvancements main) {
        this.main = main;
        this.plugin = main.plugin;
        plugin.getServer().getPluginManager()
                .registerEvents(this,plugin);
    }

    public Advancement create(Context context) {
        Advancement advancement = new Advancement(context.getPlugin(), ID);

        advancement.setDisplay(x -> {
            x.setTitle("Как рыба в воде");
            x.setDescription("Набрать 10 левлов опыта");
            x.setAnnounce(true);
            x.setToast(true);
            x.setIcon(Material.EXPERIENCE_BOTTLE);
        });

        advancement.setParent(new NamespacedKey(context.getPlugin(), RootAdvancement.ID));
        advancement.addCriteria(ID, TriggerType.IMPOSSIBLE, trigger -> {});

        return advancement;
    }

    @EventHandler
    public void onExp(PlayerExpChangeEvent e) {
        Player p = e.getPlayer();
        if (p.getExpToLevel() >= 10) {
            main.grantAdvancement(p,ID);
        }
    }
}