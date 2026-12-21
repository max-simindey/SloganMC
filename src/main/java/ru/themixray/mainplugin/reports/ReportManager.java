package ru.themixray.mainplugin.reports;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.plugin.java.JavaPlugin;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.event.ClearCacheEvent;
import ru.themixray.mainplugin.util.CustomTextures;
import ru.themixray.mainplugin.util.SQLReader;
import ru.themixray.mainplugin.util.SomeUtil;
import ru.themixray.mainplugin.util.LegacyColor;
import ru.themixray.mainplugin.util.menu.ButtonMenu;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.*;

import static ru.themixray.mainplugin.util.SendLog.sendError;
import static ru.themixray.mainplugin.util.SendLog.sendSuccess;

public class ReportManager implements Listener {
    public List<Report> reports;

    public Map<String,String> rules = new HashMap<>();

    private SQLReader db;
    private JavaPlugin plugin;

    public ReportManager(JavaPlugin plugin) {
        this.db = MainPlugin.me.database;
        this.plugin = plugin;

        new ReportCommand(plugin,this);
        new ReportsCommand(plugin,this);

        reports = new ArrayList<>();

        rules.put("server_hack","Краш/взлом сервера");
        rules.put("server_pr","Пиар сервера (дс/мк)");
        rules.put("cheats","Использование читов");

        rules.put("cheat_akb","Чит AntiKnockBack/Velocity");
        rules.put("cheat_xray","Чит X-Ray");
        rules.put("cheat_freecam","Чит Freecam");
        rules.put("cheat_killaura","Чит KillAura");
        rules.put("cheat_fly","Чит Fly");
        rules.put("cheat_blink","Чит Blink/ClickTP");
        rules.put("cheat_scaffold","Чит Scaffold");
        rules.put("cheat_speed","Чит Speed");
        rules.put("cheat_wh","Чит WallHack");

        rules.put("twinks","Твинки/мультиакк");
        rules.put("destroying","Гриф");
        rules.put("rights_abuse","Злоупотребление правами");
        rules.put("bug_using","Багоюз");
        rules.put("dupe","Дюп");
        rules.put("teaming","Тиминг");
        rules.put("honey","Подлизываться");
        rules.put("player_insult","Оск игрока");
        rules.put("scam","Обман/кража");
        rules.put("spam","Спам/флуд");
        rules.put("forbidden_words","Запретки на стриме");
        rules.put("bypass_chat_filter","Обход фильтра матов");
        rules.put("youtube_pr","Пиар ютуб канала");

        Bukkit.getPluginManager()
            .registerEvents(this,plugin);
    }

    public void addRule(ButtonMenu menu, int x, int y, String rule, String reported) {
        Map<String, Object> data = new HashMap<>();
        data.put("rule_name", rule);
        menu.add(new ButtonMenu.button(new ButtonMenu.onClick() {
            public boolean run(Player p, ButtonMenu.button b, ClickType ct) {
                genFinishMenu(p,(String) b.data.get("rule_name"),reported);
                return true;
            }
            public boolean run(Player p) {
                return true;
            }
        },new ItemStack(Material.PAPER),x,y,
        LegacyColor.WHITE +rules.get(rule),new String[]{},data));
    }

    public void genCheatsMenu(Player player, String reported) {
        ButtonMenu menu = new ButtonMenu("Меню "+ LegacyColor.GRAY +"репорта",4,plugin);

        addRule(menu,2,1,"cheat_akb",reported);
        addRule(menu,3,1,"cheat_xray",reported);
        addRule(menu,4,1,"cheat_freecam",reported);
        addRule(menu,5,1,"cheat_killaura",reported);

        addRule(menu,2,2,"cheat_fly",reported);
        addRule(menu,3,2,"cheat_blink",reported);
        addRule(menu,4,2,"cheat_scaffold",reported);
        addRule(menu,5,2,"cheat_speed",reported);
        addRule(menu,6,2,"cheat_wh",reported);

        menu.add((p) -> {
                genMainMenu(player,reported);
                return true;
            },
            CustomTextures.me.setCustomModel(new ItemStack(
                    Material.RED_DYE),"no"),
            8,0, LegacyColor.RED +"Выйти из меню");

        menu.open(player,false);
    }

