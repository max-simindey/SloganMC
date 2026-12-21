package ru.themixray.mainplugin.minigames.capybara;

import net.kyori.adventure.text.Component;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.ShulkerBox;
import org.bukkit.block.Sign;
import org.bukkit.block.data.Ageable;
import org.bukkit.block.data.type.*;
import org.bukkit.block.sign.Side;
import org.bukkit.block.sign.SignSide;
import org.bukkit.configuration.MemorySection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.*;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.*;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.hanging.HangingBreakByEntityEvent;
import org.bukkit.event.hanging.HangingPlaceEvent;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.player.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitScheduler;
import org.bukkit.util.Vector;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.flyingtext.HologramManager;
import ru.themixray.mainplugin.listeners.PlayerManager;
import ru.themixray.mainplugin.minigames.abc.Minigame;
import ru.themixray.mainplugin.minigames.abc.Minigames;
import ru.themixray.mainplugin.minigames.abc.Process;
import ru.themixray.mainplugin.scoreboard.ScoreMenu;
import ru.themixray.mainplugin.util.*;
import ru.themixray.mainplugin.util.*;
import ru.themixray.mainplugin.event.WorldTeleportEvent;
import ru.themixray.mainplugin.util.menu.ButtonMenu;

import java.io.File;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.*;

import static ru.themixray.mainplugin.util.Icons.blins;
import static ru.themixray.mainplugin.util.Icons.points;
import static ru.themixray.mainplugin.util.SomeUtil.*;

public class CapybaraMinigame implements Listener, Minigame {
    private JavaPlugin plugin;

    public ConfigReader conf;
    public FileConfiguration file;

    public SQLReader db;
    public World world;
    public World hub;

    public List<CapybaraPlot> plots;
    public List<InfoCapybaraSkin> skins;
    public List<CapybaraTheme> themes;

    public List<String> songs;
    public Map<String,Integer> songs_time;

    public Map<String,Integer> songs_tasks;

    // config
    public Vector spawn_pos;
    public Vector capybara_pos;
    public Map<String,Vector> signs;
    public List<Vector> capybara_upgrades;
    public List<Integer> capybara_upgrades_price;
    public List<GardenFood> garden;
    public Vector fence_gate;
    public List<Vector> fence;

    public Map<Location,Material> broken_blocks;
    public HologramManager.hologram holo_five;
    public HologramManager.hologram holo_four;
    public HologramManager.hologram holo_three;
    public HologramManager.hologram holo_two;
    public HologramManager.hologram holo_one;
    public HologramManager.hologram holo_title;

    public CapybaraMinigame(JavaPlugin plugin) {
        this.plugin = plugin;

        world = Bukkit.getWorld("capybara");
        hub = Bukkit.getWorld("capybara_hub");

        db = MainPlugin.me.database;

        conf = new ConfigReader(plugin, "./", "capybara.yml");
        conf.saveDefaultConfig(); file = conf.getConfig();

        spawn_pos = integersToVector(file.getString("spawn_pos"));
        capybara_pos = integersToVector(file.getString("capybara_pos"));

        signs = new HashMap<>();
        MemorySection ms = (MemorySection) file.get("signs");
        for (Map.Entry<String,Object> e:ms.getValues(true).entrySet())
            signs.put(e.getKey(),integersToVector(((String)e.getValue())));

        fence_gate = integersToVector(file.getString("fence_gate"));
        fence = List.of(doublesToVector(file.getString("fence.min")),
                doublesToVector(file.getString("fence.max")));

        capybara_upgrades = new ArrayList<>();
        for (String s:file.getStringList("capybara.upgrades"))
            capybara_upgrades.add(integersToVector(s));

        capybara_upgrades_price = file.getIntegerList("capybara.prices");

        garden = new ArrayList();
        for (Object o:file.getList("garden"))
            garden.add(new GardenFood(this, (Map) o));

        hub.loadChunk(-1,-1);
        hub.loadChunk(-1,0);
        hub.loadChunk(0,-1);
        hub.loadChunk(0,0);
        new BukkitRunnable() {
            public void run() {
                holo_five = MainPlugin.me.holo.getHologram(UUID.fromString(file.getString("leaders.five")));
                holo_four = MainPlugin.me.holo.getHologram(UUID.fromString(file.getString("leaders.four")));
                holo_three = MainPlugin.me.holo.getHologram(UUID.fromString(file.getString("leaders.three")));
                holo_two = MainPlugin.me.holo.getHologram(UUID.fromString(file.getString("leaders.two")));
                holo_one = MainPlugin.me.holo.getHologram(UUID.fromString(file.getString("leaders.one")));
                holo_title = MainPlugin.me.holo.getHologram(UUID.fromString(file.getString("leaders.title")));
            }
        }.runTaskLater(plugin,20);

        skins = new ArrayList<>();
        skins.add(new InfoCapybaraSkin("default",0,"default_"));
        skins.add(new InfoCapybaraSkin("driver",2,"driver_"));
        skins.add(new InfoCapybaraSkin("farmer",5,"farmer_"));
        skins.add(new InfoCapybaraSkin("creeper",3,"creeper_"));
        skins.add(new InfoCapybaraSkin("geek",4,"geek_"));
        skins.add(new InfoCapybaraSkin("cool",3,"cool_"));
        skins.add(new InfoCapybaraSkin("grumm",1,"grumm_"));
        skins.add(new InfoCapybaraSkin("pirate",5,"pirate_"));
        skins.add(new InfoCapybaraSkin("summer",1,"summer_"));
        skins.add(new InfoCapybaraSkin("rgb",5,"rgb_"));

        themes = new ArrayList<>();
        themes.add(new CapybaraTheme(this, "start",new File(MainPlugin.me.getDataFolder(),"capybara/start_theme.schem"),0));
        themes.add(new CapybaraTheme(this, "default",new File(MainPlugin.me.getDataFolder(),"capybara/default_theme.schem"),0));
        themes.add(new CapybaraTheme(this, "city",new File(MainPlugin.me.getDataFolder(),"capybara/city_theme.schem"),8));
        themes.add(new CapybaraTheme(this, "japan",new File(MainPlugin.me.getDataFolder(),"capybara/japan_theme.schem"),8));
        themes.add(new CapybaraTheme(this, "noob",new File(MainPlugin.me.getDataFolder(),"capybara/noob_theme.schem"),2));
        themes.add(new CapybaraTheme(this, "sand",new File(MainPlugin.me.getDataFolder(),"capybara/sand_theme.schem"),6));
        themes.add(new CapybaraTheme(this, "rgb",new File(MainPlugin.me.getDataFolder(),"capybara/rgb_theme.schem"),4));
        themes.add(new CapybaraTheme(this, "sky",new File(MainPlugin.me.getDataFolder(),"capybara/sky_theme.schem"),2));

        plots = new ArrayList<>();
        try {
            Statement st = db.conn.createStatement();
            ResultSet rs = st.executeQuery("SELECT id FROM capybara");
            while (rs.next()) plots.add(new CapybaraPlot(this, rs.getInt("id")));
            st.closeOnCompletion();
        } catch (SQLException e) {
            e.printStackTrace();
        }

        broken_blocks = new HashMap<>();

        new BukkitRunnable() {
            public void run() {
                setLeaders();
            }
        }.runTaskTimer(plugin,120,120);

        songs = List.of(
            "custom:custom.capybara.capybara",
            "custom:custom.capybara.capybara_phonk",
            "custom:custom.capybara.pull_up",
            "custom:custom.capybara.pull_up_mashup",
            "custom:custom.capybara.pull_up_remix",
            "custom:custom.capybara.trumpet");

        songs_time = new HashMap<>();
        songs_time.put("custom:custom.capybara.capybara",124);
        songs_time.put("custom:custom.capybara.capybara_phonk",69);
        songs_time.put("custom:custom.capybara.pull_up",136);
        songs_time.put("custom:custom.capybara.pull_up_mashup",155);
        songs_time.put("custom:custom.capybara.pull_up_remix",135);
        songs_time.put("custom:custom.capybara.trumpet",83);

        songs_tasks = new HashMap<>();

        new BukkitRunnable() {
            public void run() {
                for (Player p:world.getPlayers()) {
                    CapybaraPlot plot = getPlotFromPlayer(p.getName());
                    if (plot.getDayAlways()) p.setPlayerTime(1000,false);
                    else p.setPlayerTime(world.getTime(),false);
                }
            }
        }.runTaskTimer(plugin,60,60);

        MainPlugin.me.onDisable.add(()->{
            for (Map.Entry<Location,Material> en:broken_blocks.entrySet())
                en.getKey().getBlock().setType(en.getValue());
            for (Entity en:world.getEntitiesByClasses(ArmorStand.class)) {
                HologramManager.hologram h = MainPlugin.me.holo.getHologram(en.getUniqueId());
                if (h != null) h.remove();
            }
        });

        Minigames.registerMinigame(this);

        Bukkit.getServer().getPluginManager().registerEvents(this, plugin);
    }

    @EventHandler
    public void onSpread(BlockSpreadEvent e) {
        Block b = e.getBlock();
        if (b.getWorld().getName().equals(world.getName())) {
            new BukkitRunnable() {
                public void run() {
                    if (b.getType().equals(Material.CAVE_VINES)) {
                        CaveVines cv = ((CaveVines)b.getBlockData());
                        cv.setBerries(true);
                        b.setBlockData(cv);
                    }
                }
            }.runTaskLater(plugin,10);
        }
    }

    @EventHandler
    public void onGrow(BlockGrowEvent e) {
        Block b = e.getBlock();
        if (b.getWorld().getName().equals(world.getName())) {
            new BukkitRunnable() {
                public void run() {
                    if (b.getType().equals(Material.CAVE_VINES)) {
                        CaveVines cv = ((CaveVines)b.getBlockData());
                        cv.setBerries(true);
                        b.setBlockData(cv);
                    }
                }
            }.runTaskLater(plugin,10);
        }
    }

