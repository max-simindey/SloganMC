package ru.themixray.mainplugin.stats;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class Promo {
    private final PromoManager promoManager;
    private long id;

    private String name;
    private int used;
    private int donates;

    private boolean name_loaded = false;
    private boolean used_loaded = false;
    private boolean donates_loaded = false;

    public Promo(PromoManager promoManager, long id) {
        this.promoManager = promoManager;
        this.id = id;
    }

    public long getId() {
        return id;
    }

    public String getName() {
        if (!name_loaded) {
            try {
                PreparedStatement st = promoManager.db.conn.prepareStatement("SELECT name FROM promo WHERE id=?");
                st.setLong(1, id);
                ResultSet rs = st.executeQuery();
                if (rs.next()) name = rs.getString("name");
                st.closeOnCompletion();
            } catch (SQLException exc) {
                exc.printStackTrace();
            }
        }
        return name;
    }

    public int getUsed() {
        if (!used_loaded) {
            try {
                PreparedStatement st = promoManager.db.conn.prepareStatement("SELECT used FROM promo WHERE id=?");
                st.setLong(1, id);
                ResultSet rs = st.executeQuery();
                if (rs.next()) used = rs.getInt("used");
                st.closeOnCompletion();
            } catch (SQLException exc) {
                exc.printStackTrace();
            }
        }
        return used;
    }

    public int getDonates() {
        if (!donates_loaded) {
            try {
                PreparedStatement st = promoManager.db.conn.prepareStatement("SELECT donates FROM promo WHERE id=?");
                st.setLong(1, id);
                ResultSet rs = st.executeQuery();
                if (rs.next()) donates = rs.getInt("donates");
                st.closeOnCompletion();
            } catch (SQLException exc) {
                exc.printStackTrace();
            }
        }
        return donates;
    }

    public void addUsed() {
        int v = getUsed() + 1;
        try {
            PreparedStatement st = promoManager.db.conn.prepareStatement(
                    "UPDATE promo SET used=? WHERE id=?");
            st.setInt(1, v);
            st.setLong(2, id);
            st.executeUpdate();
            st.closeOnCompletion();
        } catch (SQLException exc) {
            exc.printStackTrace();
        }
        this.used = v;
        this.used_loaded = true;
    }

    public void addDonates(int n) {
        int v = getDonates() + n;
        try {
            PreparedStatement st = promoManager.db.conn.prepareStatement(
                    "UPDATE promo SET donates=? WHERE id=?");
            st.setInt(1, v);
            st.setLong(2, id);
            st.executeUpdate();
            st.closeOnCompletion();
        } catch (SQLException exc) {
            exc.printStackTrace();
        }
        this.donates = v;
        this.donates_loaded = true;
    }

    public void remove() {
        try {
            PreparedStatement ps = promoManager.db.conn.prepareStatement(
                    "DELETE FROM promo WHERE id=?");
            ps.setLong(1, getId());
            ps.executeUpdate();
            ps.closeOnCompletion();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        promoManager.promos.remove(this);
    }
}
