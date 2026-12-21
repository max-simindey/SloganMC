package ru.themixray.mainplugin.listeners;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.MemorySection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.event.ClearCacheEvent;
import ru.themixray.mainplugin.util.*;
import ru.themixray.mainplugin.util.*;
import ru.themixray.mainplugin.util.menu.ButtonMenu;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

import static ru.themixray.mainplugin.util.Icons.blins;
import static ru.themixray.mainplugin.util.Icons.money;

public class QuestsManager implements Listener {
    private JavaPlugin plugin;

    private ConfigReader conf;
    private FileConfiguration file;
    private SQLReader db;

    public List<QuestType> quests_type;

    private Map<String,List<Quest>> quests;

    public QuestsManager(JavaPlugin plugin) {
        this.plugin = plugin;
        this.db = MainPlugin.me.database;

        conf = new ConfigReader(plugin,
        "./", "quests.yml");
        conf.saveDefaultConfig();
        file = conf.getConfig();

        quests_type = new ArrayList<>();
        Set<Map.Entry<String,Object>> m = ((MemorySection)file.get("quests")).getValues(false).entrySet();
        for (Map.Entry<String,Object> e:m) {
            MemorySection v = (MemorySection) e.getValue();
            ItemStack i = null;
            String it = v.getString("item.type");
            if (it.equals("custom")) {
                String c = v.getString("item.name");
                if (c.endsWith("_bottle")) {
                    i = CustomTextures.me.setCustomModel(new ItemStack(Material.GLASS_BOTTLE),c);
                } else if (c.equals("random_spray")) {
                    i = MainPlugin.me.graffiti.getViewSpray(List.of("red_spray","green_spray","blue_spray","purple_spray").get(SomeUtil.randint(0,3)));
                }
            } else if (it.equals("item")) {
                String c = v.getString("item.material").toUpperCase();
                i = new ItemStack(Material.getMaterial(c));
            }
            quests_type.add(new QuestType(e.getKey(),
                    v.getInt("chance"),
                    v.getString("name"),i,
                    v.getString("item.display_name"),
                    v.getInt("value.min"),
                    v.getInt("value.max"),
                    v.getInt("cost.min"),
                    v.getInt("cost.max")));
        }

        quests = new HashMap<>();

        new BukkitRunnable() {
            public void run() {
                for (Player p:Bukkit.getOnlinePlayers())
                    checkQuests(p.getName());
            }
        }.runTaskTimer(plugin,20*60,20*60);

        plugin.getServer().getPluginManager()
            .registerEvents(this,plugin);
    }

    @EventHandler
    public void onKillPlayer(PlayerDeathEvent e) {
        Player player = e.getPlayer();
        Player killer = player.getKiller();
        if (killer != null) {
            if (MainPlugin.me.skywars.getProcess(killer) != null &&
                    MainPlugin.me.skywars.getProcess(player) ==  MainPlugin.me.skywars.getProcess(killer)) {
                progressQuest(killer.getName(),"kill_skywars");
            } else if (MainPlugin.me.bedwars.getProcess(killer) != null &&
                    MainPlugin.me.bedwars.getProcess(player) == MainPlugin.me.bedwars.getProcess(killer)) {
                progressQuest(killer.getName(),"kill_bedwars");
            } else if (MainPlugin.me.hidenseek.getProcess(killer) != null &&
                    MainPlugin.me.hidenseek.getProcess(player) == MainPlugin.me.hidenseek.getProcess(killer)) {
                progressQuest(killer.getName(),"kill_hidenseek");
            } else if (MainPlugin.me.randomrush.getProcess(killer) != null &&
                    MainPlugin.me.randomrush.getProcess(player) == MainPlugin.me.randomrush.getProcess(killer)) {
                progressQuest(killer.getName(),"kill_randomrush");
            } else if (killer.getWorld().getName().equals("skypvp")) {
                progressQuest(killer.getName(),"kill_skypvp");
            }
        }
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        checkQuests(e.getPlayer().getName());
    }