    public void setLeaders() {
        List<CapybaraPlot> plotsorted = new ArrayList<>(plots);
        plotsorted.sort((v1, v2) -> v2.getTokens() - v1.getTokens());
        CapybaraPlot plot;

        holo_title.setText(LegacyColor.DARK_PURPLE + LegacyColor.BOLD +"Список богачей:");

        List<HologramManager.hologram> holos = List.of(holo_one,holo_two,holo_three,holo_four,holo_five);

        for (int i = 0; i < 5; i++) {
            if (plotsorted.size() > i) {
                plot = plotsorted.get(i);
                holos.get(i).setText(LegacyColor.GOLD +LegacyColor.BOLD +(i+1)+". "+LegacyColor.WHITE +plot.getPlayerName()+" "+ LegacyColor.AQUA + LegacyColor.BOLD +plot.getTokens()+points()+" "+ LegacyColor.GREEN +LegacyColor.BOLD +plot.getRebirth()+"х");
            } else {
                holos.get(i).setText(LegacyColor.GOLD +LegacyColor.BOLD +(i+1)+". "+LegacyColor.WHITE +"...");
            }
        }
    }

    public Vector integersToVector(String s) {
        String[] ss = s.split(",");
        return new Vector(
        Integer.parseInt(ss[0]),
        Integer.parseInt(ss[1]),
        Integer.parseInt(ss[2]));
    }

    public Vector doublesToVector(String s) {
        String[] ss = s.split(",");
        return new Vector(
                Double.parseDouble(ss[0]),
                Double.parseDouble(ss[1]),
                Double.parseDouble(ss[2]));
    }

    public CapybaraPlot getPlotFromPos(int[] p) {
        for (CapybaraPlot v:plots) {
            int[] pos = v.getPlotPos();
            if (pos[0] == p[0] &&
                pos[1] == p[1]) {
                return v;
            }
        }
        return null;
    }

    public CapybaraPlot getPlotFromPlayer(String p) {
        for (CapybaraPlot v:plots) {
            if (v.getPlayerName().equals(p)) {
                return v;
            }
        }
        return null;
    }

    public CapybaraPlot getPlotFromLocation(Location l) {
        for (CapybaraPlot v:plots) {
            int[] pos = v.getPlotPos();
            pos[0] = pos[0]*32;
            pos[1] = pos[1]*32;
            if (l.getX() > pos[0] &&
                l.getZ() > pos[1] &&
                l.getX() < pos[0]+32 &&
                l.getZ() < pos[1]+32) {
                return v;
            }
        }
        return null;
    }

    public void teleportToPlot(Player p) {
        CapybaraPlot plot = getPlotFromPlayer(p.getName());
        if (plot == null) plot = createPlot(p.getName());
        teleportToPlot(p,plot);
    }

    public void teleportToPlot(Player p,CapybaraPlot plot) {
        int[] pos = plot.getPlotPos();
        Location l = new Vector(
                pos[0]*32+0.5,0,pos[1]*32+0.5)
                .add(spawn_pos).toLocation(world);
        l.setYaw(-90);

        if (p.getWorld().getName().equals(world.getName())) {
            p.teleport(l);
        } else {
            MainPlugin.me.worlds.teleport(p, world.getName(),l, false);
        }
    }

    public CapybaraPlot createPlot(String p) {
        for (CapybaraPlot v:plots)
            if (v.getPlayerName().equals(p))
                return v;
        try {
            int[] plot_pos = null;

            List<List<Integer>> nvs = new ArrayList<>();
            nvs.add(List.of(1,0));
            nvs.add(List.of(0,1));
            nvs.add(List.of(-1,0));
            nvs.add(List.of(0,-1));

            List<CapybaraPlot> pl1 = new ArrayList<>(plots);
            Collections.shuffle(pl1, new Random());

            for (CapybaraPlot v:pl1) {
                int[] pos = v.getPlotPos();
                Collections.shuffle(nvs, new Random());
                List<List<Integer>> nvsn = new ArrayList<>();
                nvsn.add(List.of(nvs.get(0).get(0)+pos[0],nvs.get(0).get(1)+pos[1]));
                nvsn.add(List.of(nvs.get(1).get(0)+pos[0],nvs.get(1).get(1)+pos[1]));
                nvsn.add(List.of(nvs.get(2).get(0)+pos[0],nvs.get(2).get(1)+pos[1]));
                nvsn.add(List.of(nvs.get(3).get(0)+pos[0],nvs.get(3).get(1)+pos[1]));
                for (List<Integer> li:nvsn) {
                    if (getPlotFromPos(new int[] {li.get(0),li.get(1)}) == null) {
                        plot_pos = new int[]{li.get(0),li.get(1)};
                        break;
                    }
                }
                if (plot_pos != null) break;
            }

            if (plot_pos == null)
                plot_pos = new int[]{0,0};

            String sql = "INSERT INTO capybara (player,plot_pos,rebirth,skin_uuid,tokens,capybara_upgrade," +
                    "garden_upgrade,capybara_skin,capybara_skins,day_always,music,theme,slime_uuid,autosell,themes) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
            PreparedStatement ps = db.conn.prepareStatement(sql, new String[] { "id" });
            ps.setString(1,p);
            ps.setString(2,plot_pos[0]+","+plot_pos[1]);
            ps.setDouble(3,1.0);
            ps.setString(4,"");
            ps.setInt(5,0);
            ps.setInt(6,0);
            ps.setInt(7,0);
            ps.setString(8,"default");
            ps.setString(9,"default");
            ps.setInt(10,0);
            ps.setInt(11,0);
            ps.setString(12,"default");
            ps.setString(13,"");
            ps.setInt(14,0);
            ps.setString(15,"");

            CapybaraPlot plot = null;
            if (ps.executeUpdate() > 0) {
                ResultSet generatedKeys = ps.getGeneratedKeys();
                if (generatedKeys.next()) {
                    int l = generatedKeys.getInt(1);
                    ps.closeOnCompletion();
                    plot = new CapybaraPlot(this, l);
                }
            }
            ps.closeOnCompletion();

            if (plot != null) {
                plots.add(plot);

                getTheme("start").pasteClipboard(plot_pos);

                updateSign(plot);

                return plot;
            }
        } catch (SQLException exc) {
            exc.printStackTrace();
        }
        return null;
    }

    public void updateSign(CapybaraPlot plot) {
        int[] plot_pos = plot.getPlotPos();
        Vector v = signs.get("home_name");
        Block b = world.getBlockAt(plot_pos[0]*32+v.getBlockX(),
                v.getBlockY(),plot_pos[1]*32+v.getBlockZ());

        Sign sign = (Sign) b.getState();
        SignSide side = sign.getSide(Side.FRONT);
        side.setLine(1, "Домик");
        side.setLine(2, plot.getPlayerName());
        side.setColor(DyeColor.ORANGE);
        side.setGlowingText(true);
        sign.update();
    }

    public List<Block> getBlocksBelow(Location l) {
        List<Block> blocksBelow = new ArrayList<>();
        double x = l.getX();
        double z = l.getZ();
        World world = l.getWorld();
        double yBelow = l.getY() - 0.0001;
        Block northEast = new Location(world, x + 0.3, yBelow, z - 0.3).getBlock();
        Block northWest = new Location(world, x - 0.3, yBelow, z - 0.3).getBlock();
        Block southEast = new Location(world, x + 0.3, yBelow, z + 0.3).getBlock();
        Block southWest = new Location(world, x - 0.3, yBelow, z + 0.3).getBlock();
        Block[] blocks = {northEast, northWest, southEast, southWest};
        for (Block block : blocks) {
            if (!blocksBelow.isEmpty()) {
                boolean duplicateExists = false;
                for (int i = 0; i < blocksBelow.size(); i++) {
                    if (blocksBelow.get(i).equals(block)) {
                        duplicateExists = true;
                    }
                }
                if (!duplicateExists) {
                    blocksBelow.add(block);
                }
            } else {
                blocksBelow.add(block);
            }
        }
        return blocksBelow;
    }

    public void genThemesMenu(Player player) {
        ButtonMenu menu = new ButtonMenu("Меню "+ LegacyColor.GRAY +"тем",3,plugin);

        CapybaraPlot plot = getPlotFromPlayer(player.getName());

        ItemStack item = new ItemStack(Material.BARRIER);
        if (plot.getCapybaraThemes().contains("default")) item = SomeUtil.enchantedItem(item);
        menu.add((p) -> {setTheme(p,"default");return true;},
                item,1,1, LegacyColor.GRAY +"Обычная тема",
                LegacyColor.GOLD + LegacyColor.BOLD +getTheme("default").getPrice()+blins(player));

        item = new ItemStack(Material.SAND);
        if (plot.getCapybaraThemes().contains("sand")) item = SomeUtil.enchantedItem(item);
        menu.add((p) -> {setTheme(p,"sand");return true;},
                item,2,1, LegacyColor.YELLOW +"Песчаная тема",
                LegacyColor.GOLD + LegacyColor.BOLD +getTheme("sand").getPrice()+blins(player));

        item = new ItemStack(Material.LIME_CONCRETE);
        if (plot.getCapybaraThemes().contains("rgb")) item = SomeUtil.enchantedItem(item);
        menu.add((p) -> {setTheme(p,"rgb");return true;},
                item,3,1, LegacyColor.RED +"R"+ LegacyColor.GREEN +"G"+ LegacyColor.BLUE +"B"+ LegacyColor.GRAY +" тема",
                LegacyColor.GOLD + LegacyColor.BOLD +getTheme("rgb").getPrice()+blins(player));

        item = new ItemStack(Material.DIRT);
        if (plot.getCapybaraThemes().contains("noob")) item = SomeUtil.enchantedItem(item);
        menu.add((p) -> {setTheme(p,"noob");return true;},
                item,4,1, LegacyColor.DARK_GREEN +"Нубацкая тема",
                LegacyColor.GOLD + LegacyColor.BOLD +getTheme("noob").getPrice()+blins(player));

        item = new ItemStack(Material.PINK_WOOL);
        if (plot.getCapybaraThemes().contains("japan")) item = SomeUtil.enchantedItem(item);
        menu.add((p) -> {setTheme(p,"japan");return true;},
                item,5,1, LegacyColor.LIGHT_PURPLE +"Японская тема",
                LegacyColor.GOLD + LegacyColor.BOLD +getTheme("japan").getPrice()+blins(player));

        item = new ItemStack(Material.BLUE_GLAZED_TERRACOTTA);
        if (plot.getCapybaraThemes().contains("sky")) item = SomeUtil.enchantedItem(item);
        menu.add((p) -> {setTheme(p,"sky");return true;},
                item,6,1, LegacyColor.BLUE +"Скайблок тема",
                LegacyColor.GOLD + LegacyColor.BOLD +getTheme("sky").getPrice()+blins(player));

        item = new ItemStack(Material.GLASS_PANE);
        if (plot.getCapybaraThemes().contains("city")) item = SomeUtil.enchantedItem(item);
        menu.add((p) -> {setTheme(p,"city");return true;},
                item,7,1, LegacyColor.WHITE +"Городская тема",
                LegacyColor.GOLD + LegacyColor.BOLD +getTheme("city").getPrice()+blins(player));

        menu.add((p)->{
            genCapybaraProfileMenu(p);
            return true;
        }, CustomTextures.me.setCustomModel(
                new ItemStack(Material.RED_DYE),"no"),
        8,0, LegacyColor.RED +"Назад");

        menu.open(player);
    }


