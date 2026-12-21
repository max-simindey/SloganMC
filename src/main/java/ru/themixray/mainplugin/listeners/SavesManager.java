package ru.themixray.mainplugin.listeners;

import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerBedEnterEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.json.JSONArray;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.event.ClearCacheEvent;
import ru.themixray.mainplugin.util.ExperienceManager;
import ru.themixray.mainplugin.util.SQLReader;
import ru.themixray.mainplugin.util.SerializerItemStack;
import ru.themixray.mainplugin.util.TableRow;
import ru.themixray.mainplugin.util.*;
import ru.themixray.mainplugin.worlds.WorldInfo;
import ru.themixray.mainplugin.worlds.WorldSection;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;

public class SavesManager implements Listener {
    private SQLReader db;
    private JavaPlugin plugin;
    public List<lastSection> lastSections = new ArrayList<>();

    public SavesManager(JavaPlugin plugin) {
        this.plugin = plugin;
        plugin.getServer().getPluginManager().registerEvents(this, plugin);
        db = MainPlugin.me.database;

        for (Player p:Bukkit.getOnlinePlayers()) {
            getSection(p.getName()).setToPlayer(p);
        }
    }

    @EventHandler()
    public void onQuit(PlayerQuitEvent e) {
        setLast(e.getPlayer());
    }

    @EventHandler
    public void onClear(ClearCacheEvent e) {
        lastSections.removeIf((n) -> !e.getPlayersName().contains(n.getPlayerName()));
        MainPlugin.me.getLogger().info("Cleared last listener cache!");
    }

    @EventHandler
    public void onBedEnter(PlayerBedEnterEvent e) {
        if (e.getBedEnterResult().equals(PlayerBedEnterEvent.BedEnterResult.OK))
            getSection(e.getPlayer().getName())
                .getLocation(e.getBed().getWorld().getName())
                .setSpawnpoint(e.getBed().getLocation());
    }

    @EventHandler
    public void onRespawn(PlayerRespawnEvent e) {
        lastSection section = getSection(e.getPlayer().getName());
        if (section != null) {
            lastLocation loc = section.getLocation(e.getPlayer().getWorld().getName());
            if (loc != null) {
                e.setRespawnLocation(loc.getSpawnpoint());
            }
        }
    }

    public void removeWorld(String world) {
        for (lastSection s:lastSections)
            s.locations.removeIf(l -> l.getLoc().getWorld().getName().equals(world));
        try {
            String sql = "DELETE FROM last WHERE world=?";
            PreparedStatement ps = db.conn.prepareStatement(sql);
            ps.setString(1,world);
            ps.executeUpdate();
            ps.closeOnCompletion();
        } catch (SQLException exc) {
            exc.printStackTrace();
        }
    }

    public lastSection getSection(String player) {
        for (lastSection s:lastSections)
            if (s.getPlayerName().equals(player)) return s;
        lastSection s = new lastSection(MainPlugin.me.player.getPlayer(player));
        lastSections.add(s);
        return s;
    }

    public int sermode(GameMode gm) {
        if (gm == GameMode.CREATIVE) {
            return 1;
        } else if (gm == GameMode.SURVIVAL) {
            return 0;
        } else if (gm == GameMode.ADVENTURE) {
            return 2;
        } else if (gm == GameMode.SPECTATOR) {
            return 3;
        }
        return 0;
    }

    public GameMode germode(int gm) {
        if (gm == 1) {
            return GameMode.CREATIVE;
        } else if (gm == 0) {
            return GameMode.SURVIVAL;
        } else if (gm == 2) {
            return GameMode.ADVENTURE;
        } else if (gm == 3) {
            return GameMode.SPECTATOR;
        }
        return GameMode.SURVIVAL;
    }

    public void setLast(Player p) {
        getSection(p.getName()).setFromPlayer(p);
    }

    public class lastSection {
        private PlayerManager.PlayerField player;
        private List<lastLocation> locations;

        public lastSection(PlayerManager.PlayerField p) {
            this.player = p;
            this.locations = new ArrayList<>();
        }

        public String getPlayerName() {
            return player.getName();
        }

        public void removeLocation(String world) {
            locations.removeIf(l -> l.getLoc().getWorld().getName().equals(world));
            try {
                String sql = "DELETE FROM last WHERE player=? AND world=?";
                PreparedStatement ps = db.conn.prepareStatement(sql);
                ps.setLong(1,player.getID());
                ps.setString(2,world);
                ps.executeUpdate();
                ps.closeOnCompletion();
            } catch (SQLException exc) {
                exc.printStackTrace();
            }
        }

