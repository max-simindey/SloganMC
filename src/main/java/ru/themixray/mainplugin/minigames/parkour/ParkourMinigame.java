package ru.themixray.mainplugin.minigames.parkour;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.minigames.abc.Minigame;
import ru.themixray.mainplugin.minigames.abc.Minigames;
import ru.themixray.mainplugin.minigames.abc.Process;
import ru.themixray.mainplugin.scoreboard.ScoreMenu;
import ru.themixray.mainplugin.util.ConfigReader;
import ru.themixray.mainplugin.util.LegacyColor;
import ru.themixray.mainplugin.util.SQLReader;
import ru.themixray.mainplugin.util.SomeUtil;
import ru.themixray.mainplugin.util.*;
import ru.themixray.mainplugin.event.WorldPreTeleportEvent;
import ru.themixray.mainplugin.event.WorldTeleportEvent;
import ru.themixray.mainplugin.worlds.WorldSection;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import static ru.themixray.mainplugin.util.Icons.money;

public class ParkourMinigame implements Listener, Minigame {
    public JavaPlugin plugin;
    public SQLReader db;
    public ConfigReader conf;
    public FileConfiguration file;
    public List<Checkpoint> points;
    public List<List<Location>> levels;
    public World world;

    public ParkourMinigame(JavaPlugin plugin) {
        this.plugin = plugin;

        db = MainPlugin.me.database;
        points = new ArrayList<>();

        conf = new ConfigReader(plugin,"./","parkour.yml");
        conf.saveDefaultConfig(); file = conf.getConfig();

        world = Bukkit.getWorld("soda_parkour");

        Minigames.registerMinigame(this);

        levels = new ArrayList<>();
        for (String s:file.getStringList("levels")) {
            List<Location> l = new ArrayList<>();
            if (s.contains(";")) {
                for (String d:s.split(";")) {
                    String[] j = d.split(",");
                    l.add(new Location(world,
                        Integer.parseInt(j[0]),
                        Integer.parseInt(j[1]),
                        Integer.parseInt(j[2])));
                }
            } else {
                String[] j = s.split(",");
                l.add(new Location(world,
                    Integer.parseInt(j[0]),
                    Integer.parseInt(j[1]),
                    Integer.parseInt(j[2])));
            }
            levels.add(l);
        }

        Bukkit.getServer().getPluginManager().registerEvents(this,plugin);
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent e) {
        Player p = e.getPlayer();
        if (e.getAction().equals(Action.PHYSICAL)) {
            if (e.getClickedBlock().getType().equals(Material.BIRCH_PRESSURE_PLATE)) {
                WorldSection s = ((MainPlugin) plugin).worlds.getSection(p.getWorld().getName());
                if (s != null && s.getName().equals("parkour")) {
                    Location l = e.getClickedBlock().getLocation();
                    Checkpoint c = getPoint(p,l);
                    if (c == null) {
                        createPoint(p,l);
                        MainPlugin.me.money.getBalance(p.getName()).plus(1);
                        p.setBedSpawnLocation(l,true);
                    }
                }
            }
        } else if (e.getAction().equals(Action.RIGHT_CLICK_AIR)) {
            if (isSkipLevel(e.getItem()) && p.getCooldown(Material.FIREWORK_ROCKET) <= 0) {
                int l = getLevel(p)+1;
                if (l < levels.size()) {
                    if (!p.hasPermission("mainplugin.benefits")) {
                        ((MainPlugin) plugin).money.getBalance(p.getName()).minus(20);

                        if (SomeUtil.randint(0, 5) == 2) {
                            new BukkitRunnable() {
                                public void run() {
                                    MainPlugin.sendSgplusAD(p, "Пропуск уровней бесплатен для ");
                                }
                            }.runTaskLater(MainPlugin.me, 20);
                        }
                    }
                    p.teleport(levels.get(l).get(0));
                    p.setCooldown(Material.FIREWORK_ROCKET, 6000);
                    setSkipLevel(p.getInventory(), p);
                }
            }
        } else if (e.getAction().equals(Action.RIGHT_CLICK_BLOCK)) {
            if (isSkipLevel(e.getItem())) {
                e.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onItemMove(InventoryDragEvent e) {
        WorldSection ws = MainPlugin.me.worlds.getSection(e.getWhoClicked().getWorld().getName());
        if (ws != null && ws.getName().equals("parkour") &&
                e.getOldCursor() != null && (isSkipLevel(e.getOldCursor()) ||
                e.getOldCursor().getType().equals(Material.BARRIER))) e.setCancelled(true);
    }

    @EventHandler
    public void onItemClick(InventoryClickEvent e) {
        WorldSection ws = MainPlugin.me.worlds.getSection(e.getWhoClicked().getWorld().getName());
        if (ws != null && ws.getName().equals("parkour") &&
                e.getCurrentItem() != null && (isSkipLevel(e.getCurrentItem()) ||
                e.getCurrentItem().getType().equals(Material.BARRIER))) e.setCancelled(true);
    }

    @EventHandler
    public void onItemDrop(PlayerDropItemEvent e) {
        WorldSection ws = MainPlugin.me.worlds.getSection(e.getPlayer().getWorld().getName());
        if (ws != null && ws.getName().equals("parkour") &&
                e.getItemDrop() != null && (isSkipLevel(e.getItemDrop().getItemStack()) ||
                e.getItemDrop().getType().equals(Material.BARRIER))) e.setCancelled(true);
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent e) {
        for (int i = 0; i < e.getDrops().size(); i++) {
            if (isSkipLevel(e.getDrops().get(i)) ||
                    e.getDrops().get(i).getType().equals(Material.BARRIER)) {
                e.getDrops().remove(i);
                break;
            }
        }
    }

    public boolean isSkipLevel(ItemStack item) {
        return item != null && item.getItemMeta() != null && item.getItemMeta().getDisplayName().startsWith(
                LegacyColor.GREEN + "Пропустить уровень" + LegacyColor.GRAY + " - " + LegacyColor.GOLD)
                && item.getType().equals(Material.FIREWORK_ROCKET);
    }

    public void setSkipLevel(PlayerInventory inv, Player p) {
        ItemStack speed;
        if (p.hasPermission("mainplugin.benefits")) {
            speed = new ItemStack(Material.FIREWORK_ROCKET);
            ItemMeta meta = speed.getItemMeta();
            meta.setDisplayName(LegacyColor.GREEN + "Пропустить уровень" + LegacyColor.GRAY + " - " + LegacyColor.GOLD + LegacyColor.BOLD + "0"+money(p));
            speed.setItemMeta(meta);
        } else {
            int balance = ((MainPlugin) plugin).money.getBalance(p.getName()).count;
            if (balance >= 20) {
                speed = new ItemStack(Material.FIREWORK_ROCKET);
                ItemMeta meta = speed.getItemMeta();
                meta.setDisplayName(LegacyColor.GREEN + "Пропустить уровень" + LegacyColor.GRAY + " - " + LegacyColor.GOLD + LegacyColor.BOLD + "20"+money(p));
                speed.setItemMeta(meta);
            } else {
                speed = new ItemStack(Material.BARRIER);
                ItemMeta meta = speed.getItemMeta();
                meta.setDisplayName(LegacyColor.RED + "Пропустить уровень" + LegacyColor.GRAY + " - " + LegacyColor.GOLD + LegacyColor.BOLD + "20"+money(p));
                speed.setItemMeta(meta);
            }
        }

        inv.setItem(0,speed);
    }

    @EventHandler
    public void onPreWorldTP(WorldPreTeleportEvent e) {
        Player p = e.getPlayer();
        if (e.getToSection() != null && e.getToSection().getName().equals("parkour") &&
                (e.getFromSection() == null || !e.getFromSection().getName().equals("parkour"))) {
            p.getInventory().setHeldItemSlot(4);
            ((MainPlugin) plugin).scoreboard.update(p);
        } else if (e.getFromSection() != null && e.getFromSection().getName().equals("parkour") &&
                (e.getToSection() == null || !e.getToSection().getName().equals("parkour"))) {
            ((MainPlugin) plugin).scoreboard.update(p);
        }
    }

    @EventHandler
    public void onWorldTP(WorldTeleportEvent e) {
        Player p = e.getPlayer();
        if (e.getToSection() != null && e.getToSection().getName().equals("parkour") &&
                (e.getFromSection() == null || !e.getFromSection().getName().equals("parkour"))) {
            setSkipLevel(p.getInventory(), p);
        }
    }

    public int getLevel(Player p) {
        Checkpoint cp = getLastPoint(p);
        if (cp == null) return 0;
        Location now = cp.getLocation();
        int c = 0;
        for (List<Location> l:levels) {
            for (Location loc:l) {
                if (loc.getWorld().getName().equals(now.getWorld().getName()) &&
                    loc.getBlockX() == now.getBlockX() &&
                    loc.getBlockY() == now.getBlockY() &&
                    loc.getBlockZ() == now.getBlockZ()) {
                    return c;
                }
            }
            c++;
        }
        return -1;
    }

    public int getTotalLevels(Player p) {
        int c = 0;
        try {
            PreparedStatement st = db.conn.prepareStatement("SELECT id FROM parkour WHERE player=? AND world=?");
            st.setString(1,p.getName());
            st.setString(2,p.getWorld().getName());
            ResultSet rs = st.executeQuery();
            while (rs.next()) c++;
            st.closeOnCompletion();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return c;
    }

    public List<Location> findNear(Location l) {
        List<Location> near = new ArrayList<>();
        near.add(l.clone().add(0,0,0));
        near.add(l.clone().add(0,0,1));
        near.add(l.clone().add(0,0,-1));
        near.add(l.clone().add(1,0,0));
        near.add(l.clone().add(-1,0,0));
        List<Location> turn = new ArrayList<>();
        for (Location n:near)
            if (n.getBlock().getType().equals(
                Material.BIRCH_PRESSURE_PLATE))
                turn.add(n);
        return turn;
    }

    public Checkpoint getLastPoint(Player p) {
        try {
            PreparedStatement st = db.conn.prepareStatement("SELECT id FROM parkour WHERE player=? ORDER BY id DESC LIMIT 1");
            st.setString(1,p.getName());
            ResultSet rs = st.executeQuery();
            if (rs.next()) {
                int i = rs.getInt("id");
                st.closeOnCompletion();
                Checkpoint c = new Checkpoint(this, i);
                return c;
            } else {
                st.closeOnCompletion();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public Checkpoint getPoint(Player p, Location loc) {
        for (Location l:findNear(loc)) {
            for (Checkpoint c:points) {
                if (c.getLocation().getWorld().equals(l.getWorld()) &&
                        c.getLocation().getBlockX() == l.getBlockX() &&
                        c.getLocation().getBlockY() == l.getBlockY() &&
                        c.getLocation().getBlockZ() == l.getBlockZ() &&
                        c.getPlayer().equals(p.getName())) {
                    return c;
                }
            }
            try {
                PreparedStatement st = db.conn.prepareStatement("SELECT id FROM parkour WHERE player=? AND world=? AND x=? AND y=? AND z=?");
                st.setString(1,p.getName());
                st.setString(2,l.getWorld().getName());
                st.setInt(3,l.getBlockX());
                st.setInt(4,l.getBlockY());
                st.setInt(5,l.getBlockZ());
                ResultSet rs = st.executeQuery();
                if (rs.next()) {
                    int i = rs.getInt("id");
                    st.closeOnCompletion();
                    Checkpoint c = new Checkpoint(this, i);
                    points.add(c);
                    return c;
                } else {
                    st.closeOnCompletion();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        return null;
    }

    public Checkpoint createPoint(Player p, Location l) {
        try {
            String sql = "INSERT INTO parkour (player,x,y,z,world) VALUES (?,?,?,?,?)";
            PreparedStatement ps = db.conn.prepareStatement(sql, new String[] { "id" });
            ps.setString(1,p.getName());
            ps.setInt(2,l.getBlockX());
            ps.setInt(3,l.getBlockY());
            ps.setInt(4,l.getBlockZ());
            ps.setString(5,l.getWorld().getName());

            if (ps.executeUpdate() > 0) {
                ResultSet generatedKeys = ps.getGeneratedKeys();
                if (generatedKeys.next()) {
                    int k = generatedKeys.getInt(1);
                    ps.closeOnCompletion();
                    Checkpoint h = new Checkpoint(this, k);
                    points.add(h);
                    return h;
                }
            }
            ps.closeOnCompletion();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public String getName() {
        return "parkour";
    }

    @Override
    public Process getProcess(Player player) {
        return null;
    }

    @Override
    public Process getProcess(World world) {
        return null;
    }

    @Override
    public boolean joinPlayer(Player player) {
        return MainPlugin.me.worlds.teleport(player, world.getName());
    }

    @Override
    public boolean joinToFriend(Player player, Player friend) {
        if (!friend.getWorld().equals(world)) return false;
        return MainPlugin.me.worlds.teleport(player, world.getName());
    }

    @Override
    public boolean quitToHub(Player player) {
        return MainPlugin.me.worlds.teleport(player, "hub");
    }

    @Override
    public boolean hasPlayer(Player player) {
        return world.getPlayers().contains(player);
    }

    @Override
    public ScoreMenu updateScoreboard(Player p, ScoreMenu scoreboard) {
        scoreboard.set(LegacyColor.GRAY + "Паркур");
        scoreboard.set("");
        scoreboard.set(LegacyColor.DARK_AQUA + "Пройдено: " + LegacyColor.AQUA + MainPlugin.me.parkour.getTotalLevels(p));
        scoreboard.set(LegacyColor.GOLD + "Монеты: " + LegacyColor.YELLOW + MainPlugin.me.money.getBalance(p.getName()).count+money(p));
        scoreboard.set(LegacyColor.DARK_GREEN + "Онлайн: " + LegacyColor.GREEN + MainPlugin.me.getOnline(MainPlugin.me.subdomain.getSubdomain(p.getName())));
        scoreboard.set("");
        scoreboard.set(LegacyColor.GRAY + "Выйти в хаб: /hub");
        return scoreboard;
    }

    @Override
    public void sendMenu(Player player) {
        MainPlugin.me.menu.genDefaultHubMainMenu(player);
    }

    @Override
    public int getMaxProcessOnline() {
        return world.getPlayerCount();
    }

    @Override
    public int getTotalOnline() {
        return world.getPlayerCount();
    }
}