    public void genSkinsMenu(Player player) {
        ButtonMenu menu = new ButtonMenu("Меню "+ LegacyColor.GRAY +"скинов",4,plugin);

        CapybaraPlot plot = getPlotFromPlayer(player.getName());

        ItemStack item = new ItemStack(Material.BARRIER);
        if (plot.getCapybaraSkins().contains(getSkin("default")))
            item = SomeUtil.enchantedItem(item);
        menu.add((p) -> {
            setSkin(p,getSkin("default"));
            return true;
        },item,2,1, LegacyColor.GRAY +"Обычная капибара",
        LegacyColor.GOLD + LegacyColor.BOLD +getSkin("default").getPrice()+blins(player));

        item = new ItemStack(Material.DIAMOND_HORSE_ARMOR);
        if (plot.getCapybaraSkins().contains(getSkin("driver")))
            item = SomeUtil.enchantedItem(item);
        menu.add((p) -> {
            setSkin(p,getSkin("driver"));
            return true;
        },item,3,1, LegacyColor.AQUA +"Капибара бунтарка",
        LegacyColor.GOLD + LegacyColor.BOLD +getSkin("driver").getPrice()+blins(player));

        item = new ItemStack(Material.WHEAT);
        if (plot.getCapybaraSkins().contains(getSkin("farmer")))
            item = SomeUtil.enchantedItem(item);
        menu.add((p) -> {
            setSkin(p,getSkin("farmer"));
            return true;
        },item,4,1, LegacyColor.YELLOW +"Фермер капибара",
        LegacyColor.GOLD + LegacyColor.BOLD +getSkin("farmer").getPrice()+blins(player));

        item = new ItemStack(Material.CREEPER_HEAD);
        if (plot.getCapybaraSkins().contains(getSkin("creeper")))
            item = SomeUtil.enchantedItem(item);
        menu.add((p) -> {
            setSkin(p,getSkin("creeper"));
            return true;
        },item,5,1, LegacyColor.GREEN +"Крипер капибара",
        LegacyColor.GOLD + LegacyColor.BOLD +getSkin("creeper").getPrice()+blins(player));

        item = new ItemStack(Material.SPYGLASS);
        if (plot.getCapybaraSkins().contains(getSkin("geek")))
            item = SomeUtil.enchantedItem(item);
        menu.add((p) -> {
            setSkin(p,getSkin("geek"));
            return true;
        },item,6,1, LegacyColor.GREEN +"Гик капибара",
        LegacyColor.GOLD + LegacyColor.BOLD +getSkin("geek").getPrice()+blins(player));


        item = new ItemStack(Material.NETHERITE_INGOT);
        if (plot.getCapybaraSkins().contains(getSkin("cool")))
            item = SomeUtil.enchantedItem(item);
        menu.add((p) -> {
            setSkin(p,getSkin("cool"));
            return true;
        },item,2,2, LegacyColor.DARK_GRAY +"Модная капибара",
        LegacyColor.GOLD + LegacyColor.BOLD +getSkin("cool").getPrice()+blins(player));

        item = new ItemStack(Material.LEAD);
        if (plot.getCapybaraSkins().contains(getSkin("grumm")))
            item = SomeUtil.enchantedItem(item);
        menu.add((p) -> {
            setSkin(p,getSkin("grumm"));
            return true;
        },item,3,2, LegacyColor.WHITE +"Перевернутая капибара",
        LegacyColor.GOLD + LegacyColor.BOLD +getSkin("grumm").getPrice()+blins(player));

        item = new ItemStack(Material.GOLDEN_SWORD);
        if (plot.getCapybaraSkins().contains(getSkin("pirate")))
            item = SomeUtil.enchantedItem(item);
        menu.add((p) -> {
            setSkin(p,getSkin("pirate"));
            return true;
        },item,4,2, LegacyColor.GOLD +"Пират капибара",
        LegacyColor.GOLD + LegacyColor.BOLD +getSkin("pirate").getPrice()+blins(player));

        item = new ItemStack(Material.BLAZE_POWDER);
        if (plot.getCapybaraSkins().contains(getSkin("summer")))
            item = SomeUtil.enchantedItem(item);
        menu.add((p) -> {
            setSkin(p,getSkin("summer"));
            return true;
        },item,5,2, LegacyColor.LIGHT_PURPLE +"Летняя капибара",
        LegacyColor.GOLD + LegacyColor.BOLD +getSkin("summer").getPrice()+blins(player));

        item = new ItemStack(Material.ENCHANTED_GOLDEN_APPLE);
        if (plot.getCapybaraSkins().contains(getSkin("rgb")))
            item = SomeUtil.enchantedItem(item);
        menu.add((p) -> {
            setSkin(p,getSkin("rgb"));
            return true;
        },item,6,2, LegacyColor.RED +"R"+ LegacyColor.GREEN +"G"+ LegacyColor.BLUE +"B"+ LegacyColor.GRAY +" капибара",
        LegacyColor.GOLD + LegacyColor.BOLD +getSkin("rgb").getPrice()+blins(player));

        menu.add((p)->{
            genCapybaraProfileMenu(p);
            return true;
        }, CustomTextures.me.setCustomModel(
        new ItemStack(Material.RED_DYE),"no"),
        8,0, LegacyColor.RED +"Назад");

        menu.open(player);
    }

    public void setSkin(Player player,InfoCapybaraSkin skin) {
        CapybaraPlot plot = getPlotFromPlayer(player.getName());
        if (plot != null) {
            if (plot.getCapybaraSkins().contains(skin) || player.hasPermission("mainplugin.benefits")) {
                plot.setCapybaraSkin(skin);
                sendActionBar(player, LegacyColor.GREEN + "Вы установили скин вашей капибаре!");
            } else {
                int p = skin.getPrice();
                PlayerManager.PlayerField f = MainPlugin.me.player.getPlayer(player);
                if (f.getBlins() >= p) {
                    f.minusBlins(p);
                    List<InfoCapybaraSkin> skins = plot.getCapybaraSkins();
                    skins.add(skin);
                    plot.setCapybaraSkins(skins);
                    plot.setCapybaraSkin(skin);
                    sendActionBar(player, LegacyColor.GREEN + "Вы установили скин вашей капибаре!");
                } else {
                    sendActionBar(player, LegacyColor.RED + "Этот скин стоит " + LegacyColor.GOLD + LegacyColor.BOLD + skin.getPrice() + blins(player));

                    MainPlugin.sendBlinsAD(player);
                    MainPlugin.sendSgplusAD(player, "Скины для капибары бесплатны для ");
                }
            }
        }
    }

    public void setTheme(Player player,String theme) {
        CapybaraPlot plot = getPlotFromPlayer(player.getName());
        if (plot != null) {
            if (plot.getCapybaraThemes().contains(theme) || player.hasPermission("mainplugin.benefits")) {
                MainPlugin.me.worlds.teleport(player,hub.getName());

                plot.setCapybaraTheme(theme);
                updateSign(plot);
                
                sendActionBar(player, LegacyColor.GREEN + "Вы установили тему для вашего плота!");
            } else {
                int p = getTheme(theme).getPrice();
                PlayerManager.PlayerField f = MainPlugin.me.player.getPlayer(player);
                if (f.getBlins() >= p) {
                    f.minusBlins(p);

                    plot.setCapybaraTheme(theme);
                    updateSign(plot);

                    List<String> skins = plot.getCapybaraThemes();
                    skins.add(theme);
                    plot.setCapybaraThemes(skins);

                    sendActionBar(player, LegacyColor.GREEN + "Вы установили тему для вашего плота!");
                } else {
                    sendActionBar(player, LegacyColor.RED + "Эта тема стоит " + LegacyColor.GOLD + LegacyColor.BOLD + p + blins(player));

                    MainPlugin.sendBlinsAD(player);
                    MainPlugin.sendSgplusAD(player, "Темы для капибары бесплатны для ");
                }
            }
        }
    }

    @EventHandler
    public void onMove(PlayerMoveEvent e) {
        Player p = e.getPlayer();
        if (e.getTo().getWorld().getName().equals(world.getName())) {
            List<Block> blocks = getBlocksBelow(p.getLocation());
            CapybaraPlot plot = getPlotFromLocation(p.getLocation());
            if (plot != null) {
                for (Block b : blocks) {
                    if (b.getType().equals(Material.RED_SHULKER_BOX)) {
                        if (!p.isSneaking() && plot.getPlayerName().equals(p.getName())) {
                            SomeUtil.sendActionBar(p, LegacyColor.RED + "Для активации нажмите Shift");
                        }
                    }
                }
            }
        } else if (e.getTo().getWorld().getName().equals(hub.getName())) {
            List<Block> blocks = getBlocksBelow(e.getTo());
            for (Block b:blocks) {
                if (!p.isSneaking() && b.getType().equals(Material.PURPLE_SHULKER_BOX)) {
                    SomeUtil.sendActionBar(p, LegacyColor.RED +"Для умножения нажмите Shift");
                }
            }
        }
    }
    
    public void goodSound(Player p) {
        p.playSound(p.getLocation(),Sound.BLOCK_NOTE_BLOCK_BELL,SoundCategory.AMBIENT,1,1);
    }

    public void badSound(Player p) {
        p.playSound(p.getLocation(),Sound.BLOCK_NOTE_BLOCK_DIDGERIDOO,SoundCategory.AMBIENT,1,1);
    }