        public lastLocation getLocation() {
            return getLocation(Bukkit.getPlayer(player.getName()).getWorld().getName());
        }

        public lastLocation getLocation(String world) {
            lastLocation l = getLocationForce(world);
            if (l == null) {
                l = new lastLocation(TableRow.insertRow("last", List.of(
                        "player","gm","exp","hp","food","items",
                        "x","y","z","yaw","pitch","world",
                        "ender","spawnpoint","effects"), (ps) -> {
                    WorldInfo w = MainPlugin.me.worlds.getWorld(world);

                    ps.setLong(1,player.getID());
                    ps.setInt(2,sermode(GameMode.SURVIVAL));
                    ps.setInt(3,0);
                    ps.setInt(4,20);
                    ps.setInt(5,20);
                    ps.setString(6,new JSONArray(Collections.nCopies(41,null)).toString());
                    if (w != null) {
                        Location loc = w.toLocation();
                        ps.setDouble(7, loc.getX());
                        ps.setDouble(8, loc.getY());
                        ps.setDouble(9, loc.getZ());
                        ps.setFloat(10, loc.getYaw());
                        ps.setFloat(11, loc.getPitch());
                    } else {
                        ps.setDouble(7, 0.5);
                        ps.setDouble(8, 100);
                        ps.setDouble(9, 0.5);
                        ps.setFloat(10, 0);
                        ps.setFloat(11, 0);
                    }
                    ps.setString(12,world);
                    ps.setString(13,new JSONArray(Collections.nCopies(27,null)).toString());
                    ps.setString(14,"default");
                    ps.setString(15,"");
                }),player);
                locations.add(l);
            }
            return l;
        }

        public lastLocation getLocationForce(String world) {
            World w;
            for (lastLocation ll:locations) {
                try {
                    w = ll.getLoc().getWorld();
                } catch (Exception e) {
                    continue;
                }
                
                if (w != null && w.getName().equals(world))
                    return ll;
            }
            try {
                PreparedStatement st0 = db.conn.prepareStatement("SELECT id FROM last WHERE player=? AND world=?");
                st0.setLong(1,player.getID());
                st0.setString(2,world);
                ResultSet rs = st0.executeQuery();
                if (rs.next()) {
                    int i = rs.getInt("id");
                    st0.closeOnCompletion();
                    lastLocation l = new lastLocation(i,player);
                    locations.add(l);
                    return l;
                } else {
                    st0.closeOnCompletion();
                }
            } catch (SQLException exc) {
                exc.printStackTrace();
            }
            return null;
        }

        public void setToPlayer(Player player) {
            getLocation(player.getWorld().getName()).setToPlayer(player);
        }

        public void setToPlayer(Player player,boolean teleport) {
            getLocation(player.getWorld().getName()).setToPlayer(player,teleport);
        }

        public void setToPlayer(Player player,String w) {
            getLocation(w).setToPlayer(player);
        }

        public void setToPlayer(Player player,String w,boolean teleport) {
            getLocation(w).setToPlayer(player,teleport);
        }

        public void setFromPlayer(Player player) {
            if (player.getWorld() != null) {
                lastLocation l = getLocation(player.getWorld().getName());
                if (l != null) {
                    l.setFromPlayer(player);
                }
            }
        }
    }

    public class lastLocation extends TableRow {
        private PlayerManager.PlayerField player;

        public lastLocation(long id, PlayerManager.PlayerField player) {
            super(id);
            this.player = player;
        }

        public void setLoc(Location loc) {
            try {
                loc.setWorld(getLoc().getWorld());
            } catch (NullPointerException exc) {}

            _setCache("loc",loc);
            _setDouble("x",loc.getX());
            _setDouble("y",loc.getY());
            _setDouble("z",loc.getZ());
            _setFloat("yaw",loc.getYaw());
            _setFloat("pitch",loc.getPitch());
        }

        public void setExp(float exp) {
            String name = getLoc().getWorld().getName();
            WorldSection ws = MainPlugin.me.worlds.getSection(name);
            if (ws != null && ws.getLink() != null && !ws.getLink().getOverworld().equals(name)) {
                getSection(player.getName()).getLocation(ws.getLink().getOverworld()).setExp(exp);
            } else {
                _setDouble("exp",exp);
            }
        }