    public void genMenu(Player player) {
        ButtonMenu menu = new ButtonMenu(
                MainPlugin.me.resourcepack.hasResourcePack(player) ?
                CustomTextures.me.getCustomMenu("quests_menu") :
                "Твои " + LegacyColor.GRAY + "квесты", 4, plugin);

        List<Quest> quests = getQuests(player.getName());

        for (int i = 0; i < 5; i++) {
            Quest q = quests.get(i);
            if (q.completed) {
                menu.add((p) -> false, CustomTextures.me.setCustomModel(new ItemStack(Material.LIME_DYE), "yes"),
                        2 + i, 1, String.format(LegacyColor.GREEN + q.getType().item_display_name,
                                String.valueOf(q.value)), LegacyColor.DARK_GREEN + "Квест выполнен");
            } else {
                menu.add((p) -> false, q.getType().item, 2 + i, 1, String.format(
                                LegacyColor.RED + q.getType().item_display_name, String.valueOf(q.value)),
                        LegacyColor.DARK_RED + "Награда: " + LegacyColor.GOLD + LegacyColor.BOLD + q.cost + ((!q.is_blins)?money(player):blins(player)),
                        LegacyColor.DARK_RED + "Выполнено: "+ LegacyColor.BOLD +q.progress+"/"+q.value);
            }
        }

        for (int i = 0; i < 5; i++) {
            Quest q = quests.get(i+5);
            if (q.completed) {
                menu.add((p) -> false, CustomTextures.me.setCustomModel(new ItemStack(Material.LIME_DYE), "yes"),
                        2 + i, 2, String.format(LegacyColor.GREEN + q.getType().item_display_name,
                                String.valueOf(q.value)), LegacyColor.DARK_GREEN + "Квест выполнен");
            } else {
                menu.add((p) -> false, q.getType().item, 2 + i, 2, String.format(
                                LegacyColor.RED + q.getType().item_display_name, String.valueOf(q.value)),
                        LegacyColor.DARK_RED + "Награда: " + LegacyColor.GOLD + LegacyColor.BOLD + q.cost +((!q.is_blins)?money(player):blins(player)),
                        LegacyColor.DARK_RED + "Выполнено: "+ LegacyColor.BOLD +q.progress+"/"+q.value);
            }
        }

        menu.open(player,false);
    }

    @EventHandler
    public void onClear(ClearCacheEvent e) {
        for (String p:new HashSet<>(quests.keySet()))
            if (!e.getPlayersName().contains(p)) quests.remove(p);
        MainPlugin.me.getLogger().info("Cleared quests cache!");
    }

    public void checkQuests(String player) {
        int id = (int) MainPlugin.me.player.getPlayer(player).getID();
        if (selectQuests(id) != null) {
            if (canUpdateQuests(id)) {
                updateQuests(id,randomQuests(),false);
            }
        } else {
            insertQuests(id,randomQuests());
        }
    }

    public List<String> notification_cooldown = new ArrayList<>();

    public void sendNotification(String player, Quest q, boolean done) {
        QuestType type = q.getType();
        String notification_id = player + type.name + done;
        Player p = Bukkit.getPlayer(player);

        if (notification_cooldown.contains(notification_id) || p == null) return;

        if (!done) SomeUtil.sendToast(p, type.item, Component.text("Выполнено: "+q.progress+"/"+q.value));
        else SomeUtil.sendChallengeToast(p, type.item, Component.text(String.format(type.display_name,String.valueOf(q.value))));

        notification_cooldown.add(notification_id);

        new BukkitRunnable() {
            public void run() {
                notification_cooldown.remove(notification_id);
            }
        }.runTaskLater(plugin, 10 * 20);
    }

    public void progressQuest(String player, String quest) {
        List<Quest> quests = getQuests(player);
        boolean progressed = false;
        for (Quest q : quests) {
            if (q.name.equals(quest)) {
                if (!q.completed) {
                    q.progress += 1;
                    if (q.progress >= q.value) {
                        q.completed = true;
                        sendNotification(player, q, true);

                        if (q.is_blins) {
                            MainPlugin.me.player.getPlayer(player).plusBlins(q.cost);
                        } else {
                            MainPlugin.me.money.getBalance(player).plus(q.cost);
                        }
                    } else {
                        sendNotification(player, q, false);
                    }
                    progressed = true;
                }
            }
        }
        if (progressed)
            setQuests(player, quests, true);
    }

    public void setQuests(String player,
                          List<Quest> quests,
                          boolean only_progress) {
        int id = (int) MainPlugin.me.player.getPlayer(player).getID();
        if (getQuests(player) == null) insertQuests(id,quests);
        else updateQuests(id,quests,only_progress);
        this.quests.put(player,quests);
    }