    @EventHandler
    public void onSneak(PlayerToggleSneakEvent e) {
        Player p = e.getPlayer();
        if (p.getWorld().getName().equals(world.getName())) {
            List<Block> blocks = getBlocksBelow(p.getLocation());
            CapybaraPlot plot = getPlotFromLocation(p.getLocation());
            if (plot != null && plot.getPlayerName().equals(p.getName())) {
                boolean is_up = false;
                if (e.isSneaking()) {
                    for (Block b : blocks) {
                        if (b.getType().equals(Material.RED_SHULKER_BOX)) {
                            is_up = true;

                            int[] pos = plot.getPlotPos();
                            Vector v = b.getLocation().add(-(pos[0] * 32), 0, -(pos[1] * 32)).toVector();

                            if (v.equals(capybara_upgrades.get(0))) {
                                b.setType(Material.LIME_SHULKER_BOX);
                                new Vector(pos[0] * 32, 0, pos[1] * 32).add(capybara_upgrades.get(1))
                                        .toLocation(world).getBlock().setType(Material.RED_SHULKER_BOX);

                                Slime s = world.spawn(capybara_pos.toLocation(world).clone()
                                        .add(pos[0] * 32 + 0.5, 0, pos[1] * 32 + 0.5), Slime.class, (Slime i) -> {
                                    i.setSize(3);
                                    i.setAI(false);
                                    i.setSilent(true);
                                    i.setInvulnerable(true);
                                    i.setInvisible(true);
                                    i.setRemoveWhenFarAway(false);
                                });
                                plot.setSlimeUUID(s.getUniqueId());

                                ArmorStand a = world.spawn(capybara_pos.toLocation(world).clone()
                                                .add(pos[0] * 32 + 0.5, 0.5, pos[1] * 32 + 0.5),
                                        ArmorStand.class, (ArmorStand i) -> {
                                            i.setSilent(true);
                                            i.setInvisible(true);
                                            i.setCollidable(false);
                                            i.setRemoveWhenFarAway(false);
                                            i.setRotation(90,0);
                                        });
                                plot.setSkinUUID(a.getUniqueId());
                                plot.getCapybaraSkin().reloadSkin(a);

                                plot.setCapybaraUpgrade(1);
                                MainPlugin.me.quests.progressQuest(p.getName(),"capybara_upgrade");
                                SomeUtil.sendActionBar(p, LegacyColor.GREEN + "Вы заспавнили капибару!");
                                goodSound(p);
                            } else if (v.equals(capybara_upgrades.get(1))) {
                                if (plot.getTokens() >= capybara_upgrades_price.get(1)) {
                                    plot.minusTokens(capybara_upgrades_price.get(1));
                                    b.setType(Material.LIME_SHULKER_BOX);
                                    new Vector(pos[0] * 32, 0, pos[1] * 32).add(capybara_upgrades.get(2))
                                            .toLocation(world).getBlock().setType(Material.RED_SHULKER_BOX);

                                    ((Slime) Bukkit.getEntity(plot.getSlimeUUID())).setSize(4);
                                    Entity a = Bukkit.getEntity(plot.getSkinUUID());
                                    a.teleport(capybara_pos.toLocation(world).clone()
                                            .add(pos[0] * 32 + 0.5, 0.5, pos[1] * 32 + 0.5));
                                    ((ArmorStand)a).setRotation(90,0);

                                    new BukkitRunnable() {
                                        @Override
                                        public void run() {
                                            plot.setCapybaraUpgrade(2);
                                        }
                                    }.runTaskLater(plugin, 5);

                                    MainPlugin.me.quests.progressQuest(p.getName(),"capybara_upgrade");
                                    SomeUtil.sendActionBar(p, LegacyColor.GREEN + "Вы увеличили капибару!");
                                    goodSound(p);
                                } else {
                                    sendActionBar(p, LegacyColor.RED + "Для апгрейда нужно еще " + (capybara_upgrades_price.get(1) - plot.getTokens()) + " жетонов!");
                                    badSound(p);
                                }
                            } else if (v.equals(capybara_upgrades.get(2))) {
                                if (plot.getTokens() >= capybara_upgrades_price.get(2)) {
                                    plot.minusTokens(capybara_upgrades_price.get(2));
                                    b.setType(Material.LIME_SHULKER_BOX);
                                    new Vector(pos[0] * 32, 0, pos[1] * 32).add(capybara_upgrades.get(3))
                                            .toLocation(world).getBlock().setType(Material.RED_SHULKER_BOX);

                                    Entity a = Bukkit.getEntity(plot.getSkinUUID());
                                    a.teleport(capybara_pos.toLocation(world).clone()
                                            .add(pos[0] * 32 + 0.5, 0.75, pos[1] * 32 + 0.5));
                                    ((ArmorStand)a).setRotation(90,0);

                                    new BukkitRunnable() {
                                        @Override
                                        public void run() {
                                            plot.setCapybaraUpgrade(3);
                                        }
                                    }.runTaskLater(plugin, 5);

                                    MainPlugin.me.quests.progressQuest(p.getName(),"capybara_upgrade");
                                    SomeUtil.sendActionBar(p, LegacyColor.GREEN + "Вы увеличили капибару!");
                                    goodSound(p);
                                } else {
                                    sendActionBar(p, LegacyColor.RED + "Для апгрейда нужно еще " + (capybara_upgrades_price.get(2) - plot.getTokens()) + " жетонов!");
                                    badSound(p);
                                }
                            } else if (v.equals(capybara_upgrades.get(3))) {
                                if (plot.getTokens() >= capybara_upgrades_price.get(3)) {
                                    plot.minusTokens(capybara_upgrades_price.get(3));
                                    b.setType(Material.LIME_SHULKER_BOX);
                                    new Vector(pos[0] * 32, 0, pos[1] * 32).add(capybara_upgrades.get(4))
                                            .toLocation(world).getBlock().setType(Material.RED_SHULKER_BOX);

                                    ((Slime) Bukkit.getEntity(plot.getSlimeUUID())).setSize(5);
                                    Entity a = Bukkit.getEntity(plot.getSkinUUID());
                                    a.teleport(capybara_pos.toLocation(world).clone()
                                            .add(pos[0] * 32 + 0.5, 1, pos[1] * 32 + 0.5));
                                    ((ArmorStand)a).setRotation(90,0);

                                    new BukkitRunnable() {
                                        @Override
                                        public void run() {
                                            plot.setCapybaraUpgrade(4);
                                        }
                                    }.runTaskLater(plugin, 5);

                                    MainPlugin.me.quests.progressQuest(p.getName(),"capybara_upgrade");
                                    SomeUtil.sendActionBar(p, LegacyColor.GREEN + "Вы увеличили капибару!");
                                    goodSound(p);
                                } else {
                                    sendActionBar(p, LegacyColor.RED + "Для апгрейда нужно еще " + (capybara_upgrades_price.get(3) - plot.getTokens()) + " жетонов!");
                                    badSound(p);
                                }
                            } else if (v.equals(capybara_upgrades.get(4))) {
                                if (plot.getTokens() >= capybara_upgrades_price.get(4)) {
                                    plot.minusTokens(capybara_upgrades_price.get(4));
                                    b.setType(Material.LIME_SHULKER_BOX);
                                    new Vector(pos[0] * 32, 0, pos[1] * 32).add(capybara_upgrades.get(5))
                                            .toLocation(world).getBlock().setType(Material.RED_SHULKER_BOX);

                                    Entity a = Bukkit.getEntity(plot.getSkinUUID());
                                    a.teleport(capybara_pos.toLocation(world).clone()
                                            .add(pos[0] * 32 + 0.5, 1.25, pos[1] * 32 + 0.5));
                                    ((ArmorStand)a).setRotation(90,0);

                                    new BukkitRunnable() {
                                        @Override
                                        public void run() {
                                            plot.setCapybaraUpgrade(5);
                                        }
                                    }.runTaskLater(plugin, 5);

                                    MainPlugin.me.quests.progressQuest(p.getName(),"capybara_upgrade");
                                    SomeUtil.sendActionBar(p, LegacyColor.GREEN + "Вы увеличили капибару!");
                                    goodSound(p);
                                } else {
                                    sendActionBar(p, LegacyColor.RED + "Для апгрейда нужно еще " + (capybara_upgrades_price.get(4) - plot.getTokens()) + " жетонов!");
                                    badSound(p);
                                }
                            } else if (v.equals(capybara_upgrades.get(5))) {
                                if (plot.getTokens() >= capybara_upgrades_price.get(5)) {
                                    plot.minusTokens(capybara_upgrades_price.get(5));
                                    b.setType(Material.LIME_SHULKER_BOX);
                                    new Vector(pos[0] * 32, 0, pos[1] * 32).add(capybara_upgrades.get(6))
                                            .toLocation(world).getBlock().setType(Material.RED_SHULKER_BOX);

                                    ((Slime) Bukkit.getEntity(plot.getSlimeUUID())).setSize(6);
                                    Entity a = Bukkit.getEntity(plot.getSkinUUID());
                                    a.teleport(capybara_pos.toLocation(world).clone()
                                            .add(pos[0] * 32 + 0.5, 1.5, pos[1] * 32 + 0.5));
                                    ((ArmorStand)a).setRotation(90,0);

                                    new BukkitRunnable() {
                                        @Override
                                        public void run() {
                                            plot.setCapybaraUpgrade(6);
                                        }
                                    }.runTaskLater(plugin, 5);

                                    MainPlugin.me.quests.progressQuest(p.getName(),"capybara_upgrade");
                                    SomeUtil.sendActionBar(p, LegacyColor.GREEN + "Вы увеличили капибару!");
                                    goodSound(p);
                                } else {
                                    sendActionBar(p, LegacyColor.RED + "Для апгрейда нужно еще " + (capybara_upgrades_price.get(5) - plot.getTokens()) + " жетонов!");
                                    badSound(p);
                                }
                            } else if (v.equals(capybara_upgrades.get(6))) {
                                if (plot.getTokens() >= capybara_upgrades_price.get(6)) {
                                    plot.minusTokens(capybara_upgrades_price.get(6));
                                    b.setType(Material.LIME_SHULKER_BOX);
                                    new Vector(pos[0] * 32, 0, pos[1] * 32).add(capybara_upgrades.get(7))
                                            .toLocation(world).getBlock().setType(Material.RED_SHULKER_BOX);

                                    Entity a = Bukkit.getEntity(plot.getSkinUUID());
                                    a.teleport(capybara_pos.toLocation(world).clone()
                                            .add(pos[0] * 32 + 0.5, 1.75, pos[1] * 32 + 0.5));
                                    ((ArmorStand)a).setRotation(90,0);

                                    new BukkitRunnable() {
                                        @Override
                                        public void run() {
                                            plot.setCapybaraUpgrade(7);
                                        }
                                    }.runTaskLater(plugin, 5);

                                    MainPlugin.me.quests.progressQuest(p.getName(),"capybara_upgrade");
                                    SomeUtil.sendActionBar(p, LegacyColor.GREEN + "Вы увеличили капибару!");
                                    goodSound(p);
                                } else {
                                    sendActionBar(p, LegacyColor.RED + "Для апгрейда нужно еще " + (capybara_upgrades_price.get(6) - plot.getTokens()) + " жетонов!");
                                    badSound(p);
                                }
                            } else if (v.equals(capybara_upgrades.get(7))) {
                                if (plot.getTokens() >= capybara_upgrades_price.get(7)) {
                                    plot.minusTokens(capybara_upgrades_price.get(7));
                                    b.setType(Material.LIME_SHULKER_BOX);

                                    Entity a = Bukkit.getEntity(plot.getSkinUUID());
                                    a.teleport(capybara_pos.toLocation(world).clone()
                                            .add(pos[0] * 32 + 0.5, 2, pos[1] * 32 + 0.5));
                                    ((ArmorStand)a).setRotation(90,0);

                                    new BukkitRunnable() {
                                        @Override
                                        public void run() {
                                            plot.setCapybaraUpgrade(8);
                                        }
                                    }.runTaskLater(plugin, 5);

                                    MainPlugin.me.quests.progressQuest(p.getName(),"capybara_upgrade");
                                    SomeUtil.sendActionBar(p, LegacyColor.GREEN + "Вы увеличили капибару!");
                                    goodSound(p);
                                } else {
                                    sendActionBar(p, LegacyColor.RED + "Для апгрейда нужно еще " + (capybara_upgrades_price.get(7) - plot.getTokens()) + " жетонов!");
                                    badSound(p);
                                }
                            } else {
                                int fi = 0;
                                for (GardenFood f : garden) {
                                    int ui = 0;
                                    for (GardenUpgrade u : f.getUpgrades()) {
                                        if (v.equals(u.getUpgrade())) {
                                            if (plot.getTokens() >= u.getPrice()) {
                                                plot.minusTokens(u.getPrice());
                                                b.setType(Material.LIME_SHULKER_BOX);
                                                for (Vector k : u.getBlocks()) {
                                                    Block g = k.toLocation(world).add(pos[0] * 32, 0,
                                                            pos[1] * 32).getBlock();
                                                    g.setType(f.getBlockType());
                                                    if (g.getType().equals(Material.CAVE_VINES)) {
                                                        CaveVines cv = ((CaveVines) g.getBlockData());
                                                        cv.setBerries(true);
                                                        g.setBlockData(cv);
                                                    }
                                                }
                                                plot.setGardenUpgrade(fi*f.getUpgrades().size()+ui+1);
                                                MainPlugin.me.quests.progressQuest(p.getName(),"capybara_upgrade");
                                                SomeUtil.sendActionBar(p, LegacyColor.GREEN + "Вы улучшили огород!");
                                                goodSound(p);
                                                if (ui + 1 < f.getUpgrades().size()) {
                                                    new Vector(pos[0] * 32, 0, pos[1] * 32)
                                                            .add(f.getUpgrades().get(ui + 1).getUpgrade()).toLocation(world)
                                                            .getBlock().setType(Material.RED_SHULKER_BOX);
                                                } else if (fi + 1 < garden.size()) {
                                                    new Vector(pos[0] * 32, 0, pos[1] * 32)
                                                            .add(garden.get(fi + 1).getUpgrades().get(0).getUpgrade()).toLocation(world)
                                                            .getBlock().setType(Material.RED_SHULKER_BOX);
                                                }
                                            } else {
                                                sendActionBar(p, LegacyColor.RED + "Для апгрейда нужно еще " + (u.getPrice() - plot.getTokens()) + " жетонов!");
                                                badSound(p);
                                            }
                                        }
                                        ui++;
                                    }
                                    fi++;
                                }
                            }

                        }
                    }
                }

                /*if (!is_up) {
                    if (!e.isSneaking()) {
                        Entity s = Bukkit.getEntity(plot.getSlimeUUID());
                        if (s.isGlowing()) s.setGlowing(false);
                    }
                }*/
            }
        } else if (p.getWorld().getName().equals(hub.getName())) {
            if (e.isSneaking()) {
                List<Block> blocks = getBlocksBelow(p.getLocation());
                for (Block b : blocks) {
                    if (b.getType().equals(Material.PURPLE_SHULKER_BOX)) {
                        teleportToPlot(e.getPlayer());
                        CapybaraPlot plot = getPlotFromPlayer(e.getPlayer().getName());
                        plot.setMultiplier(2.0, 60);
                        sendActionBar(e.getPlayer(), LegacyColor.GREEN + "Умножение 2x на 60 секунд!");
                        goodSound(e.getPlayer());
                    }
                }
            }
        }
    }