        public void setItems(ItemStack[] items) {
            String name = getLoc().getWorld().getName();
            WorldSection ws = MainPlugin.me.worlds.getSection(name);
            if (ws != null && ws.getLink() != null && !ws.getLink().getOverworld().equals(name)) {
                getSection(player.getName()).getLocation(ws.getLink().getOverworld()).setItems(items);
            } else {
                _setString("items", SerializerItemStack.serialize(items));
                _setCache("items_array", items);
            }
        }

        public void setEnder(ItemStack[] items) {
            String name = getLoc().getWorld().getName();
            WorldSection ws = MainPlugin.me.worlds.getSection(name);
            if (ws != null && ws.getLink() != null && !ws.getLink().getOverworld().equals(name)) {
                getSection(player.getName()).getLocation(ws.getLink().getOverworld()).setEnder(items);
            } else {
                _setString("ender", SerializerItemStack.serialize(items));
                _setCache("ender_array", items);
            }
        }

        public void setHP(double hp) {
            String name = getLoc().getWorld().getName();
            WorldSection ws = MainPlugin.me.worlds.getSection(name);
            if (ws != null && ws.getLink() != null && !ws.getLink().getOverworld().equals(name)) {
                getSection(player.getName()).getLocation(ws.getLink().getOverworld()).setHP(hp);
            } else {
                _setDouble("hp", hp);
            }
        }

        public void setFood(double food) {
            String name = getLoc().getWorld().getName();
            WorldSection ws = MainPlugin.me.worlds.getSection(name);
            if (ws != null && ws.getLink() != null && !ws.getLink().getOverworld().equals(name)) {
                getSection(player.getName()).getLocation(ws.getLink().getOverworld()).setFood(food);
            } else {
                _setDouble("food", food);
            }
        }

        public void setGameMode(int gamemode) {
            _setInt("gm", gamemode);
        }

        public void setSpawnpoint(Location loc) {
            if (loc == null) _setString("spawnpoint","default");
            else _setString("spawnpoint",loc.getBlockX()+","+loc.getBlockY()+","+loc.getBlockZ());

            _setCache("spawnpoint_loc", loc);
        }

        public void setEffects(List<PotionEffect> effects) {
            StringBuilder text = new StringBuilder();
            for (PotionEffect e:effects) {
                text.append(e.getType().getName()).append(",");
                text.append(e.getAmplifier()).append(",");
                text.append(e.getDuration()).append(",");
                text.append(e.isAmbient()).append(",");
                text.append(e.hasIcon()).append(",");
                text.append(e.hasParticles()).append(",").append(";");
            }
            _setString("effects", text.toString());
            _setCache("effects_list", effects);
        }

        public List<PotionEffect> getEffects() {
            List<PotionEffect> effects = _getCache("effects_list");

            if (effects == null) {
                effects = new ArrayList<>();

                String eee = _getString("effects");
                if (!eee.equals("")) {
                    String[] es = eee.split(";");
                    for (String sv : es) {
                        String[] ss = sv.split(",");
                        effects.add(new PotionEffect(
                                PotionEffectType.getByName(ss[0]),
                                Integer.parseInt(ss[2]),
                                Integer.parseInt(ss[1]),
                                ss[3].equals("true"),
                                ss[5].equals("true"),
                                ss[4].equals("true")));
                    }
                }

                _setCache("effects_list", effects);
            }

            return effects;
        }

        public Location getSpawnpoint() {
            Location spawnpoint = _getCache("spawnpoint_loc");

            if (spawnpoint == null) {
                World w = getLoc().getWorld();
                WorldSection ws = MainPlugin.me.worlds.getSection(w.getName());
                if (ws != null && ws.getLink() != null) w = Bukkit.getWorld(ws.getLink().getOverworld());

                String s = _getString("spawnpoint");

                if (s.equals("default")) {
                    WorldInfo ww = MainPlugin.me.worlds.getWorld(w.getName());
                    if (ww == null) {
                        spawnpoint = new Location(w, 0, 100, 0);
                    } else {
                        spawnpoint = ww.toLocation();
                    }
                } else {
                    String[] ss = s.split(",");
                    spawnpoint = new Location(w,
                            Integer.parseInt(ss[0]),
                            Integer.parseInt(ss[1]),
                            Integer.parseInt(ss[2]));
                }

                _setCache("spawnpoint_loc", spawnpoint);
            }

            return spawnpoint;
        }