    public List<Quest> randomQuests() {
        return randomQuests(10,new ArrayList<>());
    }

    public List<Quest> randomQuests(int size,List<String> without) {
        List<Quest> quests = new ArrayList<>();
        int[] chances = SomeUtil.randints(size,0,100);
        int[] index = SomeUtil.randints(size,0,quests_type.size()-1,false);
        int[] rand = SomeUtil.randints(size,0,100);
        for (int i = 0; i < size; i++) {
            QuestType type = quests_type.get(index[i]);
            if (!without.contains(type.name)) {
                if (chances[i] <= type.chance) {
                    Quest quest = type.getQuest(rand[i] / 100f);
                    quests.add(quest);
                }
            }
        }
        List<String> now_without = new ArrayList<>(without);
        for (Quest h:quests) now_without.add(h.name);
        if (quests.size() != size)
            quests.addAll(randomQuests(size-quests.size(),now_without));
        return quests;
    }

    public List<Quest> getQuests(String player) {
        if (quests.containsKey(player)) return quests.get(player);
        int id = (int) MainPlugin.me.player.getPlayer(player).getID();
        List<Quest> quests = new ArrayList<>();
        Map<String,Object> select = selectQuests(id);
        if (select == null) {
            quests = randomQuests();
            insertQuests(id,quests);
        } else {
            List<String> names = (List<String>) select.get("names");
            List<String> costs = (List<String>) select.get("costs");
            List<String> counts = (List<String>) select.get("counts");
            List<String> complete = (List<String>) select.get("complete");
            List<String> progress = (List<String>) select.get("progress");
            List<String> is_blins = (List<String>) select.get("is_blins");

            int size = names.size();
            for (int i = 0; i < size; i++) {
                quests.add(new Quest(names.get(i),
                    Integer.parseInt(counts.get(i)),
                    Integer.parseInt(costs.get(i)),
                    complete.get(i).equals("true"),
                    Integer.parseInt(progress.get(i)),
                    is_blins.get(i).equals("true")));
            }
        }
        this.quests.put(player,quests);
        return quests;
    }

    public QuestType getQuestType(String name) {
        for (QuestType q:quests_type)
            if (q.name.equals(name))
                return q;
        return null;
    }