    @EventHandler
    public void onEditSign(SignChangeEvent e) {
        if (e.getBlock().getWorld().getName().equals(world.getName()))
            e.setCancelled(true);
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent e) {
        if (List.of(world.getName(),hub.getName()).contains(e.getPlayer().getWorld().getName())) {
            if (e.getAction().equals(Action.RIGHT_CLICK_BLOCK)) {
                CapybaraPlot plot = getPlotFromLocation(e.getClickedBlock().getLocation());
                if (plot == null) return;
                if (e.getClickedBlock().getState() instanceof ShulkerBox) {
                    e.setUseInteractedBlock(Event.Result.DENY);
                    e.setCancelled(true);
                } else if (e.getPlayer().getWorld().getName().equals(world.getName()) && plot != null) {
                    if (e.getItem() != null && e.getItem().getType().equals(Material.BONE_MEAL)) {
                        e.setCancelled(true);
                        return;
                    }
                    if (plot.getPlayerName().equals(e.getPlayer().getName())) {
                        if (e.getClickedBlock().getType().equals(Material.DARK_OAK_SIGN)) {
                            e.getClickedBlock().setType(Material.AIR);
                        } else if (e.getClickedBlock().getBlockData() instanceof Bed) {
                            e.setCancelled(true);
                            if (plot.getCapybaraUpgrade() == capybara_upgrades.size() &&
                                    plot.getGardenUpgrade() == 12) {
                                if (plot.getTokens() >= 20240) {
                                    plot.minusTokens(20240);
                                    e.getPlayer().getInventory().clear();
                                    MainPlugin.me.menu.setMenu(e.getPlayer());
                                    Bukkit.getEntity(plot.getSkinUUID()).remove();
                                    Bukkit.getEntity(plot.getSlimeUUID()).remove();
                                    for (Map.Entry<Location, Material> en : new HashMap<>(broken_blocks).entrySet()) {
                                        CapybaraPlot plot1 = getPlotFromLocation(en.getKey());
                                        if (plot1 != null && plot1.getId() == plot.getId())
                                            broken_blocks.remove(en.getKey());
                                    }
                                    plot.setGardenUpgrade(0);
                                    plot.setCapybaraUpgrade(0);
                                    plot.setTokens(0);
                                    plot.setRebirth((Math.round((plot.getRebirth() + 0.25) * 100.0)) / 100.0);
                                    int[] pos = plot.getPlotPos();
                                    for (Vector v : capybara_upgrades)
                                        v.toLocation(world).add(pos[0] * 32, 0, pos[1] * 32).getBlock().setType(Material.LIGHT_GRAY_SHULKER_BOX);
                                    for (GardenFood g : garden) {
                                        for (GardenUpgrade u : g.getUpgrades()) {
                                            u.getUpgrade().toLocation(world).add(pos[0] * 32, 0, pos[1] * 32).getBlock().setType(Material.LIGHT_GRAY_SHULKER_BOX);
                                            for (Vector v:u.getBlocks()) v.toLocation(world).add(pos[0] * 32, 0, pos[1] * 32).getBlock().setType(Material.AIR);
                                        }
                                    }
                                    capybara_upgrades.get(0).toLocation(world).add(pos[0] * 32, 0, pos[1] * 32).getBlock().setType(Material.RED_SHULKER_BOX);
                                    garden.get(0).getUpgrades().get(0).getUpgrade().toLocation(world).add(pos[0] * 32, 0, pos[1] * 32).getBlock().setType(Material.RED_SHULKER_BOX);
                                    MainPlugin.me.quests.progressQuest(e.getPlayer().getName(),"capybara_rebirth");
                                    sendActionBar(e.getPlayer(), LegacyColor.GREEN + "Вы сделали ребитх!");
                                    goodSound(e.getPlayer());
                                } else {
                                    badSound(e.getPlayer());
                                    sendActionBar(e.getPlayer(), LegacyColor.RED + "Для ребитха нужно еще "+(20240-plot.getTokens())+" жетонов!");
                                }
                            } else {
                                badSound(e.getPlayer());
                                sendActionBar(e.getPlayer(), LegacyColor.RED + "Вы должны быть максимально прокачены для ребитха!");
                            }
                        } else if (e.getClickedBlock().getType().equals(Material.BIRCH_FENCE_GATE)) {
                            new BukkitRunnable() {
                                public void run() {
                                    Gate g1 = ((Gate)e.getClickedBlock().getBlockData());
                                    e.getClickedBlock().setType(Material.OAK_FENCE_GATE);
                                    Gate g2 = ((Gate)e.getClickedBlock().getBlockData());
                                    g2.setOpen(g1.isOpen()); g2.setInWall(g1.isInWall());
                                    g2.setFacing(g1.getFacing()); g2.setPowered(g1.isPowered());
                                    e.getClickedBlock().setBlockData(g2);
                                }
                            }.runTaskLater(plugin,5);
                        } else if (e.getClickedBlock().getType().equals(Material.RED_SHULKER_BOX)) {
                            SomeUtil.sendActionBar(e.getPlayer(), LegacyColor.RED +"Для активации нажмите Shift");
                        } else if (e.getClickedBlock().getType().equals(Material.PURPLE_SHULKER_BOX)) {
                            SomeUtil.sendActionBar(e.getPlayer(), LegacyColor.RED +"Для умножения нажмите Shift");
                        }
                    } else if (e.getClickedBlock().getType().equals(Material.OAK_FENCE_GATE) ||
                            e.getClickedBlock().getType().equals(Material.BIRCH_FENCE_GATE) ||
                            e.getClickedBlock().getBlockData() instanceof TrapDoor) {
                        e.setCancelled(true);
                        e.setUseInteractedBlock(Event.Result.DENY);
                    }
                }
            } else if (e.getAction().equals(Action.LEFT_CLICK_BLOCK)) {
                if (e.getClickedBlock().getType().equals(Material.MELON)) {
                    e.getPlayer().breakBlock(e.getClickedBlock());
                } else if (e.getClickedBlock().getType().equals(Material.BAMBOO)) {
                    e.getPlayer().breakBlock(e.getClickedBlock());
                } else if (e.getClickedBlock().getType().equals(Material.PUMPKIN)) {
                    CapybaraPlot plot = getPlotFromLocation(e.getClickedBlock().getLocation());
                    if (plot != null) {
                        Location pl = e.getPlayer().getLocation();
                        int[] plot_pos = plot.getPlotPos();
                        Location fln = fence.get(0).clone().toLocation(world).add(plot_pos[0]*32,0,plot_pos[1]*32);
                        Location flx = fence.get(1).clone().toLocation(world).add(plot_pos[0]*32,0,plot_pos[1]*32);
                        if (pl.getX() >= fln.getX() && pl.getZ() >= fln.getZ() &&
                                pl.getX() <= flx.getX() && pl.getZ() <= flx.getZ()) {
                            e.getClickedBlock().setType(Material.AIR);
                            ItemStack item = new ItemStack(Material.PUMPKIN_PIE, randint(1, 4));
                            ItemMeta meta = item.getItemMeta();
                            meta.displayName(Component.text(LegacyColor.WHITE + "Ломтик тыквы"));
                            item.setItemMeta(meta);
                            new BukkitRunnable() {
                                public void run() {
                                    world.dropItem(e.getClickedBlock().getLocation()
                                            .add(0.5, 0.5, 0.5), item);
                                }
                            }.runTaskLater(plugin, 1);
                            broken_blocks.put(e.getClickedBlock().getLocation(), Material.PUMPKIN);
                            new BukkitRunnable() {
                                public void run() {
                                    broken_blocks.remove(e.getClickedBlock().getLocation());
                                    e.getClickedBlock().setType(Material.PUMPKIN);
                                }
                            }.runTaskLater(plugin, 600);
                        }
                    }
                }
            } else if (e.getAction().equals(Action.PHYSICAL)) {
                if (e.getClickedBlock().getType().equals(Material.FARMLAND)) {
                    e.setCancelled(true);
                    e.setUseInteractedBlock(Event.Result.DENY);
                }
            }
        }
    }

