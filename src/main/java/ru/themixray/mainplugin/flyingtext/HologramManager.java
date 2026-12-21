package ru.themixray.mainplugin.flyingtext;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.events.ListenerPriority;
import com.comphenix.protocol.events.PacketAdapter;
import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.events.PacketEvent;
import com.comphenix.protocol.wrappers.WrappedDataWatcher;
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.configuration.MemorySection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.craftbukkit.v1_21_R5.entity.CraftPlayer;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import ru.themixray.mainplugin.minigames.bedwars.BedwarsProcess;
import ru.themixray.mainplugin.minigames.colorbattle.ColorbattleProcess;
import ru.themixray.mainplugin.minigames.duels.DuelsProcess;
import ru.themixray.mainplugin.minigames.hidenseek.HidenseekProcess;
import ru.themixray.mainplugin.minigames.skywars.SkywarsProcess;
import ru.themixray.mainplugin.minigames.tntrun.TntrunProcess;
import ru.themixray.mainplugin.util.ConfigReader;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.util.SomeUtil;
import ru.themixray.mainplugin.util.LegacyColor;
import ru.themixray.mainplugin.worlds.WorldInfo;

import java.util.*;
import java.util.logging.Level;

public class HologramManager implements Listener {
//    public PlayerHologramListener ph;
    private ConfigReader conf;
    private FileConfiguration file;
    private JavaPlugin plugin;
    public List<hologram> holograms;

    public HologramManager(JavaPlugin plugin) {
        this.plugin = plugin;
        this.conf = new ConfigReader(plugin,
        "./","holograms.yml");
        this.conf.saveDefaultConfig();
        this.file = this.conf.getConfig();

        holograms = new ArrayList<>();
        for (String i:file.getStringList("ids"))
            holograms.add(new hologram(UUID.fromString(i)));

        new FlyingTextCommand(plugin,this);
        //new HurtListener(plugin,this);

        MainPlugin.manager.addPacketListener(new PacketAdapter(plugin, ListenerPriority.NORMAL, PacketType.Play.Server.ENTITY_METADATA) {
            public void onPacketSending(PacketEvent e) {
                if (e.getPacketType() != PacketType.Play.Server.ENTITY_METADATA) return;

                PacketContainer packet = e.getPacket();
                Entity entity = packet.getEntityModifier(e).read(0);

                if (entity == null) return;
                for (hologram h:holograms) {
                    if (h.entity != null && entity.getUniqueId().equals(h.getUniqueID())) {
                        String text = h.getTextFor(e.getPlayer());
                        if (text == null) return;
                        e.setPacket(SomeUtil.changeNamePacket(text,entity));
                        return;
                    }
                }
            }
        });

        new BukkitRunnable() {
            public void run() {
                custom_holos();
            }
        }.runTaskLater(plugin,20);

        MainPlugin.me.onDisable.add(()->{
            List<String> ids = new ArrayList<>();
            for (hologram h:holograms)
                if (h.entity != null)
                    ids.add(h.getUniqueID().toString());
            file.set("ids",ids);
            conf.saveConfig();
        });

        Bukkit.getServer().getPluginManager()
            .registerEvents(this,plugin);
    }

    class players_holo {
        public hologram me;
        public UUID uuid;
        public int last_count = 0;

        public players_holo(String uuid) {
            this.uuid = UUID.fromString(uuid);
            me = getHologram(this.uuid);
            if (me == null)
                MainPlugin.me.getLogger().log(
                    Level.WARNING,"Голограмма "+uuid+" пропала");
        }

        public void run() {
            if (me != null) {
                new BukkitRunnable() {
                    public void run() {
                        int count = get_count();
                        if (count != 0) {
                            if (me.isHidden()) me.show();
                        } else {
                            if (!me.isHidden()) me.hide();
                        }
                        if (last_count != count) {
                            if (!me.isHidden()) {
                                me.setText(LegacyColor.GOLD + count + " игроков");
                            }
                            last_count = count;
                        }
                    }
                }.runTaskTimer(plugin, 20, 20);
            }
        }

        public int get_count() {
            return 0;
        }
    }

