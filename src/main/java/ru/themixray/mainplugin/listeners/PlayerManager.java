package ru.themixray.mainplugin.listeners;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.event.ClearCacheEvent;
import ru.themixray.mainplugin.event.CreateNewPlayerEvent;
import ru.themixray.mainplugin.util.SQLReader;
import ru.themixray.mainplugin.util.SomeUtil;
import ru.themixray.mainplugin.util.TableRow;
import ru.themixray.mainplugin.util.LegacyColor;

import java.sql.*;
import java.util.*;

import static org.bukkit.Bukkit.getPlayer;
import static ru.themixray.mainplugin.util.Icons.blins;
import static ru.themixray.mainplugin.util.Icons.money;
import static ru.themixray.mainplugin.util.SendLog.sendAlert;

public class PlayerManager implements Listener {
    private SQLReader db;
    private JavaPlugin plugin;
    private List<PlayerField> fields;

    public PlayerManager(JavaPlugin plugin) {
        this.plugin = plugin;
        fields = new ArrayList<>();
        db = MainPlugin.me.database;
        Bukkit.getPluginManager().registerEvents(this,plugin);
    }

    public int getPlayersCount() {
        int count = 0;
        try {
            Statement st = db.conn.createStatement();
            ResultSet res = st.executeQuery("SELECT COUNT(*) FROM player");
            if (res.next()) count = res.getInt(1);
            st.closeOnCompletion();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return count;
    }

    @EventHandler
    public void onClear(ClearCacheEvent e) {
        fields.removeIf((n) -> !e.getPlayersName().contains(n.getName()));
        MainPlugin.me.getLogger().info("Cleared players fields cache!");
    }

    public List<PlayerField> getRichestByBalance(int limit) {
        List<PlayerField> results = new ArrayList<>();
        try {
            PreparedStatement ps = MainPlugin.me.database.conn.prepareStatement(
                    "SELECT id FROM player ORDER BY balance DESC LIMIT ?");
            ps.setInt(1,limit);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) results.add(getPlayer(rs.getInt("id")));
            ps.closeOnCompletion();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return results;
    }

    public List<PlayerField> getPlayersByIP(String ip) {
        List<PlayerField> players = new ArrayList<>();
        try {
            PreparedStatement ps = MainPlugin.me.database.conn.prepareStatement(
                    "SELECT id FROM player WHERE ip=?");
            ps.setString(1,ip);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                players.add(getPlayer(rs.getInt("id")));
            }
            ps.closeOnCompletion();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return players;
    }

    public List<PlayerField> getPlayersLikeIP(String ip) {
        List<PlayerField> players = new ArrayList<>();
        String addr = String.join(".",List.of(ip.split("\\.")).subList(0,3));
        try {
            PreparedStatement ps = MainPlugin.me.database.conn.prepareStatement(
                    "SELECT id FROM player WHERE (ip LIKE ?)");
            ps.setString(1,addr+"%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                players.add(getPlayer(rs.getInt("id")));
            }
            ps.closeOnCompletion();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return players;
    }

    public Map<String,Integer> getPlayersTwinks() {
        Map<String,Integer> players = new HashMap<>();
        try {
            PreparedStatement ps = MainPlugin.me.database.conn.prepareStatement(
                "SELECT DISTINCT name, COUNT (DISTINCT id) AS twinks FROM player GROUP BY ip");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                players.put(rs.getString("name"),rs.getInt("twinks"));
            }
            ps.closeOnCompletion();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return players;
    }

    public PlayerField getPlayer(int id, boolean cache) {
        for (PlayerField f:fields)
            if (f.getID() == id)
                return f;

        PlayerField pf = new PlayerField(id);
        if (cache) fields.add(pf);
        return pf;
    }

    public PlayerField getPlayer(int id) {
        return getPlayer(id, true);
    }

    public boolean isExists(int id) {
        for (PlayerField f:fields)
            if (f.getID() == id)
                return true;

        try {
            PreparedStatement st = db.conn.prepareStatement("SELECT id FROM player WHERE id=?");
            st.setLong(1,id);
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

    public PlayerField getPlayer(Player p) {
        return getPlayer(p.getName(),true);
    }

    public PlayerField getPlayer(String p) {
        return getPlayer(p,true);
    }

    public PlayerField getPlayer(String name, boolean create) {
        for (PlayerField f:fields) {
            if (f.getName().equals(name)) {
                return f;
            }
        }
        try {
            PreparedStatement st = db.conn.prepareStatement("SELECT id FROM player WHERE name=?");
            st.setString(1,name);
            ResultSet rs = st.executeQuery();
            if (rs.next()) {
                PlayerField pf = new PlayerField(rs.getInt("id"));
                fields.add(pf);
                return pf;
            }
            st.closeOnCompletion();

            if (create) {
                String sql = "INSERT INTO player (" +
                        "name," +
                        "pass," +
                        "balance," +
                        "privilege," +
                        "play_time," +
                        "hub_time," +
                        "heads," +
                        "blacklist," +
                        "last_everyday_chest," +
                        "global_chat," +
                        "death_view," +
                        "join_view," +
                        "friends," +
                        "blins," +
                        "ip," +
                        "mats_view," +
                        "menu_view," +
                        "scoreboard_view" +
                        ") VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
                PreparedStatement ps = db.conn.prepareStatement(sql, new String[]{"id"});
                ps.setString(1, name);
                ps.setString(2, "");
                ps.setInt(3, 0);
                ps.setString(4, "default");
                ps.setInt(5, 0);
                ps.setString(6, "auto");
                ps.setString(7, "");
                ps.setString(8, "");
                ps.setString(9, "");
                ps.setInt(10, 1);
                ps.setInt(11, 1);
                ps.setInt(12, 1);
                ps.setString(13, "");
                ps.setInt(14, 0);
                ps.setString(15, null);
                ps.setInt(16, 1);
                ps.setInt(17, 1);
                ps.setInt(18, 1);

                if (ps.executeUpdate() > 0) {
                    ResultSet generatedKeys = ps.getGeneratedKeys();
                    if (generatedKeys.next()) {
                        int l = generatedKeys.getInt(1);
                        ps.closeOnCompletion();
                        PlayerField pf = new PlayerField(l);
                        fields.add(pf);

                        new BukkitRunnable() {
                            public void run() {
                                Bukkit.getPluginManager().callEvent(new CreateNewPlayerEvent(name, pf));
                            }
                        }.runTaskLater(plugin,1);

                        return pf;
                    }
                }
                ps.closeOnCompletion();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static class PlayerField extends TableRow {
        public String getTableName() {
            return "player";
        }
        public long getID() {
            return id;
        }

        public String getName() {
            return _getString("name");
        }

        public void setPass(String v) {
            _setString("pass", v);
        }
        public String getPass() {
            return _getString("pass");
        }

        public void setBalance(int v) {
            _setInt("balance", v);
        }
        public int getBalance() {
            return _getInt("balance");
        }

        public void setBlins(int v) {
            _setInt("blins",v);
        }
        public int getBlins() {
            return _getInt("blins");
        }

        public void plusBlins(int count) {
            setBlins(getBlins()+count);
            Player p = Bukkit.getPlayer(getName());
            if (p != null && count != 0) {
                SomeUtil.sendActionBar(p,
                        LegacyColor.GREEN + "+" + count + blins(p));
                sendAlert(p,"Вы получили "+ LegacyColor.GOLD + LegacyColor.BOLD +count+blins(p));
            }
        }

        public void minusBlins(int count) {
            setBlins(getBlins()-count);
            Player p = Bukkit.getPlayer(getName());
            if (p != null && count != 0) {
                SomeUtil.sendActionBar(p,
                        LegacyColor.RED + "-" + count + blins(p));
                sendAlert(p,"Вы потеряли "+ LegacyColor.GOLD + LegacyColor.BOLD +count+blins(p));
            }
        }

        public void setPlayTime(int v) {
            _setInt("play_time",v);
        }
        public int getPlayTime() {
            return _getInt("play_time");
        }

        public Optional<Integer> getPromo() {
            return (Optional<Integer>) _getWithGetter("promo", (rs) -> {
                int promo_id = rs.getInt("promo");
                boolean is_null = rs.wasNull();

                return is_null ? Optional.empty() : Optional.of(promo_id);
            });
        }

        public void setPromo(Optional<Integer> v) {
            _setWithSetter("promo", v, (st) -> {
                if (v.isEmpty()) {
                    st.setNull(1, Types.INTEGER);
                } else {
                    st.setInt(1, v.get());
                }
            });
        }

        public void setHubTime(String v) {
            _setString("hub_time",v);
        }
        public String getHubTime() {
            return _getString("hub_time");
        }

        public void setMatsView(boolean v) {
            _setInt("mats_view",(v?1:0));
        }
        public boolean getMatsView() {
            return _getInt("mats_view") == 1;
        }

        public void setGlobalChat(boolean v) {
            _setInt("global_chat",(v?1:0));
        }
        public boolean getGlobalChat() {
            return _getInt("global_chat") == 1;
        }

        public void setDeathView(boolean v) {
            _setInt("death_view",(v?1:0));
        }
        public boolean getDeathView() {
            return _getInt("death_view") == 1;
        }

        public void setJoinView(boolean v) {
            _setInt("join_view",(v?1:0));
        }
        public boolean getJoinView() {
            return _getInt("join_view") == 1;
        }

        public void setScoreboardView(boolean v) {
            _setInt("scoreboard_view",(v?1:0));
        }
        public boolean getScoreboardView() {
            return _getInt("scoreboard_view") == 1;
        }

        public void setMenuView(boolean v) {
            _setInt("menu_view",(v?1:0));
        }
        public boolean getMenuView() {
            return _getInt("menu_view") == 1;
        }

        public void setHeads(String v) {
            _setString("heads",v);
        }
        public String getHeads() {
            return _getString("heads");
        }

        public void setLastEverydayChest(String v) {
            _setString("last_everyday_chest",v);
        }
        public String getLastEverydayChest() {
            return _getString("last_everyday_chest");
        }

        public void setBlacklist(String v) {
            _setString("blacklist",v);
        }
        public String getBlacklist() {
            return _getString("blacklist");
        }

        public void setFriends(String v) {
            _setString("friends",v);
        }
        public String getFriends() {
            return _getString("friends");
        }

        public void setPrivilege(String v) {
            _setString("privilege",v);
        }
        public String getPrivilege() {
            return _getString("privilege");
        }

        public void setIP(String v) {
            _setString("ip",v);
        }
        public String getIP() {
            return _getString("ip");
        }

        public void setChristmasChestOpened(boolean v) {
            _setInt("christmas_chest_opened",(v?1:0));
        }
        public boolean getChristmasChestOpened() {
            return _getInt("christmas_chest_opened") == 1;
        }

        public PlayerField(long id) {
            super(id);
        }
    }
}