    @EventHandler
    public void onInteractEntity(PlayerInteractAtEntityEvent e) {
        Player p = e.getPlayer();
        if (p.getWorld().getName().equals(world.getName())) {
            if (e.getRightClicked().getType().equals(EntityType.SLIME)) {
                CapybaraPlot plot = getPlotFromLocation(e.getRightClicked().getLocation());
                if (plot != null && plot.getPlayerName().equals(p.getName())) {
                    new BukkitRunnable() {
                        public void run() {
                            if (!plot.isFeeding()) {
                                plot.setFeeding(true);
                                new BukkitRunnable() {
                                    public void run() {
                                        ItemStack item = p.getInventory().getItemInMainHand();
                                        if (item.getType() != Material.AIR) {
                                            int i = 0;
                                            for (GardenFood f : garden) {
                                                if (f.getItemType().equals(item.getType()))
                                                    if (plot.getGardenUpgrade() > i)
                                                        eat(item,f.getCost());
                                                i += f.getUpgrades().size();
                                            }
                                            if (Material.WHEAT_SEEDS.equals(item.getType())) eat(item,1);
                                        }
                                        plot.setFeeding(false);
                                    }
                                    public void eat(ItemStack item,int cost) {
                                        if (plot.getAutosell()) {
                                            plot.plusTokens((int) (cost * item.getAmount() * plot.getRebirth() * plot.getMultiplier()));
                                            p.getInventory().setItemInMainHand(new ItemStack(Material.AIR));
                                        } else {
                                            item.setAmount(item.getAmount() - 1);
                                            p.getInventory().setItemInMainHand(item);
                                            plot.plusTokens((int) (cost * plot.getRebirth() * plot.getMultiplier()));
                                        }

                                        Entity en = e.getRightClicked();
                                        en.getWorld().playSound(en.getLocation().add(0,en.getBoundingBox().getHeight()/2,0),
                                                Sound.ENTITY_STRIDER_EAT,SoundCategory.AMBIENT, 1f, 1f+(plot.getCapybaraUpgrade()/8f*0.9f));
                                        en.getWorld().spawnParticle(Particle.HAPPY_VILLAGER,
                                                en.getLocation().add(0,en.getBoundingBox().getHeight()/2,0),2*plot.getCapybaraUpgrade());
                                    }
                                }.runTaskLater(plugin, (8 - plot.getCapybaraUpgrade()) * 2);
                            }
                        }
                    }.runTaskLater(plugin,1);
                }
            }
        }
    }

    @EventHandler
    public void onFood(FoodLevelChangeEvent e) {
        if (e.getEntity().getWorld().getName().equals(world.getName())) e.setCancelled(true);
    }

    @EventHandler
    public void onDamage(EntityDamageEvent e) {
        if (e.getEntity().getWorld().getName().equals(world.getName()))
            if (!e.getCause().equals(EntityDamageEvent.DamageCause.VOID)) e.setCancelled(true);
    }

