package ru.themixray.mainplugin.stats;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class DayStatistic {
    private final StatisticManager statisticManager;
    private final int id;

    private boolean date_loaded = false;
    private boolean new_players_loaded = false;
    private boolean max_players_loaded = false;
    private boolean donates_loaded = false;
    private boolean promo_loaded = false;

    private String date;
    private int new_players;
    private int max_players;
    private int donates;
    private Optional<Integer> promo;

    public DayStatistic(StatisticManager statisticManager, int id) {
        this.statisticManager = statisticManager;
        this.id = id;
    }

    public String getDate() {
        if (!date_loaded)
            try {
                PreparedStatement st = statisticManager.db.conn.prepareStatement("SELECT date FROM stats WHERE id=?");
                st.setLong(1, id);
                ResultSet rs = st.executeQuery();
                if (rs.next()) {
                    date = rs.getString("date");
                    date_loaded = true;
                }
                st.closeOnCompletion();
            } catch (SQLException exc) {
                exc.printStackTrace();
            }
        return date;
    }

    public int getNewPlayers() {
        if (!new_players_loaded)
            try {
                PreparedStatement st = statisticManager.db.conn.prepareStatement("SELECT new_players FROM stats WHERE id=?");
                st.setLong(1, id);
                ResultSet rs = st.executeQuery();
                if (rs.next()) {
                    new_players = rs.getInt("new_players");
                    new_players_loaded = true;
                }
                st.closeOnCompletion();
            } catch (SQLException exc) {
                exc.printStackTrace();
            }
        return new_players;
    }

    public int getMaxPlayers() {
        if (!max_players_loaded)
            try {
                PreparedStatement st = statisticManager.db.conn.prepareStatement("SELECT max_players FROM stats WHERE id=?");
                st.setLong(1, id);
                ResultSet rs = st.executeQuery();
                if (rs.next()) {
                    max_players = rs.getInt("max_players");
                    max_players_loaded = true;
                }
                st.closeOnCompletion();
            } catch (SQLException exc) {
                exc.printStackTrace();
            }
        return max_players;
    }

    public int getDonates() {
        if (!donates_loaded)
            try {
                PreparedStatement st = statisticManager.db.conn.prepareStatement("SELECT donates FROM stats WHERE id=?");
                st.setLong(1, id);
                ResultSet rs = st.executeQuery();
                if (rs.next()) {
                    donates = rs.getInt("donates");
                    donates_loaded = true;
                }
                st.closeOnCompletion();
            } catch (SQLException exc) {
                exc.printStackTrace();
            }
        return donates;
    }

    public Optional<Integer> getPromo() {
        if (!promo_loaded)
            try {
                PreparedStatement st = statisticManager.db.conn.prepareStatement("SELECT promo FROM stats WHERE id=?");
                st.setLong(1, id);
                ResultSet rs = st.executeQuery();
                if (rs.next()) {
                    int promo_id = rs.getInt("promo");
                    boolean is_null = rs.wasNull();

                    promo = is_null ? Optional.empty() : Optional.of(promo_id);
                    promo_loaded = true;
                }
                st.closeOnCompletion();
            } catch (SQLException exc) {
                exc.printStackTrace();
            }
        return promo;
    }

    public void setNewPlayers(int new_players) {
        try {
            PreparedStatement st = statisticManager.db.conn.prepareStatement("UPDATE stats SET new_players=? WHERE id=?");
            st.setInt(1, new_players);
            st.setLong(2, id);
            st.executeUpdate();
            st.closeOnCompletion();
        } catch (SQLException exc) {
            exc.printStackTrace();
        }
        this.new_players = new_players;
        this.new_players_loaded = true;
    }

    public void setMaxPlayers(int max_players) {
        try {
            PreparedStatement st = statisticManager.db.conn.prepareStatement("UPDATE stats SET max_players=? WHERE id=?");
            st.setInt(1, max_players);
            st.setLong(2, id);
            st.executeUpdate();
            st.closeOnCompletion();
        } catch (SQLException exc) {
            exc.printStackTrace();
        }
        this.max_players = max_players;
        this.max_players_loaded = true;
    }

    public void setDonates(int donates) {
        try {
            PreparedStatement st = statisticManager.db.conn.prepareStatement("UPDATE stats SET donates=? WHERE id=?");
            st.setInt(1, donates);
            st.setLong(2, id);
            st.executeUpdate();
            st.closeOnCompletion();
        } catch (SQLException exc) {
            exc.printStackTrace();
        }
        this.donates = donates;
        this.donates_loaded = true;
    }

    public void setPromo(Optional<Integer> promo) {
        try {
            if (promo.isEmpty()) {
                PreparedStatement st = statisticManager.db.conn.prepareStatement("UPDATE stats SET promo=NULL WHERE id=?");
                st.setLong(1, id);
                st.executeUpdate();
                st.closeOnCompletion();
            } else {
                PreparedStatement st = statisticManager.db.conn.prepareStatement("UPDATE stats SET promo=? WHERE id=?");
                st.setLong(1, promo.get());
                st.setLong(2, id);
                st.executeUpdate();
                st.closeOnCompletion();
            }
        } catch (SQLException exc) {
            exc.printStackTrace();
        }
        this.promo = promo;
        this.promo_loaded = true;
    }
}
