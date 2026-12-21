package ru.themixray.mainplugin.minigames.skypvp;


import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import org.bukkit.*;
import org.bukkit.block.data.type.TrapDoor;
import org.bukkit.configuration.MemorySection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.hanging.HangingBreakByEntityEvent;
import org.bukkit.event.hanging.HangingBreakEvent;
import org.bukkit.event.hanging.HangingPlaceEvent;
import org.bukkit.event.player.*;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.listeners.PlayerManager;
import ru.themixray.mainplugin.minigames.abc.Minigame;
import ru.themixray.mainplugin.minigames.abc.Minigames;
import ru.themixray.mainplugin.minigames.abc.Process;
import ru.themixray.mainplugin.scoreboard.ScoreMenu;
import ru.themixray.mainplugin.util.*;
import ru.themixray.mainplugin.util.*;
import ru.themixray.mainplugin.util.menu.ButtonMenu;
import ru.themixray.mainplugin.event.WorldPreTeleportEvent;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;

import static org.bukkit.Bukkit.getPlayer;
import static ru.themixray.mainplugin.util.Icons.blins;
import static ru.themixray.mainplugin.util.Icons.points;
import static ru.themixray.mainplugin.util.SomeUtil.enchantedItem;
import static ru.themixray.mainplugin.util.SomeUtil.reduceItemStack;

public class SkypvpMinigame implements Listener, Minigame {
    private JavaPlugin plugin;

    public ConfigReader conf;
    public FileConfiguration file;
    private SQLReader db;

    public World world;
    public List<List<Integer>> spawn;
    public List<SkypvpDrop> items;

    public KitManager kits_manager;

    public List<SkypvpPlayer> players;

    public SkypvpMinigame(JavaPlugin plugin) {
        this.plugin = plugin;

        db = MainPlugin.me.database;

        conf = new ConfigReader(plugin, "./", "skypvp.yml");
        conf.saveDefaultConfig();
        file = conf.getConfig();

        Minigames.registerMinigame(this);

        world = Bukkit.getWorld("skypvp");

        spawn = new ArrayList<>();
        String[] ss = file.getString("spawn.first_point").split(",");
        List<Integer> fp = List.of(Integer.parseInt(ss[0]),Integer.parseInt(ss[1]));
        ss = file.getString("spawn.second_point").split(",");
        List<Integer> sp = List.of(Integer.parseInt(ss[0]),Integer.parseInt(ss[1]));
        spawn.add(fp); spawn.add(sp);

        players = new ArrayList<>();
        Map<String, ItemStack> custom_items = new HashMap<>();
        items = new ArrayList<>();

        ItemStack i;
        ItemMeta m;

        i = new ItemStack(Material.STICK);
        i.addUnsafeEnchantment(Enchantment.KNOCKBACK, 2);
        m = i.getItemMeta();
        m.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        m.setDisplayName(LegacyColor.WHITE + "Откидывалка");
        i.setItemMeta(m);

        custom_items.put("kick_stick", i.clone());

        new BukkitRunnable() {
            public void run() {
                for (Map.Entry<String, Object> e : ((MemorySection) file.get("items")).getValues(false).entrySet())
                    items.add(new SkypvpDrop(SkypvpMinigame.this, e.getKey(), (MemorySection) e.getValue()));
            }
        }.runTaskLater(plugin,60);

        kits_manager = new SkypvpKitManager(this, (MemorySection)file.get("kits"),custom_items);

        Bukkit.getServer().getPluginManager().registerEvents(this, plugin);
    }

    @EventHandler
    public void onBreak(BlockBreakEvent e) {
        Player p = e.getPlayer();
        if (p.getWorld().getName().equals(world.getName()) && !p.isOp())
            e.setCancelled(true);
    }

    @EventHandler
    public void onRespawn(PlayerRespawnEvent e) {
        if (e.getPlayer().getWorld().getName().equals(world.getName()))
            e.setRespawnLocation(MainPlugin.me.worlds.getWorld(world.getName()).toLocation());
    }

    @EventHandler
    public void onPlace(BlockPlaceEvent e) {
        Player p = e.getPlayer();
        if (p.getWorld().getName().equals(world.getName())) {
            if (!p.isOp()) e.setCancelled(true);
            if (!isInSpawn(e.getBlock().getLocation())) {
                if (e.getBlock().getType().equals(Material.TNT)) {
                    world.createExplosion(e.getBlock().getLocation(),
                            6, false, false);
                    reduceItemStack(new ItemStack(Material.TNT), 1, e.getPlayer());
                }
            }
        }
    }

    @EventHandler
    public void onPourBucket(PlayerBucketEmptyEvent e) {
        Player p = e.getPlayer();
        if (p.getWorld().getName().equals(world.getName()) && !p.isOp())
            e.setCancelled(true);
    }

    @EventHandler
    public void onFillBucket(PlayerBucketFillEvent e) {
        Player p = e.getPlayer();
        if (p.getWorld().getName().equals(world.getName()) && !p.isOp())
            e.setCancelled(true);
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent e) {
        Player p = e.getPlayer();
        if (p.getWorld().getName().equals(world.getName()) && e.getClickedBlock() != null
                && e.getClickedBlock().getBlockData() instanceof TrapDoor && !p.isOp())
            e.setCancelled(true);
    }

    @EventHandler
    public void onArmorStand(PlayerArmorStandManipulateEvent e) {
        Player p = e.getPlayer();
        if (p.getWorld().getName().equals(world.getName()) && !p.isOp())
            e.setCancelled(true);
    }

    @EventHandler
    public void onLecternBookTake(PlayerTakeLecternBookEvent e) {
        Player p = e.getPlayer();
        if (p.getWorld().getName().equals(world.getName()) && !p.isOp())
            e.setCancelled(true);
    }

    @EventHandler
    public void onBreakHanging(HangingBreakByEntityEvent e) {
        Entity en = e.getRemover();
        if (en instanceof Player) {
            Player p = (Player) en;
            if (p.getWorld().getName().equals(world.getName()) && !p.isOp())
                e.setCancelled(true);
        }
    }

    @EventHandler
    public void onPlaceHanging(HangingPlaceEvent e) {
        Player p = e.getPlayer();
        if (p.getWorld().getName().equals(world.getName()) && !p.isOp())
            e.setCancelled(true);
    }

    @EventHandler
    public void onDamage(EntityDamageByEntityEvent e) {
        if (e.getEntity() instanceof ItemFrame) {
            if (e.getDamager() instanceof Player) {
                if (e.getDamager().getWorld().getName().equals(world.getName())) {
                    SkypvpDrop d = getDrop(e.getEntity().getUniqueId());
                    if (d != null) d.pickItem((Player)e.getDamager());
                }
            }
            if (e.getDamager() instanceof Arrow) {
                if (e.getDamager().getWorld().getName().equals(world.getName())) {
                    if (((Arrow)e.getDamager()).getShooter() instanceof Player) {
                        e.setCancelled(true);
                    }
                }
            }
        } else if (e.getEntity() instanceof Player) {
            if (e.getEntity().getWorld().getName().equals(world.getName())) {
                Player damaged = (Player)e.getEntity();
                if (isInSpawn(damaged.getLocation()) || isInSpawn(e.getEntity().getLocation())) {
                    e.setCancelled(true);
                } else if (e.getDamager() instanceof Player) {
                    SkypvpPlayer dmgr = getPlayer(e.getDamager().getName());
                    dmgr.setFighting();

                    SkypvpPlayer dmgd = getPlayer(damaged.getName());
                    dmgd.setLastDamager(dmgr.getPlayerName());
                    dmgd.setFighting();
                } else if (e.getDamager() instanceof Arrow && ((Arrow) e.getDamager()).getShooter() instanceof Player) {
                    Player dm = ((Player) ((Arrow) e.getDamager()).getShooter());
                    if (!isInSpawn(dm.getLocation())) {
                        SkypvpPlayer dmgr = getPlayer(dm.getName());
                        dmgr.setFighting();

                        SkypvpPlayer dmgd = getPlayer(damaged.getName());
                        dmgd.setLastDamager(dmgr.getPlayerName());
                        dmgd.setFighting();
                    }
                }
            }
        }
    }

    @EventHandler
    public void onFramePut(PlayerInteractEntityEvent e) {
        if (e.getRightClicked().getWorld().getName().equals(world.getName()) && !e.getPlayer().isOp())
            if (e.getRightClicked() instanceof ItemFrame) e.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.LOW)
    public void onDeath(PlayerDeathEvent e) {
        Player killed = e.getEntity();
        if (killed.getWorld().getName().equals(world.getName())) {
            SkypvpPlayer killed_player = getPlayer(killed.getPlayer().getName());
            killed_player.setDeaths(killed_player.getDeaths() + 1);
            killed_player.cancelFighting();
            killed_player.cooldown.clear();

            if (killed_player.getLastDamager() != null) {
                SkypvpPlayer killer_player = getPlayer(killed_player.getLastDamager());
                killer_player.setKills(killer_player.getKills() + 1);
                killer_player.plusTokens(5);
                killed_player.setLastDamager(null);

                TextComponent msg = Component.text(LegacyColor.DARK_RED + LegacyColor.BOLD +killed.getPlayer().getName() + LegacyColor.RED +" убит ");
                msg = msg.append(Component.text(killer_player.getPlayerName()).color(AdventureColor.DARK_RED));
                msg = Component.text(CustomTextures.me.getCustomChar("chat/death")).appendSpace().append(msg);

                for (Player p:e.getEntity().getWorld().getPlayers()) {
                    if (MainPlugin.me.player.getPlayer(p).getDeathView()) {
                        p.sendMessage(msg);
                    }
                }

                e.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        Player killed = e.getPlayer();
        if (killed.getWorld().getName().equals(world.getName())) {
            SkypvpPlayer killed_player = getPlayer(killed.getPlayer().getName());
            if (killed_player.isFighting())
                killed.setHealth(0);
            killed_player.cancelFighting();
        }
    }

    @EventHandler
    public void onCommand(PlayerCommandPreprocessEvent e) {
        Player p = e.getPlayer();
        if (p.getWorld().getName().equals(world.getName())) {
            SkypvpPlayer player = getPlayer(p.getPlayer().getName());
            if (player.isFighting()) {
                e.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onPreWorldTP(WorldPreTeleportEvent e) {
        Player p = e.getPlayer();
        if (p.getWorld().getName().equals(world.getName())) {
            SkypvpPlayer player = getPlayer(p.getPlayer().getName());
            if (player.isFighting()) {
                e.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onExplode(HangingBreakEvent e) {
        Entity p = e.getEntity();
        if (p.getWorld().getName().equals(world.getName()))
            e.setCancelled(true);
    }

    public boolean isInSpawn(Location l) {
        return l.getBlockX() >= spawn.get(1).get(0) &&
            l.getBlockZ() >= spawn.get(1).get(1) &&
            l.getBlockX() <= spawn.get(0).get(0) &&
            l.getBlockZ() <= spawn.get(0).get(1);
    }

    public SkypvpDrop getDrop(UUID uuid) {
        for (SkypvpDrop i:items) {
            if (i.uuid.equals(uuid)) {
                return i;
            }
        }
        return null;
    }

    public SkypvpPlayer getPlayer(String n) {
        for (SkypvpPlayer p:players)
            if (p.getPlayerName() != null && p.getPlayerName().equals(n))
                return p;
        try {
            PreparedStatement st = db.conn.prepareStatement("SELECT id FROM skypvp WHERE player=?");
            st.setString(1,n);
            ResultSet rs = st.executeQuery();
            if (rs.next()) {
                SkypvpPlayer pl = new SkypvpPlayer(this,
                        rs.getInt("id"));
                players.add(pl);
                st.closeOnCompletion();
                return pl;
            }
            st.closeOnCompletion();

            String sql = "INSERT INTO skypvp (player,deaths,kills,tokens) VALUES (?,?,?,?)";
            PreparedStatement ps = db.conn.prepareStatement(sql, new String[] { "id" });
            ps.setString(1,n);
            ps.setInt(2,0);
            ps.setInt(3,0);
            ps.setInt(4,0);

            if (ps.executeUpdate() > 0) {
                ResultSet generatedKeys = ps.getGeneratedKeys();
                if (generatedKeys.next()) {
                    int l = generatedKeys.getInt(1);
                    ps.closeOnCompletion();
                    SkypvpPlayer pl = new SkypvpPlayer(this, l);
                    players.add(pl);
                    return pl;
                }
            }
            ps.closeOnCompletion();
        } catch (SQLException exc) {
            exc.printStackTrace();
        }
        return null;
    }

    public void genKitsMenu(Player player) {
        ButtonMenu menu = new ButtonMenu("Меню "+ LegacyColor.GRAY +"китов",3,plugin);

        menu.add((p) -> {
                    kits_manager.setKit(player,"start");
                    return true;
                },new ItemStack(Material.WOODEN_SWORD),2,1,
                LegacyColor.WHITE +"Начальный кит",
                LegacyColor.AQUA + LegacyColor.BOLD +"0"+points(player),
                LegacyColor.GRAY +"Набор для новичков");

        menu.add((p) -> {
                    kits_manager.setKit(player,"assasin");
                    return true;
                },new ItemStack(Material.STONE_SWORD),4,1,
                LegacyColor.WHITE +"Кит ассасина",
                LegacyColor.AQUA + LegacyColor.BOLD +kits_manager.getKit("assasin").cost+points(player),
                LegacyColor.GRAY +"Набор для стелса");


        menu.add((p) -> {
                    kits_manager.setKit(player,"tank");
                    return true;
                },new ItemStack(Material.GOLDEN_HELMET),5,1,
                LegacyColor.WHITE +"Кит танка",
                LegacyColor.AQUA + LegacyColor.BOLD +kits_manager.getKit("tank").cost+points(player),
                LegacyColor.GRAY +"Набор для защиты");

        menu.add((p) -> {
                    kits_manager.setKit(player,"vip");
                    return true;
                },new ItemStack(Material.IRON_AXE),6,1,
                LegacyColor.WHITE +"Персона VIP",
                LegacyColor.AQUA + LegacyColor.BOLD +kits_manager.getKit("vip").cost+points(player),
                LegacyColor.GRAY +"Набор для крутых человек");

        menu.add((p)->{
                genMenu(p);
                return true;
            }, CustomTextures.me.setCustomModel(
            new ItemStack(Material.RED_DYE),"no"),
            8,0, LegacyColor.RED +"Назад");

        menu.open(player);
    }

    public void genTokensMenu(Player player) {
        ButtonMenu menu = new ButtonMenu("Меню "+ LegacyColor.GRAY +"жетонов",3,plugin);

        PlayerManager.PlayerField f = MainPlugin.me.player.getPlayer(player);

        menu.add((p) -> {
            MainPlugin.me.menu.genDonateMenu(p,()->{MainPlugin.me.menu.genHubMainMenu(p);});
            return true;
        },enchantedItem(new ItemStack(Material.GOLD_BLOCK)),2,1,
        LegacyColor.YELLOW +"Экономика и донат", LegacyColor.GOLD +"Монеты, блины и привилегии");

        menu.add((p) -> {
            if (f.getBlins() >= 1) {
                f.minusBlins(1);
                getPlayer(p.getName()).plusTokens(10);
            }
            genTokensMenu(p);
            return true;
        },new ItemStack(Material.CYAN_DYE),4,1,
        LegacyColor.AQUA +"Купить "+ LegacyColor.AQUA + LegacyColor.BOLD +"10"+points(player),
        LegacyColor.GOLD + LegacyColor.BOLD +"1"+blins(player));


        menu.add((p) -> {
            if (f.getBlins() >= 5) {
                f.minusBlins(5);
                getPlayer(p.getName()).plusTokens(50);
            }
            genTokensMenu(p);
            return true;
        },new ItemStack(Material.HEART_OF_THE_SEA),5,1,
        LegacyColor.AQUA +"Купить "+ LegacyColor.AQUA + LegacyColor.BOLD +"50"+points(player),
        LegacyColor.GOLD + LegacyColor.BOLD +"5"+blins(player));

        menu.add((p) -> {
            if (f.getBlins() >= 10) {
                f.minusBlins(10);
                getPlayer(p.getName()).plusTokens(100);
            }
            genTokensMenu(p);
            return true;
        },new ItemStack(Material.CYAN_SHULKER_BOX),6,1,
        LegacyColor.AQUA +"Купить "+ LegacyColor.AQUA + LegacyColor.BOLD +"100"+points(player),
        LegacyColor.GOLD + LegacyColor.BOLD +"10"+blins(player));

        menu.add((p)->{
            genMenu(p);
            return true;
        }, CustomTextures.me.setCustomModel(
                new ItemStack(Material.RED_DYE),"no"),
        8,0, LegacyColor.RED +"Назад");

        menu.open(player);
    }

    public void genMenu(Player player) {
        ButtonMenu menu = new ButtonMenu("Меню "+ LegacyColor.GRAY +"скайпвп",3,plugin);

        menu.add((p) -> {
            genKitsMenu(p);
            return true;
        },new ItemStack(Material.WOODEN_SWORD),3,1,
        LegacyColor.WHITE +"Киты",
            LegacyColor.GRAY +"Выбор китов");

        menu.add((p) -> {
            genTokensMenu(p);
            return true;
        },new ItemStack(Material.HEART_OF_THE_SEA),5,1,
        LegacyColor.AQUA +"Жетоны",
        LegacyColor.DARK_AQUA +"Обмен блинов на жетоны");

        menu.add((p)->true, CustomTextures.me.setCustomModel(
            new ItemStack(Material.RED_DYE),"no"),
            8,0, LegacyColor.RED +"Выйти из меню");

        menu.open(player);
    }

    @Override
    public String getName() {
        return "skypvp";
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
        scoreboard.set(LegacyColor.GRAY + "Скайпвп");
        scoreboard.set("");
        scoreboard.set(LegacyColor.DARK_GREEN + "Убийств: " + LegacyColor.GREEN + MainPlugin.me.skypvp.getPlayer(p.getName()).getKills());
        scoreboard.set(LegacyColor.DARK_RED + "Смертей: " + LegacyColor.RED + MainPlugin.me.skypvp.getPlayer(p.getName()).getDeaths());
        scoreboard.set(LegacyColor.DARK_AQUA + "Жетоны: " + LegacyColor.AQUA + MainPlugin.me.skypvp.getPlayer(p.getName()).getTokens()+points(p));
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