    @EventHandler
    public void onBreak(BlockBreakEvent e) {
        if (e.getPlayer().getWorld().getName().equals(world.getName())) {
            Block b = e.getBlock();
            Material m = b.getType();
            CapybaraPlot plot = getPlotFromLocation(e.getPlayer().getLocation());
            if (plot == null) {
                e.setCancelled(true);
                return;
            }
            Location pl = e.getPlayer().getLocation();
            int[] plot_pos = plot.getPlotPos();
            Location fln = fence.get(0).clone().toLocation(world).add(plot_pos[0]*32,0,plot_pos[1]*32);
            Location flx = fence.get(1).clone().toLocation(world).add(plot_pos[0]*32,0,plot_pos[1]*32);
            if (pl.getX() >= fln.getX() && pl.getZ() >= fln.getZ() &&
                pl.getX() <= flx.getX() && pl.getZ() <= flx.getZ()) {
                if (b.getType().equals(Material.BAMBOO)) {
                    broken_blocks.put(e.getBlock().getLocation(), Material.BAMBOO);
                    new BukkitRunnable() {
                        public void run() {
                            broken_blocks.remove(b.getLocation());
                            if (!b.getLocation().clone().add(0, -1, 0).getBlock().getType().isAir())
                                b.setType(Material.BAMBOO);
                        }
                    }.runTaskLater(plugin, 600);
                } else if (b.getType().equals(Material.SUGAR_CANE)) {
                    broken_blocks.put(e.getBlock().getLocation(), Material.SUGAR_CANE);
                    new BukkitRunnable() {
                        public void run() {
                            broken_blocks.remove(b.getLocation());
                            if (!b.getLocation().clone().add(0, -1, 0).getBlock().getType().isAir())
                                b.setType(Material.SUGAR_CANE);
                        }
                    }.runTaskLater(plugin, 600);
                } else if (b.getType().equals(Material.CAVE_VINES_PLANT) || b.getType().equals(Material.CAVE_VINES)) {
                    for (GardenFood f : garden) {
                        if (List.of(Material.CAVE_VINES_PLANT, Material.CAVE_VINES).contains(f.getBlockType())) {
                            for (GardenUpgrade u : f.getUpgrades()) {
                                for (Vector v : u.getBlocks()) {
                                    Location l = v.clone().add(new Vector(plot_pos[0] * 32, 0, plot_pos[1] * 32)).toLocation(world);
                                    if (l.getBlockX() == b.getLocation().getBlockX() && l.getBlockZ() == b.getLocation().getBlockZ()) {
                                        broken_blocks.put(l, Material.CAVE_VINES_PLANT);
                                        new BukkitRunnable() {
                                            public void run() {
                                                broken_blocks.remove(l);
                                                if (!b.getLocation().clone().add(0, 1, 0).getBlock().getType().isAir()) {
                                                    b.setType(Material.CAVE_VINES);
                                                    if (b.getType().equals(Material.CAVE_VINES)) {
                                                        CaveVines cv = ((CaveVines) b.getBlockData());
                                                        cv.setBerries(true);
                                                        b.setBlockData(cv);
                                                    }
                                                }
                                            }
                                        }.runTaskLater(plugin, 600);
                                    }
                                }
                            }
                        }
                    }
                } else if (b.getType().equals(Material.MELON)) {
                    int garden = plot.getGardenUpgrade();
                    broken_blocks.put(e.getBlock().getLocation(), Material.MELON);
                    new BukkitRunnable() {
                        public void run() {
                            if (garden > plot.getGardenUpgrade())
                                return;
                            broken_blocks.remove(b.getLocation());
                            b.setType(Material.MELON);
                        }
                    }.runTaskLater(plugin, 600);
                } else if (b.getType().equals(Material.PUMPKIN)) {
                    broken_blocks.put(b.getLocation(), Material.PUMPKIN);
                    new BukkitRunnable() {
                        public void run() {
                            broken_blocks.remove(b.getLocation());
                            b.setType(Material.PUMPKIN);
                        }
                    }.runTaskLater(plugin, 600);
                } else if (b.getType().equals(Material.BAMBOO)) {
                    broken_blocks.put(b.getLocation(), Material.BAMBOO);
                    new BukkitRunnable() {
                        public void run() {
                            broken_blocks.remove(b.getLocation());
                            if (!b.getLocation().clone().add(0, -1, 0).getBlock().getType().isAir())
                                b.setType(Material.BAMBOO);
                        }
                    }.runTaskLater(plugin, 600);
                } else if (b.getBlockData() instanceof Ageable) {
                    Ageable a = (Ageable) b.getBlockData();
                    if (a.getAge() != a.getMaximumAge()) {
                        e.setCancelled(true);
                    } else {
                        broken_blocks.put(e.getBlock().getLocation(), m);
                        new BukkitRunnable() {
                            public void run() {
                                if (broken_blocks.containsKey(e.getBlock().getLocation())) {
                                    broken_blocks.remove(e.getBlock().getLocation());
                                    e.getBlock().setType(m);
                                }
                            }
                        }.runTaskLater(plugin, 20);
                    }
                } else {
                    e.setCancelled(true);
                }
            } else {
                e.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onPlace(BlockPlaceEvent e) {
        if (e.getPlayer().getWorld().getName().equals(world.getName()) && !e.getPlayer().isOp()) e.setCancelled(true);
    }

    @EventHandler
    public void onPlace(BlockCanBuildEvent e) {
        if (e.getPlayer().getWorld().getName().equals(world.getName()) && !e.getPlayer().isOp()) e.setBuildable(false);
    }

    @EventHandler
    public void onDamage(EntityDamageByEntityEvent e) {
        if (e.getDamager() instanceof Player) {
            Player p = (Player) e.getDamager();
            if (p.getWorld().getName().equals(world.getName())) e.setCancelled(true);
        }
    }

    @EventHandler
    public void onPourBucket(PlayerBucketEmptyEvent e) {
        if (e.getPlayer().getWorld().getName().equals(world.getName())) e.setCancelled(true);
    }

    @EventHandler
    public void onFillBucket(PlayerBucketFillEvent e) {
        if (e.getPlayer().getWorld().getName().equals(world.getName())) e.setCancelled(true);
    }

    @EventHandler
    public void onArmorStand(PlayerArmorStandManipulateEvent e) {
        if (e.getPlayer().getWorld().getName().equals(world.getName())) e.setCancelled(true);
    }

    @EventHandler
    public void onLecternBookTake(PlayerTakeLecternBookEvent e) {
        if (e.getPlayer().getWorld().getName().equals(world.getName())) e.setCancelled(true);
    }

    @EventHandler
    public void onBreakHanging(HangingBreakByEntityEvent e) {
        Entity en = e.getRemover();
        if (en instanceof Player) {
            Player p = (Player) en;
            if (p.getWorld().getName().equals(world.getName())) e.setCancelled(true);
        }
    }

    @EventHandler
    public void onPlaceHanging(HangingPlaceEvent e) {
        if (e.getPlayer().getWorld().getName().equals(world.getName())) e.setCancelled(true);
    }

    @EventHandler
    public void onWorldTP(WorldTeleportEvent e) {
        if (e.getTo() != null && e.getTo().getWorldName().equals(world.getName())) {
            e.getPlayer().setGameMode(GameMode.SURVIVAL);
            CapybaraPlot plot = getPlotFromPlayer(e.getPlayer().getName());
            if (plot == null) {
                plot = createPlot(e.getPlayer().getName());
                teleportToPlot(e.getPlayer());
            }
            spawnHolos(plot.getPlotPos());
            if (plot.getMusic())
                playMusic(e.getPlayer());
        } else if (e.getFrom() != null && e.getFrom().getWorldName().equals(world.getName())) {
            stopMusic(e.getPlayer());
            CapybaraPlot plot = getPlotFromPlayer(e.getPlayer().getName());
            if (plot != null) {
                int[] plot_pos = plot.getPlotPos();
                closeGate(plot_pos);
                deleteHolos(plot_pos);

                Location fln = fence.get(0).clone().toLocation(world).add(plot_pos[0]*32,0,plot_pos[1]*32);
                Location flx = fence.get(1).clone().toLocation(world).add(plot_pos[0]*32,0,plot_pos[1]*32);
                for (Player p:world.getPlayers()) {
                    Location pl = p.getLocation();
                    if (pl.getX() >= fln.getX() && pl.getZ() >= fln.getZ() &&
                            pl.getX() <= flx.getX() && pl.getZ() <= flx.getZ()) {
                        teleportToPlot(p,plot);
                    }
                }
            }
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        if (e.getPlayer().getWorld().getName().equals(world.getName())) {
            stopMusic(e.getPlayer());
            CapybaraPlot plot = getPlotFromPlayer(e.getPlayer().getName());
            if (plot != null) {
                int[] plot_pos = plot.getPlotPos();
                closeGate(plot_pos);
                deleteHolos(plot_pos);

                Location fln = fence.get(0).clone().toLocation(world).add(plot_pos[0]*32,0,plot_pos[1]*32);
                Location flx = fence.get(1).clone().toLocation(world).add(plot_pos[0]*32,0,plot_pos[1]*32);
                for (Player p:world.getPlayers()) {
                    Location pl = p.getLocation();
                    if (pl.getX() >= fln.getX() && pl.getZ() >= fln.getZ() &&
                            pl.getX() <= flx.getX() && pl.getZ() <= flx.getZ()) {
                        teleportToPlot(p,plot);
                    }
                }
            }
        }
    }

    @EventHandler
    public void onLeaf(LeavesDecayEvent e) {
        if (e.getBlock().getWorld().getName().equals(world.getName())) e.setCancelled(true);
    }

    public void closeGate(int[] plot_pos) {
        Location l = fence_gate.clone().toLocation(world)
                .add(plot_pos[0]*32,0,plot_pos[1]*32);
        Block b = l.getBlock();
        Gate g = (Gate) b.getBlockData();
        g.setOpen(false);
        g.setPowered(false);
        b.setBlockData(g);
    }

    public void spawnHolos(int[] plot_pos) {
        for (int i = 0; i < capybara_upgrades.size(); i++) {
            Location l = capybara_upgrades.get(i).toLocation(world);
            MainPlugin.me.holo.createHologram(l.clone().add(plot_pos[0]*32+0.5,1.5,plot_pos[1]*32+0.5), LegacyColor.GRAY +"Размер "+(i+1));
            MainPlugin.me.holo.createHologram(l.clone().add(plot_pos[0]*32+0.5,1.2,plot_pos[1]*32+0.5), LegacyColor.BLUE +capybara_upgrades_price.get(i)+" жетонов");
        }

        int i = 0;
        for (GardenFood f:garden) {
            for (GardenUpgrade u:f.getUpgrades()) {
                Location l = u.getUpgrade().toLocation(world);
                MainPlugin.me.holo.createHologram(l.clone().add(plot_pos[0]*32+0.5,1.5,plot_pos[1]*32+0.5), LegacyColor.GRAY +"Уровень "+(i+1));
                MainPlugin.me.holo.createHologram(l.clone().add(plot_pos[0]*32+0.5,1.2,plot_pos[1]*32+0.5), LegacyColor.BLUE + u.getPrice() +" жетонов");
                i++;
            }
        }
    }

    public void deleteHolos(int[] pos) {
        new BukkitRunnable() {
            public void run() {
                if (!isChunksLoaded(pos)) {
                    this.runTaskLater(plugin, 5);
                    return;
                }
                for (Chunk c:getChunks(pos))
                    for (Entity en:c.getEntities())
                        if (en.getType().equals(EntityType.ARMOR_STAND))
                            if (en.isCustomNameVisible())
                                MainPlugin.me.holo.getHologram(en.getUniqueId()).remove();
            }
        }.runTaskLater(plugin,5);
    }

    public void playMusic(Player p) {
        CapybaraPlot plot = getPlotFromPlayer(p.getName());
        BukkitScheduler scheduler = Bukkit.getScheduler();
        songs_tasks.put(p.getName(),
        scheduler.scheduleSyncDelayedTask(
        plugin, new Runnable() {
            @Override
            public void run() {
                if (!p.getWorld().getName().equals(world.getName()) || !plot.getMusic()) return;
                int[] pos = plot.getPlotPos();
                Location l = new Location(world,pos[0]*32+16,5,pos[1]*32+16);
                String song = songs.get(randint(0,songs.size()-1));
                p.playSound(l,song,SoundCategory.RECORDS,1,1);
                songs_tasks.put(p.getName(),scheduler.scheduleSyncDelayedTask(plugin,this,(songs_time.get(song)+1)*20L));
            }
        }, 20L));
    }

    public void stopMusic(Player p) {
        p.stopAllSounds();
        if (songs_tasks.containsKey(p.getName())) {
            BukkitScheduler scheduler = Bukkit.getScheduler();
            scheduler.cancelTask(songs_tasks.get(p.getName()));
        }
    }

    public void loadChunks(int[] pos) {
        for (Chunk c:getChunks(pos)) c.load();
    }

    public boolean isChunksLoaded(int[] pos) {
        boolean b = true;
        for (Chunk c:getChunks(pos))
            b = c.isLoaded() && c.isEntitiesLoaded();
        return b;
    }

    public boolean hasEntityByUniqueId(UUID uniqueId,int[] pos) {
        for (Chunk c:getChunks(pos))
            for (Entity entity : c.getEntities())
                if (entity.getUniqueId().equals(uniqueId))
                    return true;
        return false;
    }

    public List<Chunk> getChunks(int[] pos) {
        return List.of(
            world.getChunkAt(pos[0]*2,pos[1]*2),
            world.getChunkAt(pos[0]*2+1,pos[1]*2),
            world.getChunkAt(pos[0]*2,pos[1]*2+1),
            world.getChunkAt(pos[0]*2+1,pos[1]*2+1));
    }

    public InfoCapybaraSkin getSkin(String name) {
        for (InfoCapybaraSkin s:skins)
            if (s.getName().equals(name))
                return s;
        return null;
    }

    public CapybaraTheme getTheme(String name) {
        for (CapybaraTheme t:themes) {
            if (t.getName().equals(name)) {
                return t;
            }
        }
        return null;
    }

    @Override
    public String getName() {
        return "capybara";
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
        if (Minigames.inMinigame(player)) return false;

        MainPlugin.me.capybara.teleportToPlot(player);
        return true;
    }

    @Override
    public boolean joinToFriend(Player player, Player friend) {
        if (Minigames.inMinigame(player)) return false;

        if (!friend.getWorld().equals(world)) return false;
        MainPlugin.me.capybara.teleportToPlot(player);
        return true;
    }

    @Override
    public boolean quitToHub(Player player) {
        MainPlugin.me.worlds.teleport(player,hub.getName());
        return true;
    }

    @Override
    public boolean hasPlayer(Player player) {
        return player.getWorld().equals(world);
    }

    @Override
    public ScoreMenu updateScoreboard(Player p, ScoreMenu scoreboard) {
        scoreboard.set(LegacyColor.GRAY + "Капибара");
        scoreboard.set("");
        scoreboard.set(LegacyColor.DARK_AQUA + "Жетоны: " + LegacyColor.AQUA + MainPlugin.me.capybara.getPlotFromPlayer(p.getName()).getTokens()+points(p));
        scoreboard.set(LegacyColor.DARK_PURPLE + "Умножение: " + LegacyColor.LIGHT_PURPLE + MainPlugin.me.capybara.getPlotFromPlayer(p.getName()).getMultiplier()+"х");
        scoreboard.set(LegacyColor.DARK_GREEN + "Ребитх: " + LegacyColor.GREEN + MainPlugin.me.capybara.getPlotFromPlayer(p.getName()).getRebirth()+"х");
        scoreboard.set("");
        scoreboard.set(LegacyColor.GRAY + "Выйти в хаб: /hub");
        return scoreboard;
    }

    @Override
    public void sendMenu(Player player) {
        ButtonMenu menu = new ButtonMenu("Меню "+ LegacyColor.GRAY +"капибары",3,plugin);

        menu.add((p) -> {
                    MainPlugin.me.capybara.teleportToPlot(p);
                    return true;
                },new ItemStack(Material.BEE_NEST),1,1,
                LegacyColor.YELLOW +"Домой",
                LegacyColor.GOLD +"Телепорт на ваш плот");

        menu.add((p) -> {
                    genCapybaraTeleportMenu(p);
                    return true;
                },new ItemStack(Material.BEEHIVE),2,1,
                LegacyColor.YELLOW +"В гости",
                LegacyColor.GOLD +"Телепорт на чужие плоты");

        menu.add((p) -> {
                    MainPlugin.me.worlds.teleport(p,"capybara_hub");
                    return true;
                },new ItemStack(Material.NETHER_STAR),4,1,
                LegacyColor.YELLOW +"Хаб", LegacyColor.GOLD +"Телепортироваться в хаб");

        menu.add((p) -> {
                    genCapybaraProfileMenu(p);
                    return true;
                },new ItemStack(Material.AXOLOTL_BUCKET),6,1,
                LegacyColor.LIGHT_PURPLE +"Профиль",
                LegacyColor.DARK_PURPLE +"Оформление плота");

        menu.add((p) -> true, CustomTextures.me.setCustomModel(
                        new ItemStack(Material.RED_DYE),"no"),
                8,0, LegacyColor.RED +"Выйти из меню");

        menu.add((p) -> {
                    genCapybaraSettingMenu(p);
                    return true;
                },new ItemStack(Material.FIREWORK_STAR),0,2,
                LegacyColor.GRAY +"Настройки",
                LegacyColor.DARK_GRAY +"Время и музыка");

        menu.open(player);
    }

    public void genCapybaraProfileMenu(Player player) {
        ButtonMenu menu = new ButtonMenu("Меню " + LegacyColor.GRAY + "профиля", 3, plugin);

        menu.add((p) -> {
                    MainPlugin.me.capybara.genSkinsMenu(p);
                    return true;
                }, new ItemStack(Material.AXOLOTL_SPAWN_EGG), 1, 1,
                LegacyColor.LIGHT_PURPLE + "Скины для капибары", LegacyColor.DARK_PURPLE + "Имбовые скины для капибары");


        menu.add((p) -> {
                    MainPlugin.me.capybara.genThemesMenu(p);
                    return true;
                },new ItemStack(Material.WATER_BUCKET), 2, 1,
                LegacyColor.AQUA + "Темы для плота", LegacyColor.BLUE +"Прикольные темы для плота капибары");


        CapybaraPlot plot = MainPlugin.me.
                capybara.getPlotFromPlayer(player.getName());

        PlayerManager.PlayerField f = MainPlugin.me.player.getPlayer(player);

        if (plot.getAutosell()) {
            menu.add((p) -> false, CustomTextures.me.setCustomModel(new ItemStack(Material.LIME_DYE),"enable"), 4, 1,
                    LegacyColor.GREEN + "Авто-продажа включена",
                    LegacyColor.GOLD + LegacyColor.BOLD +"32"+blins(player),
                    LegacyColor.DARK_GREEN + "Капибара ест сразу по стаку");
        } else {
            menu.add((p) -> {
                        if (f.getBlins() >= 32) {
                            sendActionBar(player, LegacyColor.GREEN + "Вы включили авто-продажу!");
                            f.minusBlins(32);
                            plot.setAutosell(true);
                            MainPlugin.me.capybara.playMusic(p);
                            genCapybaraProfileMenu(p);
                        } else {
                            MainPlugin.sendBlinsAD(p);
                        }
                        return true;
                    }, CustomTextures.me.setCustomModel(new ItemStack(Material.RED_DYE),"disable"),4,1,
                    LegacyColor.RED + "Авто-продажа выключена",
                    LegacyColor.GOLD + LegacyColor.BOLD +"32"+blins(player),
                    LegacyColor.DARK_RED + "Капибара ест сразу по стаку");
        }

        menu.add((p) -> {
                    MainPlugin.me.menu.genDonateMenu(p,()->genCapybaraProfileMenu(p));
                    return true;
                },enchantedItem(new ItemStack(Material.GOLD_BLOCK)),6,1,
                LegacyColor.YELLOW +"Экономика и донат", LegacyColor.GOLD +"Монеты, блины и привилегии");

        menu.add((p)->{
                    sendMenu(p);
                    return true;
                }, CustomTextures.me.setCustomModel(new ItemStack(Material.RED_DYE),"no"),
                8,0, LegacyColor.RED +"Назад");

        menu.open(player);
    }

    public void genCapybaraSettingMenu(Player player) {
        ButtonMenu menu = new ButtonMenu("Меню " + LegacyColor.GRAY + "настроек", 3, plugin);

        CapybaraPlot plot = MainPlugin.me.
                capybara.getPlotFromPlayer(player.getName());

        if (plot.getDayAlways()) {
            menu.add((p) -> {
                        plot.setDayAlways(false);
                        genCapybaraSettingMenu(p);
                        return true;
                    }, new ItemStack(Material.WHITE_GLAZED_TERRACOTTA), 3, 1,
                    LegacyColor.GREEN + "Всегда день");
        } else {
            menu.add((p) -> {
                        plot.setDayAlways(true);
                        genCapybaraSettingMenu(p);
                        return true;
                    }, new ItemStack(Material.GLOWSTONE), 3, 1,
                    LegacyColor.RED + "Смена дня и ночи");
        }

        if (plot.getMusic()) {
            menu.add((p) -> {
                        plot.setMusic(false);
                        MainPlugin.me.capybara.stopMusic(p);
                        genCapybaraSettingMenu(p);
                        return true;
                    }, CustomTextures.me.setCustomModel(new ItemStack(Material.LIME_DYE),"yes_sound"), 5, 1,
                    LegacyColor.GREEN + "Музыка включена");
        } else {
            menu.add((p) -> {
                        plot.setMusic(true);
                        MainPlugin.me.capybara.playMusic(p);
                        genCapybaraSettingMenu(p);
                        return true;
                    }, CustomTextures.me.setCustomModel(new ItemStack(Material.RED_DYE),"no_sound"),5,1,
                    LegacyColor.RED +"Музыка выключена");
        }

        menu.add((p)->{
                    sendMenu(p);
                    return true;
                }, CustomTextures.me.setCustomModel(new ItemStack(Material.RED_DYE),"no"),
                8,0, LegacyColor.RED +"Назад");

        menu.open(player);
    }

    public void genCapybaraTeleportMenu(Player player) {
        ButtonMenu menu = new ButtonMenu("Меню "+ LegacyColor.GRAY +"соседей",6,plugin);

        menu.add((p) -> false,new ItemStack(Material.PAPER),0,0,
                LegacyColor.WHITE +"Нет игрока?", LegacyColor.GRAY +"/plot tp <ник>");

        menu.add((p) -> false,new ItemStack(Material.GRAY_STAINED_GLASS_PANE),1,0, LegacyColor.GRAY +"Пусто");
        menu.add((p) -> false,new ItemStack(Material.GRAY_STAINED_GLASS_PANE),2,0, LegacyColor.GRAY +"Пусто");
        menu.add((p) -> false,new ItemStack(Material.GRAY_STAINED_GLASS_PANE),3,0, LegacyColor.GRAY +"Пусто");
        menu.add((p) -> false,new ItemStack(Material.GRAY_STAINED_GLASS_PANE),4,0, LegacyColor.GRAY +"Пусто");
        menu.add((p) -> false,new ItemStack(Material.GRAY_STAINED_GLASS_PANE),5,0, LegacyColor.GRAY +"Пусто");
        menu.add((p) -> false,new ItemStack(Material.GRAY_STAINED_GLASS_PANE),6,0, LegacyColor.GRAY +"Пусто");
        menu.add((p) -> false,new ItemStack(Material.GRAY_STAINED_GLASS_PANE),7,0, LegacyColor.GRAY +"Пусто");

        menu.add((p)->{
                    sendMenu(p);
                    return true;
                }, CustomTextures.me.setCustomModel(
                        new ItemStack(Material.RED_DYE),"no"),
                8,0, LegacyColor.RED +"Назад");

        int i = 0;
        for (Player to: MainPlugin.me.capybara.world.getPlayers()) {
            ItemStack skull = new ItemStack(Material.PLAYER_HEAD);
            SkullMeta skullmeta = (SkullMeta) skull.getItemMeta();
            skullmeta.setOwningPlayer(to);
            skull.setItemMeta(skullmeta);
            menu.add(new ButtonMenu.onClick() {
                         public boolean run(Player p) {
                             return false;
                         }
                         public boolean run(Player p, ButtonMenu.button b, ClickType ct) {
                             String n = b.item.getItemMeta().getDisplayName().substring(2);
                             p.performCommand("plot tp "+n);
                             return false;
                         }
                     }, skull, i / 5, 1 + i - (i / 5) * 5,
                    LegacyColor.GREEN + to.getName(),
                    LegacyColor.DARK_GREEN + "Телепортироваться");
            i++;
        }

        menu.open(player);
    }

    @Override
    public int getMaxProcessOnline() {
        return world.getPlayerCount();
    }

    @Override
    public int getTotalOnline() {
        return world.getPlayerCount() + hub.getPlayerCount();
    }
}
