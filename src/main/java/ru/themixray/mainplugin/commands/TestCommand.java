package ru.themixray.mainplugin.commands;

import io.papermc.paper.event.player.PlayerFlowerPotManipulateEvent;
import net.kyori.adventure.text.Component;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.data.BlockData;
import org.bukkit.command.*;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.EulerAngle;
import org.bukkit.util.Vector;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.auth.AuthSession;
import ru.themixray.mainplugin.event.ClearCacheEvent;
import ru.themixray.mainplugin.listeners.PlayerManager;
import ru.themixray.mainplugin.minigames.abc.Minigames;
import ru.themixray.mainplugin.minigames.abc.points.PointsType;
import ru.themixray.mainplugin.minigames.capybara.CapybaraPlot;
import ru.themixray.mainplugin.util.*;
import ru.themixray.mainplugin.util.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import static ru.themixray.mainplugin.util.SomeUtil.fmt;

public class TestCommand implements CommandExecutor, TabCompleter, Listener {
    private JavaPlugin plugin;
    private Player record_hs_p = null;
    private Map<Vector, BlockData> record_hs = new HashMap<>();
    private Map<Location, BlockData> record_hs_undo = new HashMap<>();

    private List<Vector> record_coordinates_list = null;
    private Player record_coordinate_player = null;

