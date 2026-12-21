package ru.themixray.mainplugin.listeners;

import org.bukkit.Bukkit;
import org.bukkit.configuration.MemorySection;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.flyingtext.HologramManager;
import ru.themixray.mainplugin.npc.NPC;
import ru.themixray.mainplugin.util.SkinFinder;
import ru.themixray.mainplugin.util.LegacyColor;

import java.util.*;

import static ru.themixray.mainplugin.util.Icons.money;

public class RichestPlayersListener implements Listener {
    private JavaPlugin plugin;
    private Map<String,UUID> holo;
    private Map<String,Integer> npc;
    private Map<Integer,Integer> dancing;

    public RichestPlayersListener(JavaPlugin plugin) {
        this.plugin = plugin;

        dancing = new HashMap<>();

        MemorySection m = (MemorySection) MainPlugin.me.file.get("richest");

        String[] ss = m.getString("chunk").split(",");
        Bukkit.getWorld("hub").loadChunk(
            Integer.parseInt(ss[0]),Integer.parseInt(ss[1]));

        holo = new HashMap<>();

        MemorySection hm = (MemorySection) m.get("holo");
        for (Map.Entry<String,Object> e:hm.getValues(true).entrySet())
            holo.put(e.getKey(),UUID.fromString((String) e.getValue()));

        npc = new HashMap<>();

        MemorySection nm = (MemorySection) m.get("npc");
        for (Map.Entry<String,Object> e:nm.getValues(true).entrySet())
            npc.put(e.getKey(),(Integer) e.getValue());

        new BukkitRunnable() {
            public void run() {
                update();
            }
        }.runTaskTimer(plugin,20*60,20*60);
        plugin.getServer().getPluginManager().registerEvents(this,plugin);
    }

    public void update() {
        List<PlayerManager.PlayerField> p = MainPlugin.me.player.getRichestByBalance(10);

        for (Map.Entry<String,UUID> e:holo.entrySet()) {
            HologramManager.hologram h = MainPlugin.me.holo.getHologram(e.getValue());
            String t = "";
            if (e.getKey().startsWith("pos_")) {
                int i = Integer.parseInt(e.getKey().substring(4));
                PlayerManager.PlayerField f = p.get(i-1);
                t = LegacyColor.GOLD + LegacyColor.BOLD +i+". "+LegacyColor.WHITE +f.getName()+" "+ LegacyColor.GOLD + LegacyColor.BOLD +f.getBalance()+LegacyColor.WHITE +money();
            } else if (e.getKey().startsWith("count_")) {
                int i = Integer.parseInt(e.getKey().substring(6));
                PlayerManager.PlayerField f = p.get(i-1);
                t = LegacyColor.GOLD + LegacyColor.BOLD +f.getBalance()+ LegacyColor.WHITE +money();
            } else if (e.getKey().equals("title_holo")) {
                t = LegacyColor.DARK_PURPLE + LegacyColor.BOLD +"Список богачей:";
            }
            if (!h.getText().equals(t)) h.setText(t);
        }

        for (Map.Entry<String,Integer> e:npc.entrySet()) {
            if (e.getKey().startsWith("npc_")) {
                int i = Integer.parseInt(e.getKey().substring(4));
                PlayerManager.PlayerField f = p.get(i - 1);
                NPC n = MainPlugin.me.npc.getNPC(e.getValue());
                if (!n.getName().equals(f.getName())) {
                    n.setName(f.getName());
                    String[] s = SkinFinder.getFromName(f.getName());
                    n.setSkin(s[0], s[1]);
                    n.reload();
                }
            }
        }
    }

    public void dance(NPC n) {
        if (!dancing.containsKey(n.getId())) {
            String key = null;
            for (Map.Entry<String,Integer> e:npc.entrySet()) {
                if (e.getValue() == n.getId()) {
                    key = e.getKey();
                }
            }
            dancing.put(n.getId(),360);
            float syaw = n.getLocation().getYaw();

            new BukkitRunnable() {
                public void run() {
                    dancing.put(n.getId(),dancing.get(n.getId())-1);
                    int k = dancing.get(n.getId());

                    n.sendHeadRotation(syaw+(k*4),0);
                    if (k%7==0)
                        n.sendSneaking(true);
                    if (k%11==0)
                        n.sendSneaking(false);
                    if (k <= 0) {
                        n.sendSneaking(false);
                        n.sendHeadRotation(
                                n.getLocation().getYaw(),
                                n.getLocation().getPitch());
                        dancing.remove(n.getId());
                        cancel();
                    }
                }
            }.runTaskTimer(plugin,1,1);
        }
    }
}