    public void genMainMenu(Player player, String reported) {
        ButtonMenu menu = new ButtonMenu("Меню "+ LegacyColor.GRAY +"репорта",5,plugin);

        addRule(menu,1,1,"server_hack",reported);
        menu.add((p) -> {
                genCheatsMenu(p,reported);
                return true;
            }, new ItemStack(Material.PAPER),
        2,1, LegacyColor.WHITE +rules.get("cheats"));

        addRule(menu,1,2,"twinks",reported);
        addRule(menu,2,2,"destroying",reported);
        addRule(menu,3,2,"rights_abuse",reported);
        addRule(menu,4,2,"bug_using",reported);
        addRule(menu,5,2,"dupe",reported);
        addRule(menu,6,2,"teaming",reported);
        addRule(menu,7,2,"server_pr",reported);

        addRule(menu,1,3,"honey",reported);
        addRule(menu,2,3,"player_insult",reported);
        addRule(menu,3,3,"scam",reported);
        addRule(menu,4,3,"spam",reported);
        addRule(menu,5,3,"forbidden_words",reported);
        addRule(menu,6,3,"bypass_chat_filter",reported);
        addRule(menu,7,3,"youtube_pr",reported);

        menu.add((p)-> true,
            CustomTextures.me.setCustomModel(new ItemStack(
                Material.RED_DYE),"no"),
        8,0, LegacyColor.RED +"Выйти из меню");

        menu.open(player,false);
    }

    public void genFinishMenu(Player player, String rule, String reported) {
        ButtonMenu menu = new ButtonMenu("Меню "+ LegacyColor.GRAY +"репорта",3,plugin);

        menu.add((p) -> true,
            CustomTextures.me.setCustomModel(new ItemStack(
                Material.RED_DYE),"no"),
        2,1, LegacyColor.RED +"Отменить");

        menu.add((p) -> false,
            CustomTextures.me.setCustomModel(new ItemStack(
                Material.PAPER),"no"),
        4,1, LegacyColor.WHITE +"Жалоба:",
        LegacyColor.WHITE +"Игрок: "+reported,
        LegacyColor.WHITE +"Правило: "+rules.get(rule));

        menu.add((p) -> {
                Report res = addReport(
                        (int) MainPlugin.me.player.getPlayer(player).getID(),
                        (int) MainPlugin.me.player.getPlayer(reported).getID(),rule);
                if (res != null) {
                    sendSuccess(p,"Жалоба отправлена!");
                    MainPlugin.me.loggerCord.send_notify("`"+player.getName()+
                        "` отправил репорт на `"+reported+"`\n`"+rules.get(rule)+"`\n`"+
                        (res.getReported().split(",").length)+"` репортов");
                } else {
                    sendError(player,"Возникла ошибка при отправке жалобы!");
                }
                return true;
            },
            CustomTextures.me.setCustomModel(new ItemStack(
                Material.LIME_DYE),"yes"),
        6,1, LegacyColor.GREEN +"Отправить");

        menu.open(player,false);
    }

