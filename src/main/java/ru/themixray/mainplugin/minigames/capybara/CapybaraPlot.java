package ru.themixray.mainplugin.minigames.capybara;

import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.util.LegacyColor;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static ru.themixray.mainplugin.util.Icons.points;
import static ru.themixray.mainplugin.util.SomeUtil.sendActionBar;

public class CapybaraPlot {
    private final CapybaraMinigame capybaraMinigame;
    private int id;

    private List<InfoCapybaraSkin> capybara_skins;
    private CapybaraSkin capybara_skin;
    private String player;
    private int tokens;
    private int capybara_upgrade;
    private int garden_upgrade;
    private int[] plot_pos;
    private double rebirth;
    private UUID skin_uuid;
    private UUID slime_uuid;
    private boolean day_always;
    private boolean music;
    private boolean autosell;
    private String theme;
    private List<String> themes;

    private boolean themes_loaded = false;
    private boolean theme_loaded = false;
    private boolean day_always_loaded = false;
    private boolean music_loaded = false;
    private boolean capybara_skins_loaded = false;
    private boolean capybara_skin_loaded = false;
    private boolean player_loaded = false;
    private boolean tokens_loaded = false;
    private boolean capybara_upgrade_loaded = false;
    private boolean garden_upgrade_loaded = false;
    private boolean plot_pos_loaded = false;
    private boolean rebirth_loaded = false;
    private boolean skin_uuid_loaded = false;
    private boolean slime_uuid_loaded = false;
    private boolean autosell_loaded = false;

    private double multiplier = 1.0;
    private boolean feeding = false;

