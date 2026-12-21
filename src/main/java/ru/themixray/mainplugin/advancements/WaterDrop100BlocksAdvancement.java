package ru.themixray.mainplugin.advancements;

import net.roxeez.advancement.Advancement;
import net.roxeez.advancement.AdvancementCreator;
import net.roxeez.advancement.Context;
import net.roxeez.advancement.trigger.TriggerType;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Entity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.HashMap;
import java.util.Map;

public class WaterDrop100BlocksAdvancement implements AdvancementCreator, Listener {
    public static final String ID = "water_drop_100_blocks";

    public JavaPlugin plugin;
    public Map<String, Location> start_jump;
    public CustomAdvancements main;

    public WaterDrop100BlocksAdvancement(CustomAdvancements main) {
        this.start_jump = new HashMap<>();
        this.main = main;
        this.plugin = main.plugin;
        plugin.getServer().getPluginManager()
                .registerEvents(this,plugin);
    }

    public Advancement create(Context context) {
        Advancement advancement = new Advancement(context.getPlugin(), ID);

        advancement.setDisplay(x -> {
            x.setTitle("Дрим?");
            x.setDescription("Сделать ватер дроп со 100 блоков");
            x.setAnnounce(true);
            x.setToast(true);
            x.setIcon(Material.WATER_BUCKET);
        });

        advancement.setParent(new NamespacedKey(context.getPlugin(), RootAdvancement.ID));
        advancement.addCriteria(ID, TriggerType.IMPOSSIBLE, trigger -> {});

        return advancement;
    }

    @EventHandler
    public void onMove(PlayerMoveEvent e) {
        Entity en = e.getPlayer();
        new BukkitRunnable() {
            @Override
            public void run() {
                if (en.isOnGround()){
                    if (start_jump.containsKey(e.getPlayer().getName())) {
                        if (e.getFrom().getBlock().getType().equals(Material.WATER)) {
                            if (start_jump.get(e.getPlayer().getName()).distance(e.getFrom()) >= 100) {
                                main.grantAdvancement(e.getPlayer(),ID);
                            }
                        }
                        start_jump.remove(e.getPlayer().getName());
                    }
                } else {
                    if (!start_jump.containsKey(e.getPlayer().getName())) {
                        start_jump.put(e.getPlayer().getName(), e.getFrom());
                    }
                }
            }
        }.runTaskLater(plugin,1);
    }
}