    private void insertQuests(long id,
                              List<Quest> quests) {
        String date = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
                .format(Calendar.getInstance().getTime());

        List<String> counts = new ArrayList<>();
        List<String> names = new ArrayList<>();
        List<String> costs = new ArrayList<>();
        List<String> complete = new ArrayList<>();
        List<String> progress = new ArrayList<>();
        List<String> is_blins = new ArrayList<>();

        for (Quest q:quests) {
            names.add(q.name);
            costs.add(String.valueOf(q.cost));
            counts.add(String.valueOf(q.value));
            complete.add(String.valueOf(q.completed));
            progress.add(String.valueOf(q.progress));
            is_blins.add(String.valueOf(q.is_blins));
        }

        try {
            String sql = "INSERT INTO quest (id, names, costs, counts, complete, progress, last_date, is_blins) VALUES (?,?,?,?,?,?,?,?)";
            PreparedStatement ps = db.conn.prepareStatement(sql);
            ps.setLong(1, id);
            ps.setString(2, String.join(",",names));
            ps.setString(3, String.join(",",costs));
            ps.setString(4, String.join(",",counts));
            ps.setString(5, String.join(",",complete));
            ps.setString(6, String.join(",",progress));
            ps.setString(7, date);
            ps.setString(8, String.join(",",is_blins));
            ps.executeUpdate();
            ps.closeOnCompletion();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void updateQuests(long id,
                              List<Quest> quests,
                              boolean only_progress) {
        String date = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
                .format(Calendar.getInstance().getTime());

        List<String> counts = new ArrayList<>();
        List<String> names = new ArrayList<>();
        List<String> costs = new ArrayList<>();
        List<String> complete = new ArrayList<>();
        List<String> progress = new ArrayList<>();
        List<String> is_blins = new ArrayList<>();

        if (!only_progress) {
            for (Quest q:quests) {
                names.add(q.name);
                costs.add(String.valueOf(q.cost));
                counts.add(String.valueOf(q.value));
                complete.add(String.valueOf(q.completed));
                progress.add(String.valueOf(q.progress));
                is_blins.add(String.valueOf(q.is_blins));
            }

            try {
                PreparedStatement st = db.conn.prepareStatement("UPDATE quest SET names=?,costs=?,counts=?,complete=?,progress=?,last_date=?,is_blins=? WHERE id=?");
                st.setString(1, String.join(",",names));
                st.setString(2, String.join(",",costs));
                st.setString(3, String.join(",",counts));
                st.setString(4, String.join(",",complete));
                st.setString(5, String.join(",",progress));
                st.setString(6, date);
                st.setString(7, String.join(",",is_blins));
                st.setLong(8, id);
                st.executeUpdate();
                st.closeOnCompletion();
            } catch (SQLException exc) {
                exc.printStackTrace();
            }
        } else {
            for (Quest q:quests) {
                complete.add(String.valueOf(q.completed));
                progress.add(String.valueOf(q.progress));
            }

            try {
                PreparedStatement st = db.conn.prepareStatement("UPDATE quest SET complete=?,progress=? WHERE id=?");
                st.setString(1, String.join(",",complete));
                st.setString(2, String.join(",",progress));
                st.setLong(3, id);
                st.executeUpdate();
                st.closeOnCompletion();
            } catch (SQLException exc) {
                exc.printStackTrace();
            }
        }
    }

    private boolean canUpdateQuests(long id) {
        try {
            Date date = Calendar.getInstance().getTime();
            Date date1 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
                    .parse((String) selectQuests(id).get("last_date"));
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(date1);
            calendar.add(Calendar.HOUR_OF_DAY,72);
            date1 = calendar.getTime();
            return date.after(date1);
        } catch (ParseException e) {
            return true;
        }
    }

    private Map<String,Object> selectQuests(long id) {
        Map<String,Object> map = null;
        try {
            PreparedStatement st = db.conn.prepareStatement(
                "SELECT names,costs,counts,complete,progress,last_date,is_blins FROM quest WHERE id=?");
            st.setLong(1,id);
            ResultSet rs = st.executeQuery();
            if (rs.next()) {
                map = new HashMap<>();
                map.put("names",List.of(rs.getString("names").split(",")));
                map.put("costs",List.of(rs.getString("costs").split(",")));
                map.put("counts",List.of(rs.getString("counts").split(",")));
                map.put("complete",List.of(rs.getString("complete").split(",")));
                map.put("is_blins",List.of(rs.getString("is_blins").split(",")));
                map.put("progress",List.of(rs.getString("progress").split(",")));
                map.put("last_date",rs.getString("last_date"));
            }
            st.closeOnCompletion();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return map;
    }

    public class QuestType {
        public final String name;
        public final String display_name;
        public final int chance;

        public final ItemStack item;
        public final String item_display_name;

        public final int value_min;
        public final int value_max;
        public final int cost_min;
        public final int cost_max;

        public QuestType(String name,
                         int chance,
                         String display_name,
                         ItemStack item,
                         String item_display_name,
                         int value_min,
                         int value_max,
                         int cost_min,
                         int cost_max) {
            this.name = name;
            this.chance = chance;
            this.display_name = display_name;

            this.item = item;
            this.item_display_name = item_display_name;

            this.value_min = value_min;
            this.value_max = value_max;

            this.cost_min = cost_min;
            this.cost_max = cost_max;
        }

        public Quest getQuest() {
            return getQuest(SomeUtil.randint(0,100)/100f);
        }

        public Quest getQuest(float rand) {
            int cost = (int) (cost_min+((cost_max-cost_min)*rand));
            boolean is_blins = false;
            if (cost > 10 && cost == cost_max) {
                cost = cost / 10;
                is_blins = true;
            }
            return new Quest(name,
                (int) (value_min+((value_max-value_min)*rand)),
                    cost,false,0,is_blins);
        }
    }

    public class Quest {
        public String name;
        public int value;
        public int cost;
        public boolean completed;
        public int progress;
        public boolean is_blins;

        public Quest(String name,
                     int value,
                     int cost,
                     boolean completed,
                     int progress,
                     boolean is_blins) {
            this.name = name;
            this.value = value;
            this.cost = cost;
            this.completed = completed;
            this.progress = progress;
            this.is_blins = is_blins;
        }

        public QuestType getType() {
            return getQuestType(name);
        }
    }
}
