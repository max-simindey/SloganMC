package ru.themixray.mainplugin.advancements;

import net.roxeez.advancement.Advancement;
import net.roxeez.advancement.AdvancementCreator;
import net.roxeez.advancement.Context;
import net.roxeez.advancement.display.FrameType;
import net.roxeez.advancement.trigger.TriggerType;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.java.JavaPlugin;

public class RootAdvancement implements Listener, AdvancementCreator {
    public JavaPlugin plugin;
    public CustomAdvancements main;

    public static final String ID = "server";

    public Advancement create(Context context) {
        Advancement advancement = new Advancement(context.getPlugin(), ID);

        advancement.setDisplay(x -> {
            x.setTitle("Ачивки сервера");
            x.setDescription("Жесткие серверные ачивки");
            x.setBackground(NamespacedKey.minecraft("textures/block/blackstone.png"));
            x.setIcon(Material.GOLD_BLOCK);
            x.setFrame(FrameType.TASK);
            x.setAnnounce(false);
            x.setHidden(false);
            x.setToast(false);
        });

        advancement.addCriteria(ID, TriggerType.IMPOSSIBLE, trigger -> {});

        return advancement;
    }

    public RootAdvancement(CustomAdvancements main) {
        this.main = main;
        this.plugin = main.plugin;

        Bukkit.getPluginManager().registerEvents(this,plugin);
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        main.grantAdvancement(e.getPlayer(),ID);
    }
}
