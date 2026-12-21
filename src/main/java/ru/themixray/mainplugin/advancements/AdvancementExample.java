package ru.themixray.mainplugin.advancements;

import net.roxeez.advancement.Advancement;
import net.roxeez.advancement.AdvancementCreator;
import net.roxeez.advancement.Context;
import net.roxeez.advancement.display.FrameType;
import net.roxeez.advancement.trigger.TriggerType;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.java.JavaPlugin;

public class AdvancementExample implements Listener,AdvancementCreator {
    public JavaPlugin plugin;
    public CustomAdvancements main;

    public static final String ID = "ADVANCEMENT_ID_HERE";

    public Advancement create(Context context) {
        Advancement advancement = new Advancement(context.getPlugin(), ID);

        advancement.setDisplay(x -> {
            x.setTitle("ADVANCEMENT_TITLE_HERE");
            x.setDescription("ADVANCEMENT_DESCRIPTION_HERE");
            x.setIcon(Material.BARRIER);
            x.setFrame(FrameType.TASK);
            x.setAnnounce(true);
            x.setHidden(false);
            x.setToast(true);
        });

        advancement.addCriteria(ID, TriggerType.IMPOSSIBLE,trigger -> {});

        return advancement;
    }

    public AdvancementExample(CustomAdvancements main) {
        this.main = main;
        this.plugin = main.plugin;

        Bukkit.getPluginManager().registerEvents(this,plugin);
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        main.grantAdvancement(e.getPlayer(),ID);
    }
}
