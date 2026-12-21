package ru.themixray.mainplugin.advancements;

import net.roxeez.advancement.Advancement;
import net.roxeez.advancement.AdvancementCreator;
import net.roxeez.advancement.Context;
import net.roxeez.advancement.display.FrameType;
import net.roxeez.advancement.trigger.TriggerType;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;

public class EndDenlix3Advancement implements Listener, AdvancementCreator {
    public JavaPlugin plugin;
    public CustomAdvancements main;

    public static final String ID = "denlix3_end_opening";

    public Advancement create(Context context) {
        Advancement advancement = new Advancement(context.getPlugin(), ID);

        advancement.setDisplay(x -> {
            x.setTitle("Открытие Энда ДВ3");
            x.setDescription("Открытие Энда на денликс выживании 3");
            x.setIcon(Material.END_CRYSTAL);
            x.setFrame(FrameType.CHALLENGE);
            x.setAnnounce(true);
            x.setHidden(true);
            x.setToast(true);
        });

        advancement.addCriteria(ID, TriggerType.IMPOSSIBLE, trigger -> {});

        return advancement;
    }

    public EndDenlix3Advancement(CustomAdvancements main) {
        this.main = main;
        this.plugin = main.plugin;

        Bukkit.getPluginManager().registerEvents(this,plugin);
    }
}