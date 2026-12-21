package ru.themixray.mainplugin.place;

import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.scheduler.BukkitRunnable;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.util.SQLReader;
import ru.themixray.mainplugin.util.TableRow;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import static java.lang.Math.cos;
import static java.lang.Math.sin;
import static org.bukkit.Bukkit.getServer;
import static ru.themixray.mainplugin.util.Icons.money;

public class PlacesManager {
    public SQLReader db;
    public List<Place> places = new ArrayList<>();

    public PlacesManager() {
        this.db = MainPlugin.me.database;

        try {
            Statement st = db.conn.createStatement();
            ResultSet rs = st.executeQuery("SELECT id FROM place");
            while (rs.next()) places.add(new Place(rs.getInt("id")));
            st.closeOnCompletion();
        } catch (SQLException e) {
            e.printStackTrace();
        }

        new PlaceCommand(MainPlugin.me, this);
        new SetHomeCommand(MainPlugin.me, this);
        new DelHomeCommand(MainPlugin.me, this);
        new HomeCommand(MainPlugin.me, this);
    }

    public Place createPlace(Player p, String name, Location loc, boolean is_private) {
        Place place = new Place(TableRow.insertRow("place",
                List.of("name","x","y","z","world","player","private"), (ps) -> {
            ps.setString(1, name);
            ps.setInt(2,    loc.getBlockX());
            ps.setInt(3,    loc.getBlockY());
            ps.setInt(4,    loc.getBlockZ());
            ps.setString(5, loc.getWorld().getName());
            ps.setString(6, p.getName());
            ps.setInt(7,    (is_private ? 1 : 0));
        }));
        places.add(place);
        return place;
    }
    public void removePlace(Place place) {
        TableRow.removeRow("place",place.getID());
        places.remove(place);
    }

    public static Location relativePos(Player p,
                                double x,
                                double y,
                                double z) {
        return new Location(p.getWorld(),
                p.getBoundingBox().getCenterX()+x,
                p.getLocation().getY()+y,
                p.getBoundingBox().getCenterZ()+z);
    }

    public static Location relativePos(Location l,
                                double x,
                                double y,
                                double z) {
        return new Location(l.getWorld(),
                l.getX()+x,
                l.getY()+y,
                l.getZ()+z);
    }

    public static void beautyTeleport(Player player, Location location) {
        new BukkitRunnable() {
            @Override
            public void run() {
                double t = 0;
                double r = 0.7;
                long ts = 5;
                double ty = 0.1;
                for (float y = 0; y < 2; y += ty) {
                    for (int i = 0; i < 64; i++) {
                        t = t + Math.PI / 32;
                        double x = r * cos(t);
                        double z = r * sin(t);
                        player.getWorld().spawnParticle(Particle.FALLING_OBSIDIAN_TEAR,
                                relativePos(player, x, y, z), 1, 0, 0, 0, 2);
                        location.getWorld().spawnParticle(Particle.FALLING_OBSIDIAN_TEAR,
                                relativePos(location, x, y, z), 1, 0, 0, 0, 2);
                    }
                    try {
                        Thread.sleep(ts);
                    } catch (Exception e) {
                    }
                }
                player.teleport(location);
            }
        }.runTask(MainPlugin.me);
    }

    public static ItemStack getPlayerHead(String player) {
        ItemStack item = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta skull = (SkullMeta) item.getItemMeta();
        OfflinePlayer p = null;
        for (OfflinePlayer lp:getServer().getOfflinePlayers()) {
            if (lp.getName() != null && lp.getName().equals(player)) {
                p = lp;
            }
        }
        skull.setOwningPlayer(p);
        item.setItemMeta(skull);
        return item;
    }
}