        public Location getLoc() {
            Location loc = _getCache("loc");

            if (loc == null)
                loc = _setCache("loc", new Location(
                    Bukkit.getWorld(_getString("world")),
                    _getDouble("x"),
                    _getDouble("y"),
                    _getDouble("z"),
                    _getFloat("yaw"),
                    _getFloat("pitch")));

            return loc;
        }

        public float getExp() {
            String name = getLoc().getWorld().getName();
            WorldSection ws = MainPlugin.me.worlds.getSection(name);

            if (ws != null && ws.getLink() != null && !ws.getLink().getOverworld().equals(name))
                return getSection(player.getName()).getLocation(ws.getLink().getOverworld()).getExp();

            return _getFloat("exp");
        }

        public ItemStack[] getItems() {
            String name = getLoc().getWorld().getName();
            WorldSection ws = MainPlugin.me.worlds.getSection(name);

            if (ws != null && ws.getLink() != null && !ws.getLink().getOverworld().equals(name))
                return getSection(player.getName()).getLocation(ws.getLink().getOverworld()).getItems();

            ItemStack[] items = _getCache("items_array");

            if (items == null)
                items = _setCache("items_array",
                        SerializerItemStack.deserialize(
                                _getString("items")));

            return items;
        }

        public ItemStack[] getEnder() {
            String name = getLoc().getWorld().getName();
            WorldSection ws = MainPlugin.me.worlds.getSection(name);

            if (ws != null && ws.getLink() != null && !ws.getLink().getOverworld().equals(name))
                return getSection(player.getName()).getLocation(ws.getLink().getOverworld()).getEnder();

            ItemStack[] ender = _getCache("ender_array");

            if (ender == null)
                ender = _setCache("ender_array",
                        SerializerItemStack.deserialize(
                                _getString("ender")));

            return ender;
        }

        public double getHP() {
            String name = getLoc().getWorld().getName();
            WorldSection ws = MainPlugin.me.worlds.getSection(name);

            if (ws != null && ws.getLink() != null && !ws.getLink().getOverworld().equals(name))
                return getSection(player.getName()).getLocation(ws.getLink().getOverworld()).getHP();

            return _getDouble("hp");
        }

        public double getFood() {
            String name = getLoc().getWorld().getName();
            WorldSection ws = MainPlugin.me.worlds.getSection(name);

            if (ws != null && ws.getLink() != null && !ws.getLink().getOverworld().equals(name))
                return getSection(player.getName()).getLocation(ws.getLink().getOverworld()).getFood();

            return _getDouble("food");
        }

        public int getGameMode() {
            return _getInt("gm");
        }

        @Override
        protected String getTableName() {
            return "last";
        }

        public void setToPlayer(Player p) {
            setToPlayer(p,true);
        }

        public void setToPlayer(Player p,boolean teleport) {
            MainPlugin.me.getLogger().info(getLoc().getWorld().getName()+" to "+p.getName());
            if (teleport) p.teleport(getLoc());
            p.getInventory().clear();
            p.getInventory().setContents(getItems());

            p.getEnderChest().clear();
            p.getEnderChest().setContents(getEnder());

            ExperienceManager.setTotalExperience(p,(int)getExp());
            p.setHealth(getHP());
            p.setFoodLevel((int) getFood());
            p.setGameMode(germode(getGameMode()));
            p.setBedSpawnLocation(getSpawnpoint());
            for (PotionEffect e:p.getActivePotionEffects())
                p.removePotionEffect(e.getType());
            p.addPotionEffects(getEffects());
        }

        public void setFromPlayer(Player p) {
            setFromPlayer(p,null);
        }

        public void setFromPlayer(Player p,Location l) {
            MainPlugin.me.getLogger().info(getLoc().getWorld().getName()+" from "+p.getName());
            setExp(ExperienceManager.getTotalExperience(p));
            setItems(p.getInventory().getContents());
            setFood(p.getFoodLevel());
            setHP((float) p.getHealth());
            if (l == null) setLoc(p.getLocation());
            else setLoc(l);
            setGameMode(sermode(p.getGameMode()));
            setEnder(p.getEnderChest().getContents());
            setEffects(p.getActivePotionEffects().stream().toList());
        }
    }
}
