package ru.themixray.mainplugin.stats;

import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.java.JavaPlugin;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.event.ClearCacheEvent;
import ru.themixray.mainplugin.event.CreateNewPlayerEvent;
import ru.themixray.mainplugin.event.PlayerDonateEvent;
import ru.themixray.mainplugin.stats.commands.StatisticCommand;
import ru.themixray.mainplugin.util.SQLReader;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.*;

public class StatisticManager implements Listener {
    public SQLReader db;
    public JavaPlugin plugin;
    public List<DayStatistic> stats;
    public PromoManager promo;

    public StatisticManager(JavaPlugin plugin) {
        this.plugin = plugin;
        plugin.getServer().getPluginManager().registerEvents(this, plugin);
        db = MainPlugin.me.database;
        stats = new ArrayList<>();
        promo = new PromoManager(this, plugin);
        new StatisticCommand(plugin);
    }

    public String getDate(Date d) {
        return new SimpleDateFormat("yyyy-MM-dd").format(d);
    }
    public String getDate() {
        return new SimpleDateFormat("yyyy-MM-dd").format(new Date());
    }

    public DayStatistic getStatistic() {
        return getStatistic(getDate(), Optional.empty());
    }

    public DayStatistic getStatistic(String date) {
        return getStatistic(date, Optional.empty());
    }

    public DayStatistic getStatistic(String date, String promo) {
        Promo pro = this.promo.getPromo(promo);
        return getStatistic(date, Optional.ofNullable(pro == null ? null : (int) pro.getId()));
    }

    public DayStatistic getStatistic(String date, Optional<Integer> promo) {
        for (DayStatistic s:stats) {
            if (s.getDate() != null && s.getDate().equals(date) && Objects.equals(s.getPromo(),promo)) {
                return s;
            }
        }

        try {
            PreparedStatement st;
            if (promo.isEmpty()) {
                st = db.conn.prepareStatement("SELECT id FROM stats WHERE date=? AND promo IS NULL");
                st.setString(1, date);
            } else {
                st = db.conn.prepareStatement("SELECT id FROM stats WHERE date=? AND promo=?");
                st.setString(1, date);
                st.setLong(2, promo.get());
            }
            ResultSet rs = st.executeQuery();
            if (rs.next()) return new DayStatistic(this, rs.getInt("id"));
            st.closeOnCompletion();
        } catch (SQLException exc) {
            exc.printStackTrace();
        }

        DayStatistic s = generateStatistic(date, promo);
        stats.add(s);
        return s;
    }

    public DayStatistic generateStatistic(String date, Optional<Integer> promo) {
        try {
            String sql = "INSERT INTO stats (date,new_players,max_players,donates,promo) VALUES (?,?,?,?,"+(promo.isEmpty() ? "NULL" : "?")+")";
            PreparedStatement ps = db.conn.prepareStatement(sql, new String[] { "id" });
            ps.setString(1,date);
            ps.setInt(2,0);
            ps.setInt(3,0);
            ps.setInt(4,0);
            if (promo.isPresent()) ps.setLong(5, promo.get());

            if (ps.executeUpdate() > 0) {
                ResultSet generatedKeys = ps.getGeneratedKeys();
                if (generatedKeys.next()) {
                    int l = generatedKeys.getInt(1);
                    ps.closeOnCompletion();
                    return new DayStatistic(this, l);
                }
            }
            ps.closeOnCompletion();
        } catch (SQLException exc) {
            exc.printStackTrace();
        }
        return null;
    }

    @EventHandler
    public void onClear(ClearCacheEvent e) {
        stats.clear();
        MainPlugin.me.getLogger().info("Cleared statistic cache!");
    }

    @EventHandler
    public void onCreate(CreateNewPlayerEvent e) {
        DayStatistic s = getStatistic();
        s.setNewPlayers(s.getNewPlayers()+1);
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        int m = Bukkit.getOnlinePlayers().size();
        DayStatistic s = getStatistic();
        if (s.getMaxPlayers() < m)
            s.setMaxPlayers(m);
    }

    @EventHandler
    public void onDonate(PlayerDonateEvent e) {
        DayStatistic s = getStatistic();
        s.setDonates((int) (s.getDonates()+e.getCost()));
    }

}