    public void genReportsMenu(Player player, List<Report> reports, boolean is_today) {
        ButtonMenu menu = new ButtonMenu("Меню "+ LegacyColor.GRAY +"репортов",6,plugin);

        if (is_today) {
            menu.add((p) -> {
                genReportsMenu(player,getAllReports(),false);
                return true;
            }, new ItemStack(Material.LIME_DYE), 0, 0,
            LegacyColor.GREEN + "Репорты за сегодня",
            LegacyColor.DARK_GREEN + "Нажмите для репортов за всегда");
        } else {
            menu.add((p) -> {
                genReportsMenu(player,getTodayReports(),true);
                return true;
            }, new ItemStack(Material.RED_DYE), 0, 0,
            LegacyColor.RED + "Репорты за всегда",
            LegacyColor.DARK_RED + "Нажмите для репортов за сегодня");
        }
        menu.add((p) -> false,new ItemStack(Material.GRAY_STAINED_GLASS_PANE),1,0, LegacyColor.GRAY +"Пусто");
        menu.add((p) -> false,new ItemStack(Material.GRAY_STAINED_GLASS_PANE),2,0, LegacyColor.GRAY +"Пусто");
        menu.add((p) -> false,new ItemStack(Material.GRAY_STAINED_GLASS_PANE),3,0, LegacyColor.GRAY +"Пусто");
        menu.add((p) -> false,new ItemStack(Material.GRAY_STAINED_GLASS_PANE),4,0, LegacyColor.GRAY +"Пусто");
        menu.add((p) -> false,new ItemStack(Material.GRAY_STAINED_GLASS_PANE),5,0, LegacyColor.GRAY +"Пусто");
        menu.add((p) -> false,new ItemStack(Material.GRAY_STAINED_GLASS_PANE),6,0, LegacyColor.GRAY +"Пусто");
        menu.add((p) -> false,new ItemStack(Material.GRAY_STAINED_GLASS_PANE),7,0, LegacyColor.GRAY +"Пусто");

        menu.add((p)-> true, CustomTextures.me.setCustomModel(
                new ItemStack(Material.RED_DYE),"no"),
        8,0, LegacyColor.RED +"Выйти из меню");

        int i = 0;
        for (Report r:reports) {
            String name = MainPlugin.me.player.getPlayer(r.getPlayer()).getName();
            ItemStack skull = new ItemStack(Material.PLAYER_HEAD);
            SkullMeta skullmeta = (SkullMeta) skull.getItemMeta();
            skullmeta.setOwningPlayer(SomeUtil.getOfflinePlayer(name));
            skull.setItemMeta(skullmeta);
            Map<String,Object> data = new HashMap<>();
            data.put("report",r);
            menu.add(new ButtonMenu.button(new ButtonMenu.onClick() {
                         public boolean run(Player p) {
                             return false;
                         }
                         public boolean run(Player p, ButtonMenu.button b, ClickType ct) {
                             genReportInfoMenu(p, (Report) b.data.get("report"));
                             return true;
                         }
                     }, skull, i / 5, 1 + i - (i / 5) * 5,
                    LegacyColor.WHITE + "Игрок: "+name,
                    new String[] {LegacyColor.WHITE + "Жалоба: "+rules.get(r.getRule()),
                    LegacyColor.WHITE + "Кол-во: "+(r.getReported().split(
                    ",").length)+" жалоб"},data));
            i++;
        }

        menu.open(player);
    }

    public void genReportInfoMenu(Player player, Report report) {
        ButtonMenu menu = new ButtonMenu("Меню "+ LegacyColor.GRAY +"репорта",3,plugin);

        String name = MainPlugin.me.player.getPlayer(report.getPlayer()).getName();

        menu.add(p -> false, new ItemStack(Material.PAPER),3,1,
            LegacyColor.WHITE + "Игрок: "+name,
            LegacyColor.WHITE + "Жалоба: "+rules.get(report.getRule()),
            LegacyColor.WHITE + "Кол-во: "+(report.getReported().split(",").length)+" жалоб");

        menu.add(p -> {
            report.remove();
            genReportsMenu(player,getTodayReports(),true);
            return true;
        },
        new ItemStack(Material.BARRIER),5,1,
        LegacyColor.RED + "Удалить жалобу");

        menu.add((p)-> {
            genReportsMenu(player,getTodayReports(),true);
            return true;
        }, CustomTextures.me.setCustomModel(new ItemStack(Material.RED_DYE),"no"),
        8,0, LegacyColor.RED +"Назад");

        menu.open(player);
    }

    @EventHandler
    public void onClear(ClearCacheEvent e) {
        reports.clear();
        MainPlugin.me.getLogger().info("Cleared reports cache!");
    }