    public boolean onCommand(CommandSender sender,
                             Command command,
                             String alias,
                             String[] args) {
        try {
            Player player = null;
            if (sender instanceof Player)
                player = (Player) sender;

            if (sender.isOp()) {
                if (args[0].equals("pet")) {
                    SomeUtil.giveItem(player, MainPlugin.me.pets.getItem(args[1]+"_pet"));
                    return true;
                } else if (args[0].equals("spray")) {
                    if (args.length == 3) {
                        SomeUtil.giveItem(player, MainPlugin.me.graffiti.getSpray(args[1] + "_spray", args[2]));
                    } else {
                        SomeUtil.giveItem(player, MainPlugin.me.graffiti.getSpray(args[1] + "_spray"));
                    }
                    return true;
                } else if (args[0].equals("mega_box")) {
                    if (args[1].equals("create")) {
                        Location l = MainPlugin.me.everyday.everyday_chest.clone();
                        ArmorStand bottom = player.getWorld().spawn(
                                l.clone().add(0.5,0,0.5),
                                ArmorStand.class,(ArmorStand a)->{
                                    a.setTicksLived(999999999);
                                    a.setVisible(false);
                                    a.setGravity(false);
                                    a.setMarker(true);
                                    a.setCanTick(false);
                                    a.getEquipment().setHelmet(CustomTextures.me.setCustomModel(
                                            new ItemStack(Material.OBSERVER),
                                            "mega_box_bottom"),true);
                                    a.setRotation(0,0);
                                });

                        ArmorStand top = player.getWorld().spawn(
                                l.clone().add(-0.125,-1.01,0.8125),
                                ArmorStand.class,(ArmorStand a)->{
                                    a.setArms(true);
                                    a.getEquipment().setItemInOffHand(CustomTextures.me.setCustomModel(
                                            new ItemStack(Material.OBSERVER),
                                            "mega_box_top"),true);
                                    a.setTicksLived(999999999);
                                    a.setVisible(false);
                                    a.setGravity(false);
                                    a.setMarker(true);
                                    a.setRotation(0,0);
                                    a.setLeftArmPose(new EulerAngle(
                                            Math.toRadians(270),
                                            Math.toRadians(180),
                                            Math.toRadians(0)));
                                });

                        TextComponent b = new TextComponent("bottom: "+bottom.getUniqueId());
                        b.setClickEvent(new ClickEvent(ClickEvent.Action.COPY_TO_CLIPBOARD,bottom.getUniqueId().toString()));
                        TextComponent t = new TextComponent("top: "+top.getUniqueId());
                        t.setClickEvent(new ClickEvent(ClickEvent.Action.COPY_TO_CLIPBOARD,top.getUniqueId().toString()));
                        player.spigot().sendMessage(b);
                        player.spigot().sendMessage(t);
                    } else if (args[1].equals("remove")) {
                        for (Entity e:player.getWorld().getNearbyEntities(MainPlugin.me.everyday.everyday_chest,2,2,2,
                            (Entity e)->(e.getType().equals(EntityType.ARMOR_STAND)&&!e.isCustomNameVisible()))) e.remove();
                    }
                    return true;
                } else if (args[0].equals("record_hs_play")) {
                    record_hs = new HashMap<>();
                    record_hs_undo = new HashMap<>();
                    record_hs_p = player;
                    player.sendMessage("ломай чонить");
                    return true;
                } else if (args[0].equals("record_hs_stop")) {
                    StringBuilder b = new StringBuilder();
                    for (Map.Entry<Vector,BlockData> e:record_hs.entrySet()) {
                        b.append("    \""+e.getKey().getBlockX()+","+
                                e.getKey().getBlockY()+","+
                                e.getKey().getBlockZ()+"\": "+e.getValue().getAsString()+"\n");
                    }
                    for (Map.Entry<Location,BlockData> e:record_hs_undo.entrySet())
                        e.getKey().getBlock().setBlockData(e.getValue());
                    System.out.println(b.toString());
                    record_hs_p = null;
                    player.sendMessage("В консоли");
                    return true;
                } else if (args[0].equals("clean")) {
                    player.sendMessage("чистка кэша начата");
                    Bukkit.getPluginManager().callEvent(new ClearCacheEvent());
                    player.sendMessage("чистка кэша закончена");
                    return true;
                } else if (args[0].equals("remove_bottles")) {
                    ConfigReader conf = new ConfigReader(plugin, "./", "bottles.yml");
                    conf.saveDefaultConfig();
                    FileConfiguration file = conf.getConfig();

                    World hub = Bukkit.getWorld("hub");

                    for (String c : List.of("red","green","blue","can")) {
                        for (String s : file.getStringList(c)) {
                            String[] ss = s.split(",");

                            String model = c+"_bottle";
                            Location loc = new Location(hub,
                                            Double.parseDouble(ss[0]),
                                            Double.parseDouble(ss[1]),
                                            Double.parseDouble(ss[2]));

                            Entity nearest = null;
                            double nearest_distance = -1;

                            for (Entity entity : loc.getNearbyEntities(1, 1, 1)) {
                                if (entity instanceof ArmorStand armor &&
                                        armor.isInvisible() &&
                                        armor.isSmall()) {
                                    double distance = entity.getLocation().distance(loc);
                                    if (nearest_distance == -1 || distance < nearest_distance) {
                                        nearest_distance = distance;
                                        nearest = entity;
                                    }
                                }
                            }

                            if (nearest != null) {
                                nearest.remove();
                                player.sendMessage(fmt("- {} ({} {} {})", model, loc.getBlockX(), loc.getBlockY(), loc.getBlockZ()));
                            }
                        }
                    }

                    player.sendMessage("done");

                    return true;
                } else if (args[0].equals("ip")) {
                    if (args[1].contains(".")) {
                        player.sendMessage(Component.text("игроки с айпи ")
                                .append(Component.text(args[1])
                                .clickEvent(net.kyori.adventure.text.event.ClickEvent.
                                copyToClipboard(args[1]))).append(Component.text(": ")));
                        for (PlayerManager.PlayerField f:MainPlugin.me.player.getPlayersByIP(args[1]))
                            player.sendMessage(Component.text("айпи " + f.getName() + " - ").append(
                                    Component.text(args[1]).clickEvent(net.kyori.
                                    adventure.text.event.ClickEvent.copyToClipboard(args[1]))));
                    } else {
                        String ip = MainPlugin.me.player.getPlayer(args[1]).getIP();
                        player.sendMessage(Component.text("айпи " + args[1] + " - ").append(Component.text(ip)
                                .clickEvent(net.kyori.adventure.text.event.ClickEvent.copyToClipboard(ip))));
                    }
                    return true;
                } else if (args[0].equals("gum")) {
                    SomeUtil.giveItem(player, MainPlugin.me.gum.getWrapGum());
                    return true;
                } else if (args[0].equals("reset_password")) {
                    String player_name = args[1];
                    MainPlugin.me.player.getPlayer(player_name).setPass("");

                    AuthSession session = MainPlugin.me.auth.getSession(player_name);
                    if (session != null)
                        SendLog.sendSuccess(session.getPlayer(), "Вам сбросили пароль. Зарегистрируйтесь");

                    sender.sendMessage("пароль сброшен брад езже (играц катори сброешен парол - "+player_name+")");

                    return true;
                } else if (args[0].equals("leaders")) {
                    Location l = player.getLocation().clone();
                    l = l.add(0,0.3d*11d,0);
                    StringBuilder text = new StringBuilder(args[1] + ":");

                    Entity h = MainPlugin.me.holo.createHologram(l,"title").getEntity();
                    text.append("\n  ").append(h.getUniqueId()).append(": ")
                            .append(h.getWorld().getName()).append(",")
                            .append(h.getChunk().getX()).append(",")
                            .append(h.getChunk().getZ());

                    for (int i = 0; i < 10; i++) {
                        l = l.add(0,-0.3,0);
                        h = MainPlugin.me.holo.createHologram(l,i+1+".").getEntity();
                        text.append("\n  ").append(h.getUniqueId()).append(": ")
                                .append(h.getWorld().getName()).append(",")
                                .append(h.getChunk().getX()).append(",")
                                .append(h.getChunk().getZ());
                    }

                    player.sendMessage(Component.text("copy").clickEvent(net.kyori.adventure.text.event.ClickEvent.copyToClipboard(text.toString())));
                    return true;
                } else if (args[0].equals("rank")) {
                    MainPlugin.me.points.getField(MainPlugin.me.player.getPlayer(args[1]).getID(),
                            PointsType.valueOf(args[2].toUpperCase())).setRank(Integer.parseInt(args[3]));
                    return true;
                } else if (args[0].equals("tnt_ridable")) {
                    Player p = Bukkit.getPlayer(args[1]);
                    MainPlugin.me.ridingControl.vehicles.put(p,p.getWorld().spawn(
                            p.getLocation().add(0,3,0), TNTPrimed.class, (t) -> {
                        t.setFuseTicks(20*60*60);
                    }));
                    return true;
                } else if (args[0].equals("change_hat")) {
                    Player p = Bukkit.getPlayer(args[1]);
                    if (MainPlugin.me.sgplus.hat_options.containsKey(args[2])) {
                        if (p != null) {
                            MainPlugin.me.sgplus.changeHat(p, args[2], true);
                        } else {
                            MainPlugin.me.sgplus.getElement(args[1]).setHatNow(args[2]);
                        }
                        player.sendMessage("ну поменял и чо");
                        return true;
                    }
                } else if (args[0].equals("toast")) {
                    SomeUtil.sendToast(player,new ItemStack(Material.TNT),Component.text("што"));
                } else if (args[0].equals("toast2")) {
                    SomeUtil.sendChallengeToast(player,new ItemStack(Material.TNT),Component.text("што"));
                } else if (args[0].equals("find_twinks")) {
                    Map<String,Integer> twinks = SomeUtil.sortByValue(
                            MainPlugin.me.player.getPlayersTwinks());

                    for (Map.Entry<String,Integer> e:twinks.entrySet())
                        if (e.getValue() > 1) sender.sendMessage(e.getKey() + "   " + e.getValue());

                    return true;
                } else if (args[0].equals("money")) {
                    MainPlugin.me.money.getBalance(args[1]).plus(Integer.parseInt(args[2]));
                    sender.sendMessage("ДЕНЬГИ ЫЫЫ ДЕНЬГИ "+args[2]+" были начислены человеку под ником "+(args[1].toUpperCase()));
                    return true;
                } else if (args[0].equals("blins")) {
                    MainPlugin.me.player.getPlayer(args[1]).plusBlins(Integer.parseInt(args[2]));
                    sender.sendMessage("БЛИНЫ АХАХАХ БЛИНЧИКИ " + args[2] + " были начислены человеку под ником " + (args[1].toUpperCase()));
                    return true;
                } else if (args[0].equals("fix_capybara_plots")) {
                    List<CapybaraPlot> plots = new ArrayList<>(MainPlugin.me.capybara.plots);
                    AtomicInteger index = new AtomicInteger(0);

                    new BukkitRunnable() {
                        public void run() {
                            if (index.get() < plots.size()) {
                                MainPlugin.me.capybara.updateSign(plots.get(index.get()));
                                sender.sendMessage(index.get() + " из " + plots.size());
                            } else {
                                sender.sendMessage("кончилос");
                                this.cancel();
                            }

                            index.incrementAndGet();
                        }
                    }.runTaskTimer(MainPlugin.me, 1, 1);
                    return true;
                } else if (args[0].equals("connect")) {
                    MainPlugin.me.connectServer(player, args[1]);
                } else if (args[0].equals("record_coordinates")) {
                    record_coordinate_player = player;
                    record_coordinates_list = new ArrayList<>();
                } else if (args[0].equals("stop_record_coordinates")) {
                    StringBuilder text = new StringBuilder();

                    for (Vector vector : record_coordinates_list) {
                        text.append("      - ").append(vector.getX()).append(",").append(vector.getY()).append(",").append(vector.getZ()).append("\n");
                    }

                    System.out.println(text.toString());
                    player.sendMessage("В консоли");

                    record_coordinate_player = null;
                } else if (args[0].equals("start_game")) {
                    Minigames.getProcess(player).start();
                    player.sendMessage("игра запустилась");

                    return true;
                } else if (args[0].equals("cake_rain")) {
                    World world = player.getWorld();
                    Location center = world.getHighestBlockAt(player.getLocation()).getLocation().clone().add(0,50,0);

                    new BukkitRunnable() {
                        public int times = 10;
                        public List<Entity> entities = new ArrayList<>();

                        @Override
                        public void run() {
                            for (Entity e:entities) {
                                for (Entity e1:e.getPassengers())
                                    e1.remove();
                                e.remove();
                            }
                            entities.clear();

                            if (times < 0) {
                                cancel();
                                return;
                            }

                            List<Location> r = new ArrayList<>();

                            for (int i = 0; i < SomeUtil.randint(30,50); i++)
                                r.add(world.getHighestBlockAt(center.clone().add(SomeUtil.randint(0,80)-40,0,
                                        SomeUtil.randint(0,80)-40)).getLocation().add(0,50,0));

                            for (Location l:r) {
                                entities.add(world.spawn(l,ArmorStand.class,(a) -> {
                                    a.setInvulnerable(true);
                                    a.setVisible(false);
                                    a.setCollidable(false);
                                    a.setGravity(true);

                                    FallingBlock f = world.spawnFallingBlock(center,Material.CAKE.createBlockData());
                                    f.setDropItem(false);
                                    f.setHurtEntities(false);
                                    f.setTicksLived(1);
                                    f.setSilent(true);
                                    f.setInvulnerable(true);

                                    a.addPassenger(f);
                                }));
                            }

                            times--;
                        }
                    }.runTaskTimer(plugin,0,50);
                    return true;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        errorUsage.send(command,sender);
        return true;
    }

    @EventHandler
    public void onBlockPlace(BlockPlaceEvent e) {
        if (e.getPlayer().equals(record_hs_p)) {
            BlockData d = e.getBlock().getBlockData();
            record_hs_undo.put(
                    e.getBlock().getLocation(),
                    Material.AIR.createBlockData());
            record_hs.put(e.getBlock().getLocation().toVector(), d);
            e.getPlayer().sendMessage(d.getAsString());
        }
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent e) {
        if (e.getPlayer().equals(record_hs_p)) {
            if (e.getItem() == null || e.getItem().getType().equals(Material.AIR)) {
                record_hs_undo.put(
                    e.getClickedBlock().getLocation(),
                    e.getClickedBlock().getBlockData());
                new BukkitRunnable() {
                    public void run() {
                        BlockData d = e.getClickedBlock().getBlockData();
                        record_hs.put(e.getClickedBlock().getLocation().toVector(), d);
                        e.getPlayer().sendMessage(d.getAsString());
                    }
                }.runTaskLater(plugin, 1);
            }
        }
    }

    @EventHandler
    public void onInteract(PlayerFlowerPotManipulateEvent e) {
        if (e.getPlayer().equals(record_hs_p)) {
            record_hs_undo.put(
                e.getFlowerpot().getLocation(),
                e.getFlowerpot().getBlockData());
            new BukkitRunnable() {
                public void run() {
                    BlockData d = e.getFlowerpot().getBlockData();
                    record_hs.put(e.getFlowerpot().getLocation().toVector(), d);
                    e.getPlayer().sendMessage(d.getAsString());
                }
            }.runTaskLater(plugin, 1);
        }
    }

    @EventHandler
    public void onBlockBreak(BlockBreakEvent e) {
        if (e.getPlayer().equals(record_hs_p)) {
            BlockData d = Material.AIR.createBlockData();
            record_hs_undo.put(
                    e.getBlock().getLocation(),
                    e.getBlock().getBlockData());
            record_hs.put(e.getBlock().getLocation().toVector(), d);
            e.getPlayer().sendMessage(d.getAsString());
        }

        if (e.getPlayer().equals(record_coordinate_player)) {
            record_coordinates_list.add(e.getBlock().getLocation().toVector());
            e.setCancelled(true);
        }
    }

    private void init(JavaPlugin plugin) {
        this.plugin = plugin;
        PluginCommand cmd = plugin.getCommand("test");
        cmd.setTabCompleter(this); cmd.setExecutor(this);
        plugin.getServer().getPluginManager().registerEvents(this,plugin);
    }
    public TestCommand(JavaPlugin plugin) {
        init(plugin);
    }
    public TestCommand() {
        init((JavaPlugin)Bukkit.getPluginManager().getPlugins()[0]);
    }
    public List<String> onTabComplete(CommandSender sender,
                                      Command command,
                                      String alias,
                                      String[] args) {
        return List.of("pet","spray","mega_box","record_hs_play",
                "record_hs_stop","clean","gum","ip","reset_password",
                "leaders","rank","tnt_ridable","cake_rain","change_hat");
    }
}
