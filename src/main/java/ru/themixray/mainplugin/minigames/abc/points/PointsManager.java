package ru.themixray.mainplugin.minigames.abc.points;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.event.ClearCacheEvent;
import ru.themixray.mainplugin.event.WorldTeleportEvent;
import ru.themixray.mainplugin.listeners.PlayerManager;
import ru.themixray.mainplugin.util.CustomTextures;
import ru.themixray.mainplugin.util.SQLReader;
import ru.themixray.mainplugin.util.LegacyColor;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PointsManager implements Listener {
    private SQLReader db;
    private List<PointsField> fields;
    private List<String> rank_symbols;

    public PointsManager(JavaPlugin plugin) {
        this.db = MainPlugin.me.database;
        this.fields = new ArrayList<>();
        this.rank_symbols = CustomTextures.me.getRanks();
        Bukkit.getPluginManager().registerEvents(this,plugin);
    }

    @EventHandler
    public void onWorldTP(WorldTeleportEvent e) {
        if (e.getTo() != null) {
            String name = e.getTo().getWorldName();
            for (PointsType p:PointsType.values()) {
                if (name.startsWith(p.name)) {
                    MainPlugin.me.roles.setTempPrefix(e.getPlayer(),getRankOnlySymbol(getRank(e.getPlayer(),p))+" ");
                    return;
                }
            }
        }
        if (e.getFrom() != null) {
            String name = e.getFrom().getWorldName();
            for (PointsType p:PointsType.values()) {
                if (name.startsWith(p.name)) {
                    MainPlugin.me.roles.setTempPrefix(e.getPlayer(),"");
                    return;
                }
            }
        }
    }

    @EventHandler
    public void onClear(ClearCacheEvent e) {
        fields.removeIf((n) -> !e.getPlayersName().contains(n.getPlayer().getName()));
        MainPlugin.me.getLogger().info("Cleared points cache!");
    }

    public void plusPoints(String player_name, PointsType points_type, int points) {
        getField(MainPlugin.me.player.getPlayer(player_name).getID(),points_type).plusCount(points);
    }

    public void plusPoints(Player player, PointsType points_type, int points) {
        plusPoints(player.getName(),points_type,points);
    }

    public void plusRank(String player_name, PointsType points_type, int rank) {
        getField(MainPlugin.me.player.getPlayer(player_name).getID(),points_type).plusRank(rank);
    }

    public void plusRank(Player player, PointsType points_type, int rank) {
        plusRank(player.getName(),points_type,rank);
    }

    public void minusPoints(String player_name, PointsType points_type, int points) {
        getField(MainPlugin.me.player.getPlayer(player_name).getID(),points_type).minusCount(points);
    }

    public void minusPoints(Player player, PointsType points_type, int points) {
        minusPoints(player.getName(),points_type,points);
    }

    public int getPoints(String player_name, PointsType points_type) {
        return getField(MainPlugin.me.player.getPlayer(player_name).getID(),points_type).getCount();
    }

    public int getPoints(Player player, PointsType points_type) {
        return getPoints(player.getName(),points_type);
    }

    public int getRank(String player_name, PointsType points_type) {
        return getField(MainPlugin.me.player.getPlayer(player_name).getID(),points_type).getRank();
    }

    public int getRank(Player player, PointsType points_type) {
        return getRank(player.getName(),points_type);
    }

    public List<PointsField> getFieldsByCount(PointsType points_type, int limit) {
        List<PointsField> results = new ArrayList<>();
        try {
            PreparedStatement ps = MainPlugin.me.database.conn.prepareStatement(
                    "SELECT id FROM points WHERE type=? ORDER BY count DESC LIMIT ?");
            ps.setString(1,points_type.name);
            ps.setInt(2,limit);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) results.add(getField(rs.getInt("id")));
            ps.closeOnCompletion();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return results;
    }

    public List<PointsField> getFieldsByRank(PointsType points_type, int limit) {
        List<PointsField> results = new ArrayList<>();
        try {
            PreparedStatement ps = MainPlugin.me.database.conn.prepareStatement(
                    "SELECT id FROM points WHERE type=? ORDER BY rank DESC LIMIT ?");
            ps.setString(1,points_type.name);
            ps.setInt(2,limit);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) results.add(getField(rs.getInt("id")));
            ps.closeOnCompletion();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return results;
    }

    public String getRankSymbol(int rank) {
        int index = rank / 10;
        if (index < 0) index = 0;
        if (index >= rank_symbols.size()) index = rank_symbols.size()-1;
        return rank_symbols.get(index)+ LegacyColor.GRAY +" ("+rank+")";
    }

    public String getRankOnlySymbol(int rank) {
        int index = rank / 10;
        if (index < 0) index = 0;
        if (index >= rank_symbols.size()) index = rank_symbols.size()-1;
        return rank_symbols.get(index);
    }

    public PointsField getField(long id) {
        for (PointsField p:fields) {
            if (p.getId() == id) {
                return p;
            }
        }
        PointsField p = new PointsField(id);
        fields.add(p);
        return p;
    }

    public PointsField getField(long player_id, PointsType points_type) {
        for (PointsField p:fields) {
            if (p.getPlayer().getID() == player_id &&
                    p.getType().equals(points_type.name)) {
                return p;
            }
        }
        try {
            PreparedStatement st = db.conn.prepareStatement("SELECT id FROM points WHERE player=? AND type=?");
            st.setLong(1,player_id);
            st.setString(2,points_type.name);
            ResultSet rs = st.executeQuery();
            if (rs.next()) {
                PointsField pf = new PointsField(rs.getLong("id"));
                fields.add(pf);
                return pf;
            }
            st.closeOnCompletion();

            String sql = "INSERT INTO points (player,type,count,rank) VALUES (?,?,?,?)";
            PreparedStatement ps = db.conn.prepareStatement(sql, new String[]{"id"});
            ps.setLong(1, player_id);
            ps.setString(2, points_type.name);
            ps.setInt(3, 0);
            ps.setInt(4, 0);

            if (ps.executeUpdate() > 0) {
                ResultSet generatedKeys = ps.getGeneratedKeys();
                if (generatedKeys.next()) {
                    int l = generatedKeys.getInt(1);
                    ps.closeOnCompletion();
                    PointsField pf = new PointsField(l);
                    fields.add(pf);
                    return pf;
                }
            }
            ps.closeOnCompletion();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public class PointsField {
        private final long id;

        private boolean player_loaded = false;
        private boolean type_loaded = false;
        private boolean count_loaded = false;
        private boolean rank_loaded = false;

        private int player;
        private String type;
        private int count;
        private int rank;

        public PointsField(long id) {
            this.id = id;
        }

        public long getId() {
            return id;
        }

        public String getType() {
            if (!type_loaded)
                try {
                    PreparedStatement st = db.conn.prepareStatement("SELECT type FROM points WHERE id=?");
                    st.setLong(1,id);
                    ResultSet rs = st.executeQuery();
                    if (rs.next()) {
                        type = rs.getString("type");
                        type_loaded = true;
                    }
                    st.closeOnCompletion();
                } catch (SQLException exc) {
                    exc.printStackTrace();
                }
            return type;
        }

        public PlayerManager.PlayerField getPlayer() {
            if (!player_loaded)
                try {
                    PreparedStatement st = db.conn.prepareStatement("SELECT player FROM points WHERE id=?");
                    st.setLong(1,id);
                    ResultSet rs = st.executeQuery();
                    if (rs.next()) {
                        player = rs.getInt("player");
                        player_loaded = true;
                    }
                    st.closeOnCompletion();
                } catch (SQLException exc) {
                    exc.printStackTrace();
                }
            return MainPlugin.me.player.getPlayer(player);
        }

        public int getCount() {
            if (!count_loaded)
                try {
                    PreparedStatement st = db.conn.prepareStatement("SELECT count FROM points WHERE id=?");
                    st.setLong(1,id);
                    ResultSet rs = st.executeQuery();
                    if (rs.next()) {
                        count = rs.getInt("count");
                        count_loaded = true;
                    }
                    st.closeOnCompletion();
                } catch (SQLException exc) {
                    exc.printStackTrace();
                }
            return count;
        }

        public int getRank() {
            if (!rank_loaded)
                try {
                    PreparedStatement st = db.conn.prepareStatement("SELECT rank FROM points WHERE id=?");
                    st.setLong(1,id);
                    ResultSet rs = st.executeQuery();
                    if (rs.next()) {
                        rank = rs.getInt("rank");
                        rank_loaded = true;
                    }
                    st.closeOnCompletion();
                } catch (SQLException exc) {
                    exc.printStackTrace();
                }
            return rank;
        }

        public void plusCount(int v) {
            setCount(getCount()+v);
        }

        public void minusCount(int v) {
            setCount(getCount()-v);
        }

        public void plusRank(int v) {
            setRank(getRank()+v);
        }

        public void setCount(int n) {
            try {
                PreparedStatement st = db.conn.prepareStatement(
                        "UPDATE points SET count=? WHERE id=?");
                st.setInt(1,n);
                st.setLong(2,id);
                st.executeUpdate();
                st.closeOnCompletion();
            } catch (SQLException exc) {
                exc.printStackTrace();
            }
            this.count = n;
            this.count_loaded = true;

            Player p = Bukkit.getPlayer(getPlayer().getName());
            if (p != null) MainPlugin.me.scoreboard.update(p);
        }

        public void setRank(int n) {
            try {
                PreparedStatement st = db.conn.prepareStatement(
                        "UPDATE points SET rank=? WHERE id=?");
                st.setInt(1,n);
                st.setLong(2,id);
                st.executeUpdate();
                st.closeOnCompletion();
            } catch (SQLException exc) {
                exc.printStackTrace();
            }
            this.rank = n;
            this.rank_loaded = true;

            Player p = Bukkit.getPlayer(getPlayer().getName());
            if (p != null) MainPlugin.me.scoreboard.update(p);
        }
    }
}
