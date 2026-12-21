package ru.themixray.mainplugin.minigames.parkour;

import org.bukkit.Bukkit;
import org.bukkit.Location;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class Checkpoint {
    private final ParkourMinigame parkourMinigame;
    private int id;

    private String player;
    private Location loc;

    private boolean player_loaded = false;
    private boolean loc_loaded = false;

    public Checkpoint(ParkourMinigame parkourMinigame, int id) {
        this.parkourMinigame = parkourMinigame;
        this.id = id;
    }

    public String getPlayer() {
        if (!player_loaded)
            try {
                PreparedStatement st = parkourMinigame.db.conn.prepareStatement("SELECT player FROM parkour WHERE id=?");
                st.setLong(1, id);
                ResultSet rs = st.executeQuery();
                if (rs.next()) {
                    player = rs.getString("player");
                    player_loaded = true;
                }
                st.closeOnCompletion();
            } catch (SQLException exc) {
                exc.printStackTrace();
            }
        return player;
    }

    public Location getLocation() {
        if (!loc_loaded)
            try {
                PreparedStatement st = parkourMinigame.db.conn.prepareStatement("SELECT world,x,y,z FROM parkour WHERE id=?");
                st.setLong(1, id);
                ResultSet rs = st.executeQuery();
                if (rs.next()) {
                    loc = new Location(Bukkit.getWorld(rs.getString("world")),
                            rs.getInt("x"), rs.getInt("y"), rs.getInt("z"));
                    loc_loaded = true;
                }
                st.closeOnCompletion();
            } catch (SQLException exc) {
                exc.printStackTrace();
            }
        return loc;
    }
}