    public List<Report> getAllReports() {
        List<Report> reports = new ArrayList<>();
        try {
            PreparedStatement st = db.conn.prepareStatement("SELECT id FROM reports");
            ResultSet rs = st.executeQuery();
            while (rs.next()) {
                reports.add(getReport(rs.getInt("id")));
            }
            st.closeOnCompletion();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return reports;
    }

    public List<Report> getTodayReports() {
        List<Report> reports = new ArrayList<>();
        try {
            PreparedStatement st = db.conn.prepareStatement("SELECT id FROM reports WHERE date=?");
            st.setString(1,getTodayDate());
            ResultSet rs = st.executeQuery();
            while (rs.next()) {
                reports.add(getReport(rs.getInt("id")));
            }
            st.closeOnCompletion();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return reports;
    }

    public String getTodayDate() {
        return new SimpleDateFormat("yyyy-MM-dd").format(new Date());
    }

    public Report getReport(int id) {
        for (Report f:reports) {
            if (f.getId() == id) {
                return f;
            }
        }
        return new Report(id);
    }

    public Report getReport(int player,String rule) {
        for (Report f:reports) {
            if (f.getPlayer() == player &&
                    f.getRule().equals(rule)) {
                return f;
            }
        }
        try {
            PreparedStatement st = db.conn.prepareStatement("SELECT id FROM reports WHERE rule=? AND player=?");
            st.setString(1,rule);
            st.setInt(2,player);
            ResultSet rs = st.executeQuery();
            if (rs.next()) {
                Report pf = new Report(rs.getInt("id"));
                reports.add(pf);
                return pf;
            }
            st.closeOnCompletion();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public Report addReport(int reported,int player,String rule) {
        Report r = getReport(player,rule);
        if (r != null) {
            if (r.getReported().contains(String.valueOf(reported)))
                return null;
            r.setReported(r.getReported()+","+reported);
            return r;
        }
        try {
            String sql = "INSERT INTO reports (player,reported,rule,date) VALUES (?,?,?,?)";
            PreparedStatement ps = db.conn.prepareStatement(sql, new String[]{"id"});
            ps.setInt(1, player);
            ps.setString(2, String.valueOf(reported));
            ps.setString(3, rule);
            ps.setString(4, getTodayDate());

            if (ps.executeUpdate() > 0) {
                ResultSet generatedKeys = ps.getGeneratedKeys();
                if (generatedKeys.next()) {
                    int l = generatedKeys.getInt(1);
                    ps.closeOnCompletion();
                    r = new Report(l);
                    reports.add(r);
                    return r;
                }
            }
            ps.closeOnCompletion();

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public class Report {
        public final int id;

        public int player;
        public String rule;
        public String date;
        public String reported;

        public boolean player_loaded = false;
        public boolean rule_loaded = false;
        public boolean reported_loaded = false;
        public boolean date_loaded = false;

        public Report(int id) {
            this.id = id;
        }

        public int getId() {
            return id;
        }

        public void remove() {
            try {
                String sql = "DELETE FROM reports WHERE id=?";
                PreparedStatement ps = db.conn.prepareStatement(sql);
                ps.setInt(1,id);
                ps.executeUpdate();
                ps.closeOnCompletion();
            } catch (SQLException exc) {
                exc.printStackTrace();
            }
            reports.remove(this);
        }

        public void setDate(String date) {
            try {
                PreparedStatement st = db.conn.prepareStatement("UPDATE reports SET date=? WHERE id=?");
                st.setString(1,date);
                st.setLong(2,id);
                st.executeUpdate();
                st.closeOnCompletion();
            } catch (SQLException exc) {
                exc.printStackTrace();
            }
            this.date = date;
            this.date_loaded = true;
        }

        public String getDate() {
            if (!date_loaded)
                try {
                    PreparedStatement st = db.conn.prepareStatement("SELECT date FROM reports WHERE id=?");
                    st.setLong(1,id);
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

        public void setReported(String players) {
            try {
                PreparedStatement st = db.conn.prepareStatement("UPDATE reports SET reported=? WHERE id=?");
                st.setString(1,players);
                st.setLong(2,id);
                st.executeUpdate();
                st.closeOnCompletion();
            } catch (SQLException exc) {
                exc.printStackTrace();
            }
            this.reported = players;
            this.reported_loaded = true;
        }

        public String getReported() {
            if (!reported_loaded)
                try {
                    PreparedStatement st = db.conn.prepareStatement("SELECT reported FROM reports WHERE id=?");
                    st.setLong(1,id);
                    ResultSet rs = st.executeQuery();
                    if (rs.next()) {
                        reported = rs.getString("reported");
                        reported_loaded = true;
                    }
                    st.closeOnCompletion();
                } catch (SQLException exc) {
                    exc.printStackTrace();
                }
            return reported;
        }

        public String getRule() {
            if (!rule_loaded)
                try {
                    PreparedStatement st = db.conn.prepareStatement("SELECT rule FROM reports WHERE id=?");
                    st.setLong(1,id);
                    ResultSet rs = st.executeQuery();
                    if (rs.next()) {
                        rule = rs.getString("rule");
                        rule_loaded = true;
                    }
                    st.closeOnCompletion();
                } catch (SQLException exc) {
                    exc.printStackTrace();
                }
            return rule;
        }

        public int getPlayer() {
            if (!player_loaded)
                try {
                    PreparedStatement st = db.conn.prepareStatement("SELECT player FROM reports WHERE id=?");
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
            return player;
        }
    }
}
