package ru.themixray.mainplugin.minigames.skypvp;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.util.KitManager;
import ru.themixray.mainplugin.util.LegacyColor;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import static ru.themixray.mainplugin.util.Icons.points;
import static ru.themixray.mainplugin.util.SomeUtil.sendActionBar;

public class SkypvpPlayer {
    private final SkypvpMinigame skyPVPMinigame;
    public int id;

    public String player;
    public int tokens;
    public int deaths;
    public int kills;

    public boolean player_loaded = false;
    public boolean tokens_loaded = false;
    public boolean deaths_loaded = false;
    public boolean kills_loaded = false;

    public List<String> cooldown;
    public String last_damager;
    public boolean is_fighting;
    public int fighting_timer;
    public BukkitTask fighting_task;

    public SkypvpPlayer(SkypvpMinigame skyPVPMinigame, int id) {
        this.skyPVPMinigame = skyPVPMinigame;
        this.id = id;

        cooldown = new ArrayList<>();
        last_damager = null;
        is_fighting = false;
        fighting_timer = 0;
        fighting_task = null;
    }

    public String getLastDamager() {
        if (last_damager == null)
            return null;
        try {
            if (Bukkit.getPlayer(last_damager) != null)
                return last_damager;
        } catch (Exception e) {
            return null;
        }
        return null;
    }

    public void setLastDamager(String n) {
        last_damager = n;
    }

    public boolean isFighting() {
        return is_fighting;
    }

    public void setFighting() {
        is_fighting = true;
        fighting_timer = 5;

        if (fighting_task == null) {
            fighting_task = new BukkitRunnable() {
                public void run() {
                    Player p = getPlayer();
                    if (fighting_timer <= 0 || p == null) {
                        is_fighting = false;
                        this.cancel();
                        fighting_task = null;
                    }
                    sendActionBar(p, LegacyColor.RED + "Вы файтитесь! Осталось " +
                            fighting_timer + " секунд");
                    fighting_timer--;
                }
            }.runTaskTimer(MainPlugin.me, 20, 20);
        }
    }

    public void cancelFighting() {
        if (fighting_task != null) {
            fighting_task.cancel();
            is_fighting = false;
            fighting_task = null;
        }
    }

    public void setCooldown(KitManager.Kit kit) {
        setCooldown(kit.name, kit.timer);
    }

    public void setCooldown(String kit, Integer timer) {
        MainPlugin.me.getLogger().warning(kit + " timer:" + timer);
        cooldown.add(kit);
        new BukkitRunnable() {
            public void run() {
                cooldown.remove(kit);
                MainPlugin.me.getLogger().warning(kit + " cooldown removed");
            }
        }.runTaskLater(MainPlugin.me, 20L * timer);
    }

    public boolean isCooldown(String kit) {
        boolean c = false;
        for (String s : cooldown) {
            if (s.equals(kit)) {
                c = true;
                break;
            }
        }
        MainPlugin.me.getLogger().warning(kit + " cooldown \"maybe fixed\" is " + c);
        MainPlugin.me.getLogger().warning(kit + " cooldown is " + cooldown.contains(kit));
        MainPlugin.me.getLogger().warning(kit + " cooldown \"or\" is " + (cooldown.contains(kit) || c));
        return cooldown.contains(kit) || c;
    }

    public int getId() {
        return id;
    }

    public String getPlayerName() {
        if (!player_loaded)
            try {
                PreparedStatement st = MainPlugin.me.database.conn.prepareStatement("SELECT player FROM skypvp WHERE id=?");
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

    public Player getPlayer() {
        return Bukkit.getPlayer(getPlayerName());
    }

    public int getDeaths() {
        if (!deaths_loaded)
            try {
                PreparedStatement st = MainPlugin.me.database.conn.prepareStatement("SELECT deaths FROM skypvp WHERE id=?");
                st.setLong(1, id);
                ResultSet rs = st.executeQuery();
                if (rs.next()) {
                    deaths = rs.getInt("deaths");
                    deaths_loaded = true;
                }
                st.closeOnCompletion();
            } catch (SQLException exc) {
                exc.printStackTrace();
            }
        return deaths;
    }

    public int getKills() {
        if (!kills_loaded)
            try {
                PreparedStatement st = MainPlugin.me.database.conn.prepareStatement("SELECT kills FROM skypvp WHERE id=?");
                st.setLong(1, id);
                ResultSet rs = st.executeQuery();
                if (rs.next()) {
                    kills = rs.getInt("kills");
                    kills_loaded = true;
                }
                st.closeOnCompletion();
            } catch (SQLException exc) {
                exc.printStackTrace();
            }
        return kills;
    }

    public int getTokens() {
        if (!tokens_loaded)
            try {
                PreparedStatement st = MainPlugin.me.database.conn.prepareStatement("SELECT tokens FROM skypvp WHERE id=?");
                st.setLong(1, id);
                ResultSet rs = st.executeQuery();
                if (rs.next()) {
                    tokens = rs.getInt("tokens");
                    tokens_loaded = true;
                }
                st.closeOnCompletion();
            } catch (SQLException exc) {
                exc.printStackTrace();
            }
        return tokens;
    }

    public void setKills(int kills) {
        try {
            PreparedStatement st = MainPlugin.me.database.conn.prepareStatement("UPDATE skypvp SET kills=? WHERE id=?");
            st.setInt(1, kills);
            st.setLong(2, id);
            st.executeUpdate();
            st.closeOnCompletion();
        } catch (SQLException exc) {
            exc.printStackTrace();
        }
        this.kills = kills;
        this.kills_loaded = true;
    }

    public void setDeaths(int deaths) {
        try {
            PreparedStatement st = MainPlugin.me.database.conn.prepareStatement("UPDATE skypvp SET deaths=? WHERE id=?");
            st.setInt(1, deaths);
            st.setLong(2, id);
            st.executeUpdate();
            st.closeOnCompletion();
        } catch (SQLException exc) {
            exc.printStackTrace();
        }
        this.deaths = deaths;
        this.deaths_loaded = true;
    }

    public void setTokens(int tokens) {
        try {
            PreparedStatement st = MainPlugin.me.database.conn.prepareStatement("UPDATE skypvp SET tokens=? WHERE id=?");
            st.setInt(1, tokens);
            st.setLong(2, id);
            st.executeUpdate();
            st.closeOnCompletion();
        } catch (SQLException exc) {
            exc.printStackTrace();
        }
        this.tokens = tokens;
        this.tokens_loaded = true;
        ((MainPlugin) MainPlugin.me).scoreboard.update(getPlayer());
    }

    public void minusTokens(int tokens) {
        setTokens(getTokens() - tokens);
        Player p = Bukkit.getPlayer(getPlayerName());
        if (p != null && tokens != 0)
            sendActionBar(p, LegacyColor.RED + "-" + tokens + points(p));
    }

    public void plusTokens(int tokens) {
        setTokens(getTokens() + tokens);
        Player p = Bukkit.getPlayer(getPlayerName());
        if (p != null && tokens != 0)
            sendActionBar(p, LegacyColor.GREEN + "+" + tokens + points(p));
    }
}