    public void custom_holos() {
        Map<String,Object> m = ((MemorySection)plugin.getConfig().get("custom-holos")).getValues(true);

        new players_holo((String)m.get("randomrush-count")) {
            public int get_count() {
                int count = MainPlugin.me.randomrush.getTotalOnline();
                count += Bukkit.getWorld("randomrush_hub").getPlayers().size();
                return count;
            }
        }.run();

        new players_holo((String)m.get("tntrun-count")) {
            public int get_count() {
                int count = 0;
                for (TntrunProcess p:MainPlugin.me.tntrun.processes)
                    count += p.getPlayersNonLeft().size();
                count += Bukkit.getWorld("tntrun_hub").getPlayers().size();
                return count;
            }
        }.run();

        new players_holo((String)m.get("survival-count")) {
            public int get_count() {
                int count = 0;
                for (WorldInfo w:MainPlugin.me.worlds.getSection("world").getWorlds())
                    count += w.getWorld().getPlayers().size();
                for (WorldInfo w:MainPlugin.me.worlds.getSection("trash").getWorlds())
                    count += w.getWorld().getPlayers().size();
                for (WorldInfo w:MainPlugin.me.worlds.getSection("vip").getWorlds())
                    count += w.getWorld().getPlayers().size();
                return count;
            }
        }.run();

        new players_holo((String)m.get("bedwars-count")) {
            public int get_count() {
                int count = 0;
                for (BedwarsProcess p:MainPlugin.me.bedwars.processes)
                    count += p.getPlayersNonLeft().size();
                count += Bukkit.getWorld("bedwars_hub").getPlayers().size();
                return count;
            }
        }.run();

        new players_holo((String)m.get("skywars-count")) {
            public int get_count() {
                int count = 0;
                for (SkywarsProcess p:MainPlugin.me.skywars.processes)
                    count += p.getPlayersNonLeft().size();
                count += Bukkit.getWorld("skywars_hub").getPlayers().size();
                return count;
            }
        }.run();

        new players_holo((String)m.get("pvp-count")) {
            public int get_count() {
                int count = 0;
                count += Bukkit.getWorld("skypvp").getPlayers().size();
                for (DuelsProcess p : MainPlugin.me.duels.processes)
                    count += p.players.size();
                count += Bukkit.getWorld("duels_hub").getPlayers().size();
                return count;
            }
        }.run();

        new players_holo((String)m.get("single-count")) {
            public int get_count() {
                int count = 0;
                count += Bukkit.getWorld("capybara").getPlayers().size();
                count += Bukkit.getWorld("capybara_hub").getPlayers().size();
                count += Bukkit.getWorld("soda_parkour").getPlayers().size();
                return count;
            }
        }.run();

        new players_holo((String)m.get("hidenseek-count")) {
            public int get_count() {
                int count = 0;
                for (HidenseekProcess p:MainPlugin.me.hidenseek.processes)
                    count += p.getPlayersNonLeft().size();
                count += Bukkit.getWorld("hidenseek_hub").getPlayers().size();
                return count;
            }
        }.run();

        new players_holo((String)m.get("arcades-count")) {
            public int get_count() {
                int count = 0;
                count += Bukkit.getWorld("landio").getPlayers().size();
                for (ColorbattleProcess p:MainPlugin.me.colorbattle.processes)
                    count += p.getPlayersNonLeft().size();
                count += Bukkit.getWorld("colorbattle_hub").getPlayers().size();
                return count;
            }
        }.run();

        new players_holo((String)m.get("tntrun-big-count")) {
            public int get_count() {
                int count = 0;
                for (TntrunProcess p:MainPlugin.me.tntrun.processes)
                    if (p.max == 30) count += p.getPlayersNonLeft().size();
                return count;
            }
        }.run();

        new players_holo((String)m.get("tntrun-medium-count")) {
            public int get_count() {
                int count = 0;
                for (TntrunProcess p:MainPlugin.me.tntrun.processes)
                    if (p.max == 15) count += p.getPlayersNonLeft().size();
                return count;
            }
        }.run();

        new players_holo((String)m.get("tntrun-small-count")) {
            public int get_count() {
                int count = 0;
                for (TntrunProcess p:MainPlugin.me.tntrun.processes)
                    if (p.max == 5) count += p.getPlayersNonLeft().size();
                return count;
            }
        }.run();
    }

