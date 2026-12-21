package ru.themixray.mainplugin.util;

import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.sql.*;

public class SQLReader {
    public File file;
    public Statement state;
    public Connection conn;

    public SQLReader(JavaPlugin plugin,String filename) {
        file = new File(plugin.getDataFolder(),filename);

        conn = null;
        try {
            conn = DriverManager.getConnection("jdbc:sqlite:"+file);
            conn.setAutoCommit(true);
            state = conn.createStatement();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void close() {
        try {
            if (conn != null)
                conn.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}