package ru.themixray.mainplugin.listeners;

import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.configuration.MemorySection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.flyingtext.HologramManager;
import ru.themixray.mainplugin.minigames.abc.points.PointsManager;
import ru.themixray.mainplugin.minigames.abc.points.PointsType;
import ru.themixray.mainplugin.util.ConfigReader;
import ru.themixray.mainplugin.util.LegacyColor;

import java.util.*;

import static ru.themixray.mainplugin.util.Icons.points;

public class LeadersPointsManager {
    private JavaPlugin plugin;

    private ConfigReader conf;
    private FileConfiguration file;

    private Map<String,List<HologramManager.hologram>> leaders;

    public LeadersPointsManager(JavaPlugin plugin) {
        this.plugin = plugin;

        conf = new ConfigReader(plugin,
        "./", "leaders.yml");
        conf.saveDefaultConfig();
        file = conf.getConfig();

        Map<String,Map<UUID,Chunk>> raw_holo = new HashMap<>();
        for (String s:file.getKeys(false)) {
            Map<UUID,Chunk> uuids = new HashMap<>();
            MemorySection section = (MemorySection)file.get(s);
            for (String i:section.getKeys(false)) {
                String[] ss = section.getString(i).split(",");
                uuids.put(UUID.fromString(i),Bukkit.getWorld(ss[0])
                    .getChunkAt(Integer.parseInt(ss[1]),Integer.parseInt(ss[2])));
            }
            raw_holo.put(s,uuids);
        }

        for (Map<UUID,Chunk> e:raw_holo.values())
            for (Chunk c:e.values()) c.getWorld().loadChunk(c);

        leaders = new HashMap<>();

        new BukkitRunnable() {
            public void run() {
                for (Map.Entry<String, Map<UUID, Chunk>> e:raw_holo.entrySet()) {
                    List<HologramManager.hologram> holos = new ArrayList<>();
                    for (UUID u:e.getValue().keySet())
                        holos.add(MainPlugin.me.holo.getHologram(u));
                    holos.sort(Comparator.comparingDouble(HologramManager.hologram::getY));
                    Collections.reverse(holos);
                    leaders.put(e.getKey(),holos);
                }
            }
        }.runTaskLater(plugin,20);

        new BukkitRunnable() {
            public void run() {
                for (Map.Entry<String,List<HologramManager.hologram>> e:leaders.entrySet()) {
                    HologramManager.hologram title = e.getValue().get(0);
                    List<HologramManager.hologram> places = e.getValue().subList(1,e.getValue().size());
                    if (!title.getText().equals(LegacyColor.DARK_PURPLE + LegacyColor.BOLD +"Лучшие по жетонам:"))
                        title.setText(LegacyColor.DARK_PURPLE + LegacyColor.BOLD +"Лучшие по жетонам:");
                    List<PointsManager.PointsField> fields = MainPlugin.me.points.getFieldsByCount(
                            PointsType.valueOf(e.getKey().toUpperCase()),places.size());
                    for (int i = 0; i < fields.size(); i++) {
                        PointsManager.PointsField f = fields.get(i);
                        String text = LegacyColor.GOLD +LegacyColor.BOLD +(i+1)+". "+LegacyColor.WHITE +MainPlugin.me.points.getRankOnlySymbol(f.getRank())+" "+ f.getPlayer()
                                .getName()+" "+LegacyColor.AQUA + LegacyColor.BOLD +f.getCount()+points();
                        HologramManager.hologram h = places.get(i);
                        if (!h.getText().equals(text)) h.setText(text);
                    }
                }
            }
        }.runTaskTimer(plugin,20*60,20*60);
    }
}
