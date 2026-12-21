package ru.themixray.mainplugin.listeners;

import org.bukkit.Bukkit;
import org.bukkit.GameRule;
import org.bukkit.World;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.event.WorldTeleportEvent;
import ru.themixray.mainplugin.util.ConfigReader;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;

public class TimeListener implements Listener {
    public ConfigReader conf;
    public FileConfiguration file;
    public List<World> hubs;
    public Map<UUID,Integer> offsets;
    public Map<String,String> times;
    public HttpClient httpClient;

    public TimeListener(JavaPlugin plugin) {
        Bukkit.getPluginManager().registerEvents(this,plugin);

        hubs = new ArrayList<>();
        offsets = new HashMap<>();
        times = new HashMap<>();

        httpClient = HttpClient.newBuilder().version(HttpClient.Version.HTTP_2).connectTimeout(Duration.ofSeconds(1)).build();
        for (World w:Bukkit.getWorlds()) if (!w.getGameRuleValue(GameRule.DO_DAYLIGHT_CYCLE)) hubs.add(w);

        new BukkitRunnable() {
            public void run() {
                for (World w:hubs)
                    for (Player p:w.getPlayers())
                        setTime(p);
            }
        }.runTaskTimer(plugin,60,60);

        MainPlugin.me.onDisable.add(() -> {
            for (Map.Entry<String,String> e:times.entrySet())
                MainPlugin.me.player.getPlayer(e.getKey()).setHubTime(e.getValue());
        });
    }

    public void setTime(Player p) {
        if ((!times.containsKey(p.getName()) || times.get(p.getName()).equals("auto")) && offsets.containsKey(p.getUniqueId())) {
            if (MainPlugin.me.isHalloween) p.setPlayerTime(18000, false);
            else p.setPlayerTime(sec_to_tick(get_seconds(offsets.get(p.getUniqueId()))), false);
        } else if (times.containsKey(p.getName())) {
            if (times.get(p.getName()).equals("day")) {
                p.setPlayerTime(1000, false);
            } else if (times.get(p.getName()).equals("night")) {
                p.setPlayerTime(18000, false);
            }
        }
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        Player p = e.getPlayer();
        times.put(p.getName(),MainPlugin.me.player.getPlayer(p).getHubTime());
        offsets.put(p.getUniqueId(),get_time_offset(p.getAddress().getHostString()));;
        setTime(p);
    }

    @EventHandler
    public void onLeave(PlayerQuitEvent e) {
        Player p = e.getPlayer();
        MainPlugin.me.player.getPlayer(p).setHubTime(times.get(p.getName()));
        times.remove(p.getName());
        offsets.remove(p.getUniqueId());
    }

    @EventHandler
    public void onTeleport(WorldTeleportEvent e) {
        e.getPlayer().resetPlayerTime();
        if (e.getTo() != null && hubs.contains(e.getTo().getWorld()))
            setTime(e.getPlayer());
    }

    public long sec_to_tick(double sec) {
        return (long) (sec/86400d*18000d);
    }

    public int get_time_offset(String ip) {
        try {
            String s = httpClient.send(HttpRequest.newBuilder().timeout(Duration.ofSeconds(1)).GET().uri(
                            URI.create("https://timezoneapi.io/api/ip/?token=ardhlmLWxzJFxSAINmuM&ip="+ip)).build(),
                    HttpResponse.BodyHandlers.ofString()).body();
            int h = Integer.parseInt(((String)((JSONObject)((JSONObject)new JSONParser().parse(s))
                    .get("datetime")).get("offset_gmt")).split(":")[0]);
            return h*60*60;
        } catch (Exception e) {
            try {
                String s = httpClient.send(HttpRequest.newBuilder().timeout(Duration.ofSeconds(1)).GET().uri(
                                URI.create("https://timezoneapi.io/api/ip/?token=ardhlmLWxzJFxSAINmuM")).build(),
                        HttpResponse.BodyHandlers.ofString()).body();
                int h = Integer.parseInt(((String)((JSONObject)((JSONObject)new JSONParser().parse(s))
                        .get("datetime")).get("offset_gmt")).split(":")[0]);
                return h*60*60;
            } catch (Exception e0) {}
        }
        return 0;
    }

    public double get_seconds(int offset) {
        return LocalDateTime.now().toLocalTime().toSecondOfDay()+offset;
    }
}
