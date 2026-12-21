package ru.themixray.mainplugin.listeners;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.HoverEvent;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerResourcePackStatusEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.event.ResourcePackLoadedEvent;
import ru.themixray.mainplugin.util.CustomTextures;
import ru.themixray.mainplugin.util.SendLog;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ResourcePackListener implements Listener {
    public final JavaPlugin plugin;

    public String resourcepack_url;
    public File resourcepack_file;

    public byte[] resourcepack_hash;

    public Map<UUID,Boolean> has_rp;

    public ResourcePackListener(JavaPlugin plugin) {
        this.plugin = plugin;

        has_rp = new HashMap<>();

        resourcepack_url = "https://sloganmc.ru/other/resourcepack.zip";
        resourcepack_file = Path.of(MainPlugin.me.getDataFolder().getPath(),"/site/other/resourcepack.zip").toFile();

        System.out.println("resourcepack file: "+resourcepack_file);

        reload();

        plugin.getServer().getPluginManager()
                .registerEvents(this,plugin);
    }

    public void reload() {
        resourcepack_hash = createSha1(resourcepack_file);
        has_rp.clear();
        CustomTextures.me.reload();
    }

    public byte[] createSha1(File file) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-1");
            InputStream fis = new FileInputStream(file);
            int n = 0;
            byte[] buffer = new byte[8192];
            while (n != -1) {
                n = fis.read(buffer);
                if (n > 0) {
                    digest.update(buffer, 0, n);
                }
            }
            return digest.digest();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    @EventHandler
    public void onResourcePack(PlayerResourcePackStatusEvent e){
        PlayerResourcePackStatusEvent.Status s = e.getStatus();
        Player p = e.getPlayer();

        if (s == PlayerResourcePackStatusEvent.Status.SUCCESSFULLY_LOADED) {
            has_rp.put(p.getUniqueId(), true);
            Bukkit.getPluginManager().callEvent(new ResourcePackLoadedEvent(p,true));
        } else if (s == PlayerResourcePackStatusEvent.Status.DECLINED) {
            SendLog.sendAlert(p, Component.text("Установите ресурспак, чтобы видеть больше")
                    .hoverEvent(HoverEvent.showText(Component.text(
                            "1. Нажмите на сервер в списке\n" +
                                    "2. [Настроить]\n" +
                                    "3. [Наборы ресурсов: включены]"))));
            has_rp.put(p.getUniqueId(),false);
            Bukkit.getPluginManager().callEvent(new ResourcePackLoadedEvent(p,false));
        } else if (s == PlayerResourcePackStatusEvent.Status.FAILED_DOWNLOAD) {
            has_rp.put(p.getUniqueId(),false);
            Bukkit.getPluginManager().callEvent(new ResourcePackLoadedEvent(p,false));
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onJoin(PlayerJoinEvent e) {
        new BukkitRunnable() {
            public void run() {
                sendResourcePack(e.getPlayer());
            }
        }.runTaskLater(plugin,10);
    }
    @EventHandler
    public void onLeave(PlayerQuitEvent e) {
        has_rp.remove(e.getPlayer().getUniqueId());
    }
    public void sendResourcePack(Player p) {
        p.setResourcePack(resourcepack_url, resourcepack_hash);
    }
    public boolean hasResourcePack(Player p) {
//        if (MainPlugin.is_debug) return true;
        return has_rp.getOrDefault(p.getUniqueId(),false);
//        return p.hasResourcePack();
    }
}
