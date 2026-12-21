package ru.themixray.mainplugin.minigames.abc;

import ru.themixray.mainplugin.MainPlugin;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MinigamesTable {
    public static String getBedwarsSelectedKit(int player) {
        try {
            PreparedStatement st = MainPlugin.me.database.conn.prepareStatement(
                    "SELECT bedwars_selected_kit FROM minigames WHERE id=?");
            st.setLong(1,player);
            ResultSet rs = st.executeQuery();
            if (rs.next()) return rs.getString("bedwars_selected_kit");
            st.closeOnCompletion();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return "start";
    }

    public static List<String> getBedwarsHasKits(int player) {
        List<String> kits = new ArrayList<>();
        try {
            PreparedStatement st = MainPlugin.me.database.conn.prepareStatement(
                    "SELECT bedwars_has_kits FROM minigames WHERE id=?");
            st.setLong(1,player);
            ResultSet rs = st.executeQuery();
            if (rs.next()) {
                String s = rs.getString("bedwars_has_kits");
                if (!s.equals("")) kits.addAll(List.of(s.split(",")));
                st.closeOnCompletion();
                return kits;
            }
            st.closeOnCompletion();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return List.of("start");
    }

    public static void setBedwarsKit(int player,String kit) {
        List<String> kits = getBedwarsHasKits(player);
        if (!kits.contains(kit)) kits.add(kit);
        try {
            String sql = "INSERT INTO minigames (bedwars_selected_kit,bedwars_has_kits,id) VALUES (?,?,?)";
            if (existsRow(player)) sql = "UPDATE minigames SET bedwars_selected_kit=?,bedwars_has_kits=? WHERE id=?";
            PreparedStatement st = MainPlugin.me.database.conn.prepareStatement(sql);
            st.setString(1, kit);
            st.setString(2, String.join(",",kits));
            st.setLong(3,player);
            st.executeUpdate();
            st.closeOnCompletion();
        } catch (SQLException exc) {
            exc.printStackTrace();
        }
    }

    public static String getSkywarsSelectedKit(int player) {
        try {
            PreparedStatement st = MainPlugin.me.database.conn.prepareStatement(
                    "SELECT skywars_selected_kit FROM minigames WHERE id=?");
            st.setLong(1,player);
            ResultSet rs = st.executeQuery();
            if (rs.next()) return rs.getString("skywars_selected_kit");
            st.closeOnCompletion();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return "start";
    }

    public static List<String> getSkywarsHasKits(int player) {
        List<String> kits = new ArrayList<>();
        try {
            PreparedStatement st = MainPlugin.me.database.conn.prepareStatement(
                    "SELECT skywars_has_kits FROM minigames WHERE id=?");
            st.setLong(1,player);
            ResultSet rs = st.executeQuery();
            if (rs.next()) {
                String s = rs.getString("skywars_has_kits");
                if (!s.equals("")) kits.addAll(List.of(s.split(",")));
                st.closeOnCompletion();
                return kits;
            }
            st.closeOnCompletion();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return List.of("start");
    }

    public static void setSkywarsKit(int player,String kit) {
        List<String> kits = getBedwarsHasKits(player);
        if (!kits.contains(kit)) kits.add(kit);
        try {
            String sql = "INSERT INTO minigames (skywars_selected_kit,skywars_has_kits,id) VALUES (?,?,?)";
            if (existsRow(player)) sql = "UPDATE minigames SET skywars_selected_kit=?,skywars_has_kits=? WHERE id=?";
            PreparedStatement st = MainPlugin.me.database.conn.prepareStatement(sql);
            st.setString(1, kit);
            st.setString(2, String.join(",",kits));
            st.setLong(3,player);
            st.executeUpdate();
            st.closeOnCompletion();
        } catch (SQLException exc) {
            exc.printStackTrace();
        }
    }

    private static boolean existsRow(int player) {
        try {
            PreparedStatement st = MainPlugin.me.database.conn.prepareStatement(
                    "SELECT id FROM minigames WHERE id=?");
            st.setLong(1,player);
            ResultSet rs = st.executeQuery();
            if (rs.next()) {
                st.closeOnCompletion();
                return true;
            }
            st.closeOnCompletion();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}