    public CapybaraPlot(CapybaraMinigame capybaraMinigame, int id) {
        this.capybaraMinigame = capybaraMinigame;
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public String getPlayerName() {
        if (!player_loaded)
            try {
                PreparedStatement st = capybaraMinigame.db.conn.prepareStatement("SELECT player FROM capybara WHERE id=?");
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

    public boolean isFeeding() {
        return feeding;
    }

    public void setFeeding(boolean v) {
        feeding = v;
    }

    public double getMultiplier() {
        return multiplier;
    }

    public void setMultiplier(double m, int t) {
        Player p = getPlayer();

        multiplier = m;
        MainPlugin.me.scoreboard.update(p);
        new BukkitRunnable() {
            public void run() {
                multiplier = 1.0;
                MainPlugin.me.scoreboard.update(p);
                sendActionBar(p, LegacyColor.RED + "Умножение закончено!");
                capybaraMinigame.goodSound(p);
            }
        }.runTaskLater(MainPlugin.me, t * 20);

        BossBar bar = Bukkit.createBossBar(
                "Таймер умножения",
                BarColor.PURPLE, BarStyle.SOLID);
        bar.setProgress(1);
        bar.addPlayer(p);
        new BukkitRunnable() {
            public double sec = t;

            public void run() {
                sec -= 0.25;
                if (sec <= 0) bar.removeAll();
                else bar.setProgress(sec / t);
            }
        }.runTaskTimer(MainPlugin.me, 0, 5);
    }

    public int getCapybaraUpgrade() {
        if (!capybara_upgrade_loaded)
            try {
                PreparedStatement st = capybaraMinigame.db.conn.prepareStatement("SELECT capybara_upgrade FROM capybara WHERE id=?");
                st.setLong(1, id);
                ResultSet rs = st.executeQuery();
                if (rs.next()) {
                    capybara_upgrade = rs.getInt("capybara_upgrade");
                    capybara_upgrade_loaded = true;
                }
                st.closeOnCompletion();
            } catch (SQLException exc) {
                exc.printStackTrace();
            }
        return capybara_upgrade;
    }

    public int getGardenUpgrade() {
        if (!garden_upgrade_loaded)
            try {
                PreparedStatement st = capybaraMinigame.db.conn.prepareStatement("SELECT garden_upgrade FROM capybara WHERE id=?");
                st.setLong(1, id);
                ResultSet rs = st.executeQuery();
                if (rs.next()) {
                    garden_upgrade = rs.getInt("garden_upgrade");
                    garden_upgrade_loaded = true;
                }
                st.closeOnCompletion();
            } catch (SQLException exc) {
                exc.printStackTrace();
            }
        return garden_upgrade;
    }

    public double getRebirth() {
        if (!rebirth_loaded)
            try {
                PreparedStatement st = capybaraMinigame.db.conn.prepareStatement("SELECT rebirth FROM capybara WHERE id=?");
                st.setLong(1, id);
                ResultSet rs = st.executeQuery();
                if (rs.next()) {
                    rebirth = rs.getDouble("rebirth");
                    rebirth_loaded = true;
                }
                st.closeOnCompletion();
            } catch (SQLException exc) {
                exc.printStackTrace();
            }
        return rebirth;
    }

    public UUID getSkinUUID() {
        if (!skin_uuid_loaded)
            try {
                PreparedStatement st = capybaraMinigame.db.conn.prepareStatement("SELECT skin_uuid FROM capybara WHERE id=?");
                st.setLong(1, id);
                ResultSet rs = st.executeQuery();
                if (rs.next()) {
                    String c = rs.getString("skin_uuid");
                    if (!c.equals("")) skin_uuid = UUID.fromString(c);
                    else skin_uuid = null;
                    skin_uuid_loaded = true;
                }
                st.closeOnCompletion();
            } catch (SQLException exc) {
                exc.printStackTrace();
            }
        return skin_uuid;
    }

    public UUID getSlimeUUID() {
        if (!slime_uuid_loaded)
            try {
                PreparedStatement st = capybaraMinigame.db.conn.prepareStatement("SELECT slime_uuid FROM capybara WHERE id=?");
                st.setLong(1, id);
                ResultSet rs = st.executeQuery();
                if (rs.next()) {
                    String c = rs.getString("slime_uuid");
                    if (!c.equals("")) slime_uuid = UUID.fromString(c);
                    else slime_uuid = null;
                    slime_uuid_loaded = true;
                }
                st.closeOnCompletion();
            } catch (SQLException exc) {
                exc.printStackTrace();
            }
        if (Bukkit.getEntity(slime_uuid) == null) {
            for (Chunk c : capybaraMinigame.getChunks(getPlotPos())) {
                for (Entity en : c.getEntities()) {
                    if (en.getType().equals(EntityType.SLIME)) {
                        setSlimeUUID(en.getUniqueId());
                        return slime_uuid;
                    }
                }
            }
        }
        return slime_uuid;
    }

    public int getTokens() {
        if (!tokens_loaded)
            try {
                PreparedStatement st = capybaraMinigame.db.conn.prepareStatement("SELECT tokens FROM capybara WHERE id=?");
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

    public int[] getPlotPos() {
        if (!plot_pos_loaded)
            try {
                PreparedStatement st = capybaraMinigame.db.conn.prepareStatement("SELECT plot_pos FROM capybara WHERE id=?");
                st.setLong(1, id);
                ResultSet rs = st.executeQuery();
                if (rs.next()) {
                    String[] ss = rs.getString("plot_pos").split(",");
                    plot_pos = new int[]{Integer.parseInt(ss[0]), Integer.parseInt(ss[1])};
                    plot_pos_loaded = true;
                }
                st.closeOnCompletion();
            } catch (SQLException exc) {
                exc.printStackTrace();
            }
        return new int[]{plot_pos[0], plot_pos[1]};
    }

    public CapybaraSkin getCapybaraSkin() {
        if (!capybara_skin_loaded)
            try {
                PreparedStatement st = capybaraMinigame.db.conn.prepareStatement("SELECT capybara_skin FROM capybara WHERE id=?");
                st.setLong(1, id);
                ResultSet rs = st.executeQuery();
                if (rs.next()) {
                    capybara_skin = new CapybaraSkin(capybaraMinigame, rs.getString("capybara_skin"), getCapybaraUpgrade());
                    capybara_skin_loaded = true;
                }
                st.closeOnCompletion();
            } catch (SQLException exc) {
                exc.printStackTrace();
            }
        return capybara_skin;
    }

    public List<InfoCapybaraSkin> getCapybaraSkins() {
        if (!capybara_skins_loaded)
            try {
                PreparedStatement st = capybaraMinigame.db.conn.prepareStatement("SELECT capybara_skins FROM capybara WHERE id=?");
                st.setLong(1, id);
                ResultSet rs = st.executeQuery();
                if (rs.next()) {
                    capybara_skins = new ArrayList<>();
                    String[] ss = rs.getString("capybara_skins").split(",");
                    for (String s : ss) capybara_skins.add(capybaraMinigame.getSkin(s));
                    capybara_skins_loaded = true;
                }
                st.closeOnCompletion();
            } catch (SQLException exc) {
                exc.printStackTrace();
            }
        return capybara_skins;
    }

    public boolean getDayAlways() {
        if (!day_always_loaded)
            try {
                PreparedStatement st = capybaraMinigame.db.conn.prepareStatement("SELECT day_always FROM capybara WHERE id=?");
                st.setLong(1, id);
                ResultSet rs = st.executeQuery();
                if (rs.next()) {
                    day_always = rs.getBoolean("day_always");
                    day_always_loaded = true;
                }
                st.closeOnCompletion();
            } catch (SQLException exc) {
                exc.printStackTrace();
            }
        return day_always;
    }

    public boolean getMusic() {
        if (!music_loaded)
            try {
                PreparedStatement st = capybaraMinigame.db.conn.prepareStatement("SELECT music FROM capybara WHERE id=?");
                st.setLong(1, id);
                ResultSet rs = st.executeQuery();
                if (rs.next()) {
                    music = rs.getBoolean("music");
                    music_loaded = true;
                }
                st.closeOnCompletion();
            } catch (SQLException exc) {
                exc.printStackTrace();
            }
        return music;
    }

    public String getCapybaraTheme() {
        if (!theme_loaded)
            try {
                PreparedStatement st = capybaraMinigame.db.conn.prepareStatement("SELECT theme FROM capybara WHERE id=?");
                st.setLong(1, id);
                ResultSet rs = st.executeQuery();
                if (rs.next()) {
                    theme = rs.getString("theme");
                    theme_loaded = true;
                }
                st.closeOnCompletion();
            } catch (SQLException exc) {
                exc.printStackTrace();
            }
        return theme;
    }

    public List<String> getCapybaraThemes() {
        if (!themes_loaded)
            try {
                PreparedStatement st = capybaraMinigame.db.conn.prepareStatement("SELECT themes FROM capybara WHERE id=?");
                st.setLong(1, id);
                ResultSet rs = st.executeQuery();
                if (rs.next()) {
                    themes = new ArrayList<>();
                    String[] ss = rs.getString("themes").split(",");
                    for (String s : ss) themes.add(s);
                    themes_loaded = true;
                }
                st.closeOnCompletion();
            } catch (SQLException exc) {
                exc.printStackTrace();
            }
        return themes;
    }

    public boolean getAutosell() {
        if (!autosell_loaded)
            try {
                PreparedStatement st = capybaraMinigame.db.conn.prepareStatement("SELECT autosell FROM capybara WHERE id=?");
                st.setLong(1, id);
                ResultSet rs = st.executeQuery();
                if (rs.next()) {
                    autosell = rs.getBoolean("autosell");
                    autosell_loaded = true;
                }
                st.closeOnCompletion();
            } catch (SQLException exc) {
                exc.printStackTrace();
            }
        return autosell;
    }

    public void setAutosell(boolean up) {
        try {
            int s = 0;
            if (up) s = 1;
            PreparedStatement st = capybaraMinigame.db.conn.prepareStatement("UPDATE capybara SET autosell=? WHERE id=?");
            st.setInt(1, s);
            st.setLong(2, id);
            st.executeUpdate();
            st.closeOnCompletion();
        } catch (SQLException exc) {
            exc.printStackTrace();
        }
        this.autosell = up;
        this.autosell_loaded = true;
    }

    public void setCapybaraTheme(String up) {
        try {
            PreparedStatement st = capybaraMinigame.db.conn.prepareStatement("UPDATE capybara SET theme=? WHERE id=?");
            st.setString(1, up);
            st.setLong(2, id);
            st.executeUpdate();
            st.closeOnCompletion();
        } catch (SQLException exc) {
            exc.printStackTrace();
        }
        this.theme = up;
        this.theme_loaded = true;

        capybaraMinigame.getTheme(up).pasteClipboard(getPlotPos());
        for (Chunk c : capybaraMinigame.getChunks(getPlotPos()))
            for (Entity e : c.getEntities())
                if (e.getType().equals(EntityType.ITEM))
                    e.remove();
    }

    public void setCapybaraThemes(List<String> up) {
        try {
            String s = "";
            for (String sk : up) {
                s += sk;
                if (!sk.equals(up.get(up.size() - 1))) s += ",";
            }
            PreparedStatement st = capybaraMinigame.db.conn.prepareStatement("UPDATE capybara SET themes=? WHERE id=?");
            st.setString(1, s);
            st.setLong(2, id);
            st.executeUpdate();
            st.closeOnCompletion();
        } catch (SQLException exc) {
            exc.printStackTrace();
        }
        this.themes = up;
        this.themes_loaded = true;
    }

    public void setMusic(boolean up) {
        try {
            int s = 0;
            if (up) s = 1;
            PreparedStatement st = capybaraMinigame.db.conn.prepareStatement("UPDATE capybara SET music=? WHERE id=?");
            st.setInt(1, s);
            st.setLong(2, id);
            st.executeUpdate();
            st.closeOnCompletion();
        } catch (SQLException exc) {
            exc.printStackTrace();
        }
        this.music = up;
        this.music_loaded = true;
    }

    public void setDayAlways(boolean up) {
        try {
            int s = 0;
            if (up) s = 1;
            PreparedStatement st = capybaraMinigame.db.conn.prepareStatement("UPDATE capybara SET day_always=? WHERE id=?");
            st.setInt(1, s);
            st.setLong(2, id);
            st.executeUpdate();
            st.closeOnCompletion();
        } catch (SQLException exc) {
            exc.printStackTrace();
        }
        this.day_always = up;
        this.day_always_loaded = true;
    }

    public void setCapybaraSkins(List<InfoCapybaraSkin> up) {
        try {
            String s = "";
            for (InfoCapybaraSkin sk : up) {
                s += sk.getName();
                if (!sk.equals(up.get(up.size() - 1))) s += ",";
            }
            PreparedStatement st = capybaraMinigame.db.conn.prepareStatement("UPDATE capybara SET capybara_skins=? WHERE id=?");
            st.setString(1, s);
            st.setLong(2, id);
            st.executeUpdate();
            st.closeOnCompletion();
        } catch (SQLException exc) {
            exc.printStackTrace();
        }
        this.capybara_skins = up;
        this.capybara_skins_loaded = true;
    }

    public void setCapybaraSkin(InfoCapybaraSkin up) {
        try {
            PreparedStatement st = capybaraMinigame.db.conn.prepareStatement("UPDATE capybara SET capybara_skins=? WHERE id=?");
            st.setString(1, up.getName());
            st.setLong(2, id);
            st.executeUpdate();
            st.closeOnCompletion();
        } catch (SQLException exc) {
            exc.printStackTrace();
        }
        getCapybaraSkin().setName(up.getName());
        Entity a = Bukkit.getEntity(getSkinUUID());
        if (a != null) getCapybaraSkin().reloadSkin((ArmorStand) a);
    }

    public void setSkinUUID(UUID uuid) {
        try {
            PreparedStatement st = capybaraMinigame.db.conn.prepareStatement("UPDATE capybara SET skin_uuid=? WHERE id=?");
            st.setString(1, uuid.toString());
            st.setLong(2, id);
            st.executeUpdate();
            st.closeOnCompletion();
        } catch (SQLException exc) {
            exc.printStackTrace();
        }
        this.skin_uuid = uuid;
        this.skin_uuid_loaded = true;
    }

    public void setSlimeUUID(UUID uuid) {
        try {
            PreparedStatement st = capybaraMinigame.db.conn.prepareStatement("UPDATE capybara SET slime_uuid=? WHERE id=?");
            st.setString(1, uuid.toString());
            st.setLong(2, id);
            st.executeUpdate();
            st.closeOnCompletion();
        } catch (SQLException exc) {
            exc.printStackTrace();
        }
        this.slime_uuid = uuid;
        this.slime_uuid_loaded = true;
    }

    public void setRebirth(double rebirth) {
        try {
            PreparedStatement st = capybaraMinigame.db.conn.prepareStatement("UPDATE capybara SET rebirth=? WHERE id=?");
            st.setDouble(1, rebirth);
            st.setLong(2, id);
            st.executeUpdate();
            st.closeOnCompletion();
        } catch (SQLException exc) {
            exc.printStackTrace();
        }
        this.rebirth = rebirth;
        this.rebirth_loaded = true;
        MainPlugin.me.scoreboard.update(getPlayer());
    }

    public void setCapybaraUpgrade(int up) {
        try {
            PreparedStatement st = capybaraMinigame.db.conn.prepareStatement("UPDATE capybara SET capybara_upgrade=? WHERE id=?");
            st.setInt(1, up);
            st.setLong(2, id);
            st.executeUpdate();
            st.closeOnCompletion();
        } catch (SQLException exc) {
            exc.printStackTrace();
        }
        this.capybara_upgrade = up;
        this.capybara_upgrade_loaded = true;
        getCapybaraSkin().setSize(up);
        Entity a = Bukkit.getEntity(getSkinUUID());
        if (a != null) getCapybaraSkin().reloadSkin((ArmorStand) a);
    }

    public void setGardenUpgrade(int up) {
        try {
            PreparedStatement st = capybaraMinigame.db.conn.prepareStatement("UPDATE capybara SET garden_upgrade=? WHERE id=?");
            st.setInt(1, up);
            st.setLong(2, id);
            st.executeUpdate();
            st.closeOnCompletion();
        } catch (SQLException exc) {
            exc.printStackTrace();
        }
        this.garden_upgrade = up;
        this.garden_upgrade_loaded = true;
    }

    public void setTokens(int tokens) {
        try {
            PreparedStatement st = capybaraMinigame.db.conn.prepareStatement("UPDATE capybara SET tokens=? WHERE id=?");
            st.setInt(1, tokens);
            st.setLong(2, id);
            st.executeUpdate();
            st.closeOnCompletion();
        } catch (SQLException exc) {
            exc.printStackTrace();
        }
        this.tokens = tokens;
        this.tokens_loaded = true;
        MainPlugin.me.scoreboard.update(getPlayer());
    }

    public void minusTokens(int tokens) {
        setTokens(getTokens() - tokens);
        Player p = Bukkit.getPlayer(getPlayerName());
        if (p != null && tokens != 0)
            sendActionBar(p, LegacyColor.RED + "-" + tokens + LegacyColor.BLUE + points(p));
    }

    public void plusTokens(int tokens) {
        setTokens(getTokens() + tokens);
        Player p = Bukkit.getPlayer(getPlayerName());
        if (p != null && tokens != 0)
            sendActionBar(p, LegacyColor.GREEN + "+" + tokens + LegacyColor.BLUE + points(p));
    }

    public String toString() {
        return "CapybaraPlot[player=" + getPlayerName() + "]";
    }
}