    @EventHandler
    public void onInteract(PlayerInteractAtEntityEvent e) {
        if (isHologram(e.getRightClicked())) e.setCancelled(true);
    }

    public boolean isHologram(Entity e) {
        for (hologram h:holograms) {
            if (h.entity == null) {
                continue;
            }
            if (h.getUniqueID().equals(e.getUniqueId())) {
                return true;
            }
        }
        return false;
    }

    public hologram getHologram(UUID id) {
        for (hologram h:holograms) {
            if (h.entity != null && h.getUniqueID().equals(id)) {
                return h;
            }
        }
        Entity e = Bukkit.getEntity(id);
        if (e instanceof ArmorStand) {
            ArmorStand a = (ArmorStand) e;
            if (a.isMarker() &&
                !a.isVisible() &&
                !a.hasGravity()) {
                hologram h = new hologram(a);
                holograms.add(h);
                return h;
            }
        }
        return null;
    }

    public List<hologram> getHolograms() {
        return holograms;
    }

    public hologram createHologram(Location l,String text) {
        ArmorStand as = l.getWorld().spawn(l,
            ArmorStand.class,(ArmorStand a)->{
                a.setCustomName(text);
                a.teleport(l);
                a.setCustomNameVisible(true);
                a.setVisible(false);
                a.setGravity(false);
                a.setTicksLived(999999999);
                a.setMarker(true);
                a.setCanTick(false);
            });
        hologram h = new hologram(as);
        holograms.add(h);
        return h;
    }

    private void setWatcherObject(WrappedDataWatcher watcher,int index,Object o) {
        watcher.setObject(new WrappedDataWatcher.WrappedDataWatcherObject(
                index,WrappedDataWatcher.Registry.get(o.getClass())),o);
    }

    public class hologram {
        private ArmorStand entity;
        private Map<String,String> textFor = new HashMap<>();

        public hologram(UUID uuid) {
            this.entity = (ArmorStand)Bukkit.getEntity(uuid);
        }
        public hologram(Entity entity) {
            this.entity = (ArmorStand)entity;
        }
        public hologram(ArmorStand armorstand) {
            this.entity = armorstand;
        }

        public void remove() {
            entity.setCustomNameVisible(false);
            entity.remove();
            holograms.remove(this);
        }

        public void teleport(Location loc) {
            Location l = loc;
            l.setY(l.getY());
            entity.teleport(l);
        }

        public Location getLocation() {
            Location l = entity.getLocation();
            l.setY(l.getY());
            return l;
        }

        public double getY() {
            return getLocation().getY();
        }

        public void hideFor(Player p) {
            ((CraftPlayer)p).getHandle().connection.send(
                new ClientboundRemoveEntitiesPacket(entity.getEntityId()));
        }

        public boolean isHidden() {
            return !entity.isCustomNameVisible();
        }

        public void setHidden(boolean b) {
            entity.setCustomNameVisible(!b);
        }

        public void hide() {
            entity.setCustomNameVisible(false);
        }

        public void show() {
            entity.setCustomNameVisible(true);
        }


        public Entity getEntity() {
            return entity;
        }

        public ArmorStand getArmorStand() {
            return entity;
        }

        public UUID getUniqueID() {
            return entity.getUniqueId();
        }


        public void setText(String text) {
            entity.setCustomName(text);
        }

        public String getText() {
            return entity.getCustomName();
        }


        public void setTextFor(Player p, String text) {
            textFor.put(p.getName(),text);
            MainPlugin.manager.sendServerPacket(p, SomeUtil.changeNamePacket(text,entity));
        }

        public String getTextFor(Player p) {
            return textFor.get(p.getName());
        }

        public void removeTextFor(Player p) {
            textFor.remove(p.getName());
            MainPlugin.manager.sendServerPacket(p,
                    SomeUtil.changeNamePacket(entity.getCustomName(),entity));
        }
    }
}
