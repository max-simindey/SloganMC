package ru.themixray.mainplugin.stats;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.java.JavaPlugin;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.event.CreateNewPlayerEvent;
import ru.themixray.mainplugin.event.PlayerDonateEvent;
import ru.themixray.mainplugin.stats.commands.PromoCommand;
import ru.themixray.mainplugin.util.SQLReader;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;

public class PromoManager implements Listener {
    public JavaPlugin plugin;
    public SQLReader db;
    public StatisticManager stats;

    public List<Promo> promos;

    public PromoManager(StatisticManager stats,
                        JavaPlugin plugin) {
        this.plugin = plugin;
        this.db = MainPlugin.me.database;
        this.stats = stats;

        promos = new ArrayList<>();
        try {
            PreparedStatement ps = MainPlugin.me.database.conn.prepareStatement("SELECT id FROM promo");
            ResultSet rs = ps.executeQuery();
            while (rs.next())
                promos.add(new Promo(this, rs.getInt("id")));
            ps.closeOnCompletion();
        } catch (SQLException e) {
            e.printStackTrace();
        }

        new PromoCommand(this,plugin);

        Bukkit.getPluginManager().registerEvents(this,plugin);
    }

    public Promo getPromo(String name) {
        for (Promo p:promos)
            if (p.getName().equals(name))
                return p;
        return null;
    }

    public Promo getPromo(long id) {
        for (Promo p:promos)
            if (p.getId() == id)
                return p;
        return null;
    }

    public Promo createPromo(String name) {
        try {
            String sql = "INSERT INTO promo (name) VALUES (?)";
            PreparedStatement ps = db.conn.prepareStatement(sql, new String[]{"id"});
            ps.setString(1, name);

            if (ps.executeUpdate() > 0) {
                ResultSet generatedKeys = ps.getGeneratedKeys();
                if (generatedKeys.next()) {
                    int l = generatedKeys.getInt(1);
                    ps.closeOnCompletion();
                    Promo p = new Promo(this, l);
                    promos.add(p);
                    return p;
                }
            }
            ps.closeOnCompletion();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @EventHandler
    public void onCreate(CreateNewPlayerEvent e) {
        String sub = MainPlugin.me.subdomain.getSubdomain(e.getPlayer().getName());
        if (sub != null) {
            Promo p = getPromo(sub);
            if (p != null) {
                p.addUsed();

                e.getField().setPromo(Optional.of((int) p.getId()));

                DayStatistic s = stats.getStatistic(stats.getDate(), p.getName());
                s.setNewPlayers(s.getNewPlayers() + 1);
//                MainPlugin.me.player.getPlayer(e.getPlayerName()).setBlins(50);
            }
        }
    }

    @EventHandler
    public void onDonate(PlayerDonateEvent e) {
        String sub = MainPlugin.me.subdomain.getSubdomain(e.getPlayer());
        if (sub != null) {
            Promo p = getPromo(sub);
            if (p != null) {
                p.addDonates((int) e.getCost());

                DayStatistic s = stats.getStatistic(stats.getDate(), p.getName());
                s.setDonates((int) (s.getDonates() + e.getCost()));
            }
        }
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        Map<Promo, Integer> max_players = new HashMap<>();

        for (Player player : Bukkit.getOnlinePlayers()) {
            String sub = MainPlugin.me.subdomain.getSubdomain(player.getName());
            if (sub != null) {
                Promo p = getPromo(sub);
                if (p != null) {
                    max_players.put(p, max_players.getOrDefault(p, 0) + 1);
                }
            }
        }

        for (Map.Entry<Promo, Integer> entry : max_players.entrySet()) {
            DayStatistic s = stats.getStatistic(stats.getDate(), entry.getKey().getName());
            if (s.getMaxPlayers() < entry.getValue()) {
                s.setMaxPlayers(entry.getValue());
            }
        }
    }
}
