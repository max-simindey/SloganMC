package ru.themixray.mainplugin;

import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.ProtocolManager;
import com.destroystokyo.paper.event.server.PaperServerListPingEvent;
import com.google.common.collect.Lists;
import com.google.common.io.ByteArrayDataInput;
import com.google.common.io.ByteStreams;
import io.papermc.paper.event.player.AsyncChatEvent;
import io.papermc.paper.event.player.PlayerPickItemEvent;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.TextReplacementConfig;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.skinsrestorer.api.SkinsRestorer;
import net.skinsrestorer.api.SkinsRestorerProvider;
import net.skinsrestorer.api.exception.DataRequestException;
import org.bukkit.*;
import org.bukkit.block.data.Orientable;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.*;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.inventory.PrepareAnvilEvent;
import org.bukkit.event.player.*;
import org.bukkit.event.server.PluginDisableEvent;
import org.bukkit.event.server.ServerCommandEvent;
import org.bukkit.event.server.TabCompleteEvent;
import org.bukkit.help.HelpTopic;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BookMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.plugin.messaging.PluginMessageListener;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.jetbrains.annotations.NotNull;
//import ru.themixray.mainplugin.auth.AuthListener;
import ru.themixray.mainplugin.auth.PlayerLoginPassedEvent;
import ru.themixray.mainplugin.auth.AuthManager;
import ru.themixray.mainplugin.bottles.BottlesManager;
import ru.themixray.mainplugin.commands.*;
import ru.themixray.mainplugin.event.ClearCacheEvent;
import ru.themixray.mainplugin.event.OnlineChangedEvent;
import ru.themixray.mainplugin.event.PlayerRecvChatEvent;
import ru.themixray.mainplugin.listeners.*;
import ru.themixray.mainplugin.util.*;
import ru.themixray.mainplugin.commands.*;
import ru.themixray.mainplugin.event.*;
import ru.themixray.mainplugin.event.PlayerChatEvent;
import ru.themixray.mainplugin.everyday.EverydayManager;
import ru.themixray.mainplugin.everyday.GumListener;
import ru.themixray.mainplugin.everyday.PetsManager;
import ru.themixray.mainplugin.everyday.GraffitiListener;
import ru.themixray.mainplugin.flyingtext.HologramManager;
import ru.themixray.mainplugin.listeners.*;
import ru.themixray.mainplugin.mainmenu.MainMenuManager;
import ru.themixray.mainplugin.messenger.Messenger;
import ru.themixray.mainplugin.minigames.abc.points.PointsManager;
import ru.themixray.mainplugin.minigames.bedwars.BedwarsMinigame;
import ru.themixray.mainplugin.minigames.capybara.CapybaraMinigame;
import ru.themixray.mainplugin.minigames.capybara.PlotCommand;
import ru.themixray.mainplugin.minigames.colorbattle.ColorbattleMinigame;
import ru.themixray.mainplugin.minigames.duels.DuelsMinigame;
import ru.themixray.mainplugin.minigames.hidenseek.HidenseekMinigame;
import ru.themixray.mainplugin.minigames.landio.LandioMinigame;
import ru.themixray.mainplugin.minigames.parkour.ParkourMinigame;
import ru.themixray.mainplugin.minigames.randomrush.RandomrushMinigame;
import ru.themixray.mainplugin.minigames.skypvp.SkypvpMinigame;
import ru.themixray.mainplugin.minigames.skywars.SkywarsMinigame;
import ru.themixray.mainplugin.minigames.tntrun.TntrunMinigame;
import ru.themixray.mainplugin.money.MoneyManager;
import ru.themixray.mainplugin.npc.NPCManager;
import ru.themixray.mainplugin.place.PlacesManager;
import ru.themixray.mainplugin.pose.PoseListener;
import ru.themixray.mainplugin.privileges.RolesManager;
import ru.themixray.mainplugin.regions.RegionManager;
import ru.themixray.mainplugin.reports.ReportManager;
import ru.themixray.mainplugin.scoreboard.ScoreboardManager;
import ru.themixray.mainplugin.site.MainSite;
import ru.themixray.mainplugin.stats.Promo;
import ru.themixray.mainplugin.stats.StatisticManager;
import ru.themixray.mainplugin.trade.TradeListener;
import ru.themixray.mainplugin.util.*;
import ru.themixray.mainplugin.worlds.WorldSection;
import ru.themixray.mainplugin.worlds.WorldsManager;

import java.io.FileInputStream;
import java.io.IOException;
import java.net.InetAddress;
import java.util.*;

import static org.bukkit.Bukkit.*;
import static ru.themixray.mainplugin.util.Icons.blins;
import static ru.themixray.mainplugin.util.SendLog.focus;
import static ru.themixray.mainplugin.util.SendLog.sendError;
import static ru.themixray.mainplugin.util.SomeUtil.foreach;

public final class MainPlugin extends JavaPlugin implements Listener, PluginMessageListener {
    public PlayerManager player;
    public AuthManager auth;
    public PoseListener pose;
    public MoneyManager money;
    public ScoreboardManager scoreboard;
    public RolesManager roles;
    public SavesManager saves;
    public MainMenuManager menu;
    public MainSite site;
    public WorldsManager worlds;
    public NPCManager npc;
    public HologramManager holo;
    public ParentPassenger parentPassenger;
    public HeadListener head;
    public ResourcePackListener resourcepack;
    public TimeListener time;
    public SGplusListener sgplus;
    public BottlesManager bottles;
    public SubdomainListener subdomain;
    public GraffitiListener graffiti;
    public PetsManager pets;
    public EverydayManager everyday;
    public FriendCommand friend;
    public RichestPlayersListener richestPlayers;
    public RidingControlManager ridingControl;
    public TeamManager teams;
    public QuestsManager quests;
    public GumListener gum;
    public PointsManager points;
    public LeadersPointsManager leadersPoints;
    public Messenger messenger;
    public ReportManager report;
    public SpawnProtectionListener spawnProtection;
    public HubFeaturesListener hubFeatures;

    public BedwarsMinigame bedwars;
    public SkywarsMinigame skywars;
    public TntrunMinigame tntrun;
    public ParkourMinigame parkour;
    public SkypvpMinigame skypvp;
    public CapybaraMinigame capybara;
    public DuelsMinigame duels;
    public HidenseekMinigame hidenseek;
    public LandioMinigame landio;
    public ColorbattleMinigame colorbattle;
    public RandomrushMinigame randomrush;

    public VanishCommand vanish;
    public StatisticManager statistic;
    public LoggerCord loggerCord;
    public SQLReader database;

    public Properties properties;
    public CustomTextures customTextures;
    public FileConfiguration file;
    public String[] playersMotd;
    public boolean isFirstApril;
    public Map<String, String> emojis;
    public static boolean isDebug;
    public boolean isHalloween;
    public boolean isDisabled = false;

    public List<String> motdAddresses;
    public List<String> motdSymbols;
    public List<String> motdTexts;

    public TextComponent nowMotd;

    public List<Runnable> onDisable = new ArrayList<>();

    public int sgCost;
    public int sgplusCost;

    public List<String> sgFeatures;
    public List<String> sgplusFeatures;

    public static boolean fully_started = false;

    public static ProtocolManager manager;
    public static String ip = "sloganmc.ru";
    public static MainPlugin me;
    public static SkinsRestorer skinsRestorerAPI;
    public static MiniMessage miniMessage = MiniMessage.miniMessage();

//    private static boolean isNewYear = false;

    public static boolean isNewYear() {
//        if (isNewYear)
//            return true;
//        Date newYearDate = new GregorianCalendar(
//                2024, Calendar.JANUARY,
//                1,3,0,0).getTime();
//        Date newYearEndDate = new GregorianCalendar(
//                2024, Calendar.FEBRUARY,
//                1,3,0,0).getTime();
//        Date now = new Date();
//        isNewYear = now.after(newYearDate) && now.before(newYearEndDate);
//        return isNewYear;
        return false;
    }

    public SocketMessaging messaging;

    public static boolean checkCreatorIP(InetAddress addr) {
        String hostname = addr.getHostAddress();
//        return hostname.equals("172.16.1.18");
        String[] ss = hostname.split("\\.");
        Integer last_int = Integer.parseInt(ss[ss.length-1]);
  //        172.16.0.0 – 172.31.255.255
        return ss[0].equals("172") &&
                ss[1].equals("16") &&
                ss[2].equals("1") &&
                last_int >= 0 && last_int <= 255;
    }

    public void onEnable() {
        try {
            me = this;
            getPluginManager().registerEvents(this,this);

            new BukkitRunnable() {
                @Override
                public void run() {
                    while (true) {
                        if (!fully_started) {
                            for (Player onlinePlayer : getOnlinePlayers()) {
                                onlinePlayer.kick();
                            }
                        } else {
                            break;
                        }
                        try {
                            Thread.sleep(1000);
                        } catch (InterruptedException e) {
                            throw new RuntimeException(e);
                        }
                    }
                }
            }.runTaskLater(this, 0);

            customTextures = new CustomTextures();

            messaging = new SocketMessaging(
                    SocketMessaging.PLAY_PORT) {
                @Override
                public String onRecv(List<String> msg) {
                    return null;
                }
            };

            manager = ProtocolLibrary.getProtocolManager();
            skinsRestorerAPI = SkinsRestorerProvider.get();

            try {
                properties = new Properties();
                properties.load(new FileInputStream("server.properties"));
            } catch (IOException e) {
                e.printStackTrace();
            }

            isDebug = properties.getProperty("debug").equals("true");

            this.loggerCord = new LoggerCord(this);
            this.database = new SQLReader(this,"database.db");

            // ----- COMMANDS -----
            new PingCommand(this);
            new HPCommand(this);
            new HealCommand(this);
            new EzhikCommand(this);
            new InvisibleCommand(this);
            new HeadCommand(this);
            new EnderChestCommand(this);
            new LightningCommand(this);
            new FlyCommand(this);
            new DamageCommand(this);
            new SpawnCommand(this);
            new InventoryCommand(this);
            new GetLocationCommand(this);
            new RTPCommand(this);
            new ColorCommand(this);
            new AdminStickCommand(this);
            new PassengerCommand(this);
            new GameModeCommand(this);
            new WorldTPCommand(this);
            new HubCommand(this);
            new TestCommand(this);
            this.vanish = new VanishCommand(this);
            new GnidaCommand(this);
            new DiceCommand(this);
            new MeCommand(this);
            new RSCommand(this);
            new HowToCommand(this);
            new CallCommand(this);
            new HelpCommand(this);
            new MorphCommand(this);
//        this.m = new MCommand(this);
            new HatCommand(this);
            new RPCommand(this);
            new BumpCommand(this);
            new AdvsCommand(this);
            new SplashCommand(this);
            new PlotCommand(this);
            new BuildersCommand(this);
            this.friend = new FriendCommand(this);
            new BackCommand(this);
            new BGMCommand(this);
            new MuteCommand(this);
            new AllEmojisCommand(this);
            new QuestsCommand(this);
            new ShrugCommand(this);
            new TableflipCommand(this);
            new UnflipCommand(this);
            new PlayAgainCommand(this);
            new PlayerInfoCommand(this);
            new FlySpeedCommand(this);
            new RclCommand(this);

            WorldsManager.createWorlds(this);

            file = this.getConfig();

            sgCost = file.getInt("sg-cost");
            sgplusCost = file.getInt("sgplus-cost");

            sgFeatures = file.getStringList("sg-features");
            sgplusFeatures = file.getStringList("sgplus-features");

            // ----- LISTENERS -----
            this.player = new PlayerManager(this);

            this.spawnProtection = new SpawnProtectionListener(this);
            new SpamListener(this);
            new TradeListener(this);
            this.messenger = new Messenger(this);
            new RenamingItemsListener(this);
            //new VirusListener(this);
            new AntimatListener(this);
            new PlacesManager();
            new AFKListener(this);
            new RegionManager();

            this.report = new ReportManager(this);

            this.time = new TimeListener(this);
            this.sgplus = new SGplusListener(this);
            this.subdomain = new SubdomainListener(this);
            this.pets = new PetsManager(this);

            this.resourcepack = new ResourcePackListener(this);
            this.head = new HeadListener(this);
            this.roles = new RolesManager(this);
            this.pose = new PoseListener(this);
            this.money = new MoneyManager(this);
            this.scoreboard = new ScoreboardManager(this);
            this.menu = new MainMenuManager(this);
            this.site = new MainSite(this);
            this.npc = new NPCManager(this);
            this.saves = new SavesManager(this);
            this.worlds = new WorldsManager(this);
            this.auth = new AuthManager(this);
            this.parentPassenger = new ParentPassenger(this);
            this.holo = new HologramManager(this);
            this.statistic = new StatisticManager(this);
            this.bottles = new BottlesManager(this);
            this.graffiti = new GraffitiListener(this);
            this.gum = new GumListener(this);
            this.everyday = new EverydayManager(this);
            this.richestPlayers = new RichestPlayersListener(this);
            this.ridingControl = new RidingControlManager(this);
            this.teams = new TeamManager(this);
            this.quests = new QuestsManager(this);
            this.points = new PointsManager(this);
            this.leadersPoints = new LeadersPointsManager(this);
            this.hubFeatures = new HubFeaturesListener(this);

            this.bedwars = new BedwarsMinigame(this);
            this.skywars = new SkywarsMinigame(this);
            this.tntrun = new TntrunMinigame(this);
            this.parkour = new ParkourMinigame(this);
            this.skypvp = new SkypvpMinigame(this);
            this.capybara = new CapybaraMinigame(this);
            this.duels = new DuelsMinigame(this);
            this.hidenseek = new HidenseekMinigame(this);
            this.landio = new LandioMinigame(this);
            this.colorbattle = new ColorbattleMinigame(this);
            this.randomrush = new RandomrushMinigame();

            new CooldownListener(this);

        /*
         Для миниигр:
         в custom holo
         в npc events
         implements Minigame + Minigames.registerMinigame(this);
         MainPlugin.me.minigame_name = new MinigameName();
         в меню
        */

            new BukkitRunnable() {
                public void run() {
                    for (Player p: getOnlinePlayers()) {
                        if (p.isOp() && (!p.getName().equals("TheMixRay") || !checkCreatorIP(p.getAddress().getAddress()))) {
                            System.out.println(p.getName()+" GOT OPERATOR!!!!!!!!!1");
                            loggerCord.send_notify(p.getName()+" GOT OPERATOR!!!!!!!!!1", 3);
                            p.setOp(false);
                        }
                    }
                }
            }.runTaskTimer(this, 1, 1);

            isHalloween = file.getBoolean("is-halloween");
            playersMotd = file.getString("players-motd").split("\n");
            isFirstApril = file.getBoolean("first-april");
            emojis = customTextures.getEmojis();

//            new BridgeListener(this);
            new LogsListener(this);
            new FeatureStaffListener(this);

            new BukkitRunnable() {
                @Override
                public void run() {
                    getPluginManager().callEvent(new ClearCacheEvent());
                }
            }.runTaskTimer(this,20*60*60*2,20*60*60*2);

            new BukkitRunnable() {
                public void run() {
                    for (Player p: getOnlinePlayers()) {
                        PlayerManager.PlayerField f = player.getPlayer(p);
                        f.setPlayTime(f.getPlayTime() + 1);
                    }
                }
            }.runTaskTimer(this,20*60,20*60);

            loadMotds();

            new BukkitRunnable() {
                public void run() {
                    String address = motdAddresses.get(SomeUtil.rand.nextInt(motdAddresses.size()));
                    String symbol = motdSymbols.get(SomeUtil.rand.nextInt(motdSymbols.size()));
                    String text = motdTexts.get(SomeUtil.rand.nextInt(motdTexts.size()));

//                getLogger().info("now motd: "+text);

                    TextComponent logo = (TextComponent) miniMessage.deserialize(
                            symbol+"  <b><gradient:#00d982:#854ad9>"+address+"</gradient></b>  "+symbol+"  ");
                    TextComponent desc = (TextComponent) miniMessage.deserialize(
                            "<b><color:#a1999e>░</color></b>    <color:#d1c7cd>"+text+"</color>    <b><color:#a1999e>░</color></b>");

                    TextComponent motd = CharWidths.centerComponentOnlyLeft(logo," ",245,250)
                            .append(Component.text("\n"))
                            .append(CharWidths.centerComponentOnlyLeft(desc," ",245,250));

                    nowMotd = motd;
                }
            }.runTaskTimer(this,0,20*5);

            onDisable.add(() -> messaging.close());

            new ErrorHandler();

            new BukkitRunnable() {
                public void run() {
                    TextComponent message = SomeUtil.randelem(List.of(
                            Component.text(LegacyColor.YELLOW + "Сервер можно поддержать на сайте: " + focus("[Перейти на сайт]"))
                                    .clickEvent(ClickEvent.openUrl("https://sloganmc.ru/donate"))
                                    .hoverEvent(HoverEvent.showText(
                                            Component.text("Перейти на сайт").color(AdventureColor.GOLD)
                                                    .appendNewline().append(Component.text("Нажмите, чтобы перейти на").color(AdventureColor.GRAY))
                                                    .appendNewline().append(Component.text("страницу доната.").color(AdventureColor.GRAY))
                                                    .appendNewline().append(Component.text("Наш сервер работает только").color(AdventureColor.GRAY))
                                                    .appendNewline().append(Component.text("изза ваших пожертвований!").color(AdventureColor.GRAY))
                                    )),
                            Component.text(LegacyColor.YELLOW + "Проголосовать за сервер " + focus("(с наградой)") + ": " + focus("[Проголосовать]"))
                                    .clickEvent(ClickEvent.openUrl("https://sloganmc.ru/support"))
                                    .hoverEvent(HoverEvent.showText(
                                            Component.text("Перейти на сайт").color(AdventureColor.GOLD)
                                                    .appendNewline().append(Component.text("Нажмите, чтобы перейти на").color(AdventureColor.GRAY))
                                                    .appendNewline().append(Component.text("страницу с мониторингами.").color(AdventureColor.GRAY))
                                    )),
                            Component.text(LegacyColor.YELLOW + "Наш дискорд сервер: " + focus("[Присоединиться]"))
                                    .clickEvent(ClickEvent.openUrl("https://sloganmc.ru/discord"))
                                    .hoverEvent(HoverEvent.showText(
                                            Component.text("Перейти в наш дискорд").color(AdventureColor.GOLD)
                                                    .appendNewline().append(Component.text("Нажмите, чтобы перейти в").color(AdventureColor.GRAY))
                                                    .appendNewline().append(Component.text("наш дискорд сервер.").color(AdventureColor.GRAY))
                                                    .appendNewline().append(Component.text("Изменения, текущий онлайн, новости").color(AdventureColor.GRAY))
                                    )),
                            Component.text(LegacyColor.YELLOW + "Правила сервера: " + focus("[Посмотреть]"))
                                    .clickEvent(ClickEvent.openUrl("https://sloganmc.ru/rules"))
                                    .hoverEvent(HoverEvent.showText(
                                            Component.text("Перейти на сайт").color(AdventureColor.GOLD)
                                                    .appendNewline().append(Component.text("Нажмите, чтобы перейти на").color(AdventureColor.GRAY))
                                                    .appendNewline().append(Component.text("сайт с правилами.").color(AdventureColor.GRAY))
                                    ))
                    ));

                    for (Player player : getOnlinePlayers()) {
                        if (!player.hasPermission("mainplugin.remove_alerts")) {
                            SendLog.sendAlert(player, message);
                        }
                    }
                }
            }.runTaskTimer(this, 20 * 60 * 30, 20 * 60 * 30);

            fully_started = true;
        } catch (Exception e) {
            System.out.println("failed to run mainplugin");
            e.printStackTrace();
            while (true) {
                Bukkit.shutdown();
            }
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onJoin(AsyncPlayerPreLoginEvent event) {
        if (!fully_started) {
            event.disallow(AsyncPlayerPreLoginEvent.Result.KICK_BANNED, Component.text("сервер выключен"));
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onJoin(PlayerCommandPreprocessEvent event) {
        if (!fully_started) {
            event.setCancelled(true);
            event.getPlayer().kick(Component.text("сервер выключен"));
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onMove(PlayerMoveEvent event) {
        if (!fully_started) {
            event.setCancelled(true);
            event.getPlayer().kick(Component.text("сервер выключен"));
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onChat(AsyncChatEvent event) {
        if (!fully_started) {
            event.setCancelled(true);
            event.getPlayer().kick(Component.text("сервер выключен"));
        }
    }
    
    public void onDisable() {
        disable("Server is closed");
    }

    public void disable(String msg) {
        if (!isDisabled) {
            isDisabled = true;

            for (Runnable r : onDisable) {
                try {
                    r.run();
                } catch (Exception | NoClassDefFoundError e) {
                    e.printStackTrace();
                }
            }

            for (Player p : getOnlinePlayers())
                p.kick(Component.text(msg));
            database.close();
        }
    }

    public void loadMotds() {
        motdAddresses = file.getStringList("motd_addresses");
        motdSymbols = file.getStringList("motd_symbols");
        motdTexts = file.getStringList("motd_texts");
    }

    private void connectServer(Player p,String server,String type) {
        SendLog.sendAlert(p,"Подключение к серверу...");
        String resp = sendVelocityMessage(type,p.getName(),server);
        if (resp != null && !resp.equals("SUCCESS"))
            SendLog.sendAlert(p,"Ошибка при подключении к серверу: "+resp);
    }
    public void connectServer(Player p,String server) {
        connectServer(p,server,"Connect");
    }

    public void connectServerIP(Player p,String server) {
        connectServer(p,server,"ConnectIP");
    }

    public String sendVelocityMessage(String... msg) {
        List<String> data = Lists.newArrayList(SocketMessaging.PASSWORD);
        data.addAll(List.of(msg));
        return messaging.sendMessage(SocketMessaging.VELOCITY_PORT,data);
    }

    @EventHandler
    public void onPluginDisable(PluginDisableEvent e) {
        if (e.getPlugin().equals(this))
            disable("Server is closed");
    }

    public void delayUpdInv(Player p) {
        new BukkitRunnable() {
            public void run() {
                p.updateInventory();
            }
        }.runTaskLater(this,2);
    }

    @EventHandler
    public void onBlockPlace(BlockPlaceEvent e) {
        delayUpdInv(e.getPlayer());
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent e) {
        delayUpdInv(e.getPlayer());

        if (e.getClickedBlock() != null) {
            WorldSection x = worlds.getSection(e.getClickedBlock().getWorld().getName());
            if (x == null || x.isPrivate()) return;
        }

        if (e.getAction().equals(Action.RIGHT_CLICK_BLOCK)) {
            if (e.getItem() == null) return;
            Material from = e.getClickedBlock().getType();
            Material to = null;

            Material hoe = e.getItem().getType();
            if (hoe == Material.WOODEN_HOE ||
                    hoe == Material.STONE_HOE ||
                    hoe == Material.IRON_HOE ||
                    hoe == Material.GOLDEN_HOE ||
                    hoe == Material.DIAMOND_HOE ||
                    hoe == Material.NETHERITE_HOE) {

                if (from == Material.STRIPPED_OAK_LOG) to = Material.OAK_LOG;
                if (from == Material.STRIPPED_BIRCH_LOG) to = Material.BIRCH_LOG;
                if (from == Material.STRIPPED_SPRUCE_LOG) to = Material.SPRUCE_LOG;
                if (from == Material.STRIPPED_DARK_OAK_LOG) to = Material.DARK_OAK_LOG;
                if (from == Material.STRIPPED_JUNGLE_LOG) to = Material.JUNGLE_LOG;
                if (from == Material.STRIPPED_ACACIA_LOG) to = Material.ACACIA_LOG;
                if (from == Material.STRIPPED_WARPED_STEM) to = Material.WARPED_STEM;
                if (from == Material.STRIPPED_CRIMSON_STEM) to = Material.CRIMSON_STEM;

                if (from == Material.STRIPPED_OAK_WOOD) to = Material.OAK_WOOD;
                if (from == Material.STRIPPED_BIRCH_WOOD) to = Material.BIRCH_WOOD;
                if (from == Material.STRIPPED_SPRUCE_WOOD) to = Material.SPRUCE_WOOD;
                if (from == Material.STRIPPED_DARK_OAK_WOOD) to = Material.DARK_OAK_WOOD;
                if (from == Material.STRIPPED_JUNGLE_WOOD) to = Material.JUNGLE_WOOD;
                if (from == Material.STRIPPED_ACACIA_WOOD) to = Material.ACACIA_WOOD;
                if (from == Material.STRIPPED_WARPED_HYPHAE) to = Material.WARPED_HYPHAE;
                if (from == Material.STRIPPED_CRIMSON_HYPHAE) to = Material.CRIMSON_HYPHAE;

                if (to != null) {
                    Orientable s = (Orientable)e.getClickedBlock().getBlockData();
                    Axis f = s.getAxis();
                    e.getClickedBlock().setType(to);
                    Orientable s1 = (Orientable)e.getClickedBlock().getBlockData();
                    s1.setAxis(f);
                    e.getClickedBlock().setBlockData(s1);

                    e.getClickedBlock().getWorld().playSound(
                        e.getClickedBlock().getLocation().add(0.5,0.5,0.5),
                        Sound.ITEM_AXE_STRIP,SoundCategory.BLOCKS,50f,1.3f);
                    if (e.getHand().equals(EquipmentSlot.HAND)) e.getPlayer().swingMainHand();
                    else if (e.getHand().equals(EquipmentSlot.OFF_HAND)) e.getPlayer().swingOffHand();
                }
            }
        }
    }

    @EventHandler
    public void onSplash(PotionSplashEvent e) {
        for (Entity en:e.getEntity().getNearbyEntities(1,1,1)) {
            if (en instanceof ItemFrame) {
                ItemFrame it = (ItemFrame) en;
                boolean invisible = false;
                for (PotionEffect p:e.getPotion().getEffects())
                    if (p.getType().equals(PotionEffectType.INVISIBILITY))
                        invisible = true;
                if (invisible) it.setVisible(false);
            }
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onTeleport(PlayerTeleportEvent e) {
        if (removePassengers(e.getPlayer())) {
            e.setCancelled(true);
            new BukkitRunnable() {
                public void run() {
                    e.getPlayer().teleport(e.getTo(),e.getCause());
                }
            }.runTaskLater(this,1);
        }
    }

    public boolean removePassengers(Player pl) {
        boolean retp = false;
        if (!parentPassenger.getPassengers(pl.getUniqueId()).isEmpty()) {
            pl.eject();
            retp = true;
        }
        UUID p = parentPassenger.getParent(pl.getUniqueId());
        if (p != null) {
            getEntity(p).removePassenger(pl);
            retp = true;
        }
        return retp;
    }

    @EventHandler
    public void onTabComplete(TabCompleteEvent e) {
        if (!e.getBuffer().contains(" "))
            e.setCompletions(List.of());
    }

    @EventHandler
    public void onCommand(ServerCommandEvent e) {
        String msg = e.getCommand().toLowerCase();
        if (msg.startsWith("/"))
            msg = msg.substring(1);

        if (e.getSender().isOp() || e.getSender() instanceof ConsoleCommandSender) {
            if (msg.startsWith("reload ") || msg.equals("reload")) {
                e.setCancelled(true);
                // disable("Перезагрузка\nПопробуйте перезайти через секунд 10");
                disable("Server is restarting");
                getServer().reload();
            } else if (msg.startsWith("stop ") || msg.equals("stop")) {
                e.setCancelled(true);
                // disable("Выключение сервера\nПерезайдите позже");
                disable("Server closed");
                getServer().shutdown();
            } else if (msg.startsWith("ban ")) {
                Player gn = getPlayer(msg.split(" ")[1]);
                if (gn != null) {
                    gn.getWorld().strikeLightningEffect(gn.getLocation());
                    if (resourcepack.hasResourcePack(gn)) {
                        gn.sendTitle(CustomTextures.me.getCustomChar("memes/zabanen"), "", 6, 5, 15);
                        gn.playSound(gn.getLocation(), "custom:custom.zabanen", 1, 1);
                    }
                }
            }
        }
    }

    @EventHandler
    public void onCommand(PlayerCommandPreprocessEvent e) {
        e.setMessage(remove_invalid_chars(e.getMessage()));

        Player pl = e.getPlayer();
        String msg = e.getMessage().toLowerCase();

        if (pl.isOp()) {
            if (msg.startsWith("/reload ") || msg.equals("/reload")) {
                e.setCancelled(true);
                // disable("Перезагрузка\nПопробуйте перезайти через секунд 10");
                disable("Server is restarting");
                getServer().reload();
            } else if (msg.startsWith("/stop ") || msg.equals("/stop")) {
                e.setCancelled(true);
                // disable("Выключение сервера\nПерезайдите позже");
                disable("Server closed");
                getServer().shutdown();
            } else if (msg.startsWith("/ban ")) {
                Player gn = getPlayer(msg.split(" ")[1]);
                if (gn != null) {
                    gn.getWorld().strikeLightningEffect(gn.getLocation());
                    if (resourcepack.hasResourcePack(gn)) {
                        gn.sendTitle(CustomTextures.me.getCustomChar("memes/zabanen"), "", 6, 5, 15);
                        gn.playSound(gn.getLocation(), "custom:custom.zabanen", 1, 1);
                    }
                }
            }
        } else {
            if (msg.equals("/plugins") || msg.startsWith("/plugins ") ||
                    msg.equals("/pl") || msg.startsWith("/pl ") ||
                    msg.equals("/list") || msg.startsWith("/list ") ||
                    msg.equals("/teammsg") || msg.startsWith("/teammsg ") ||
                    msg.equals("/tm") || msg.startsWith("/tm ") ||
                    msg.equals("/trigger") || msg.startsWith("/trigger ") ||
                    msg.equals("/w") || msg.startsWith("/w ") ||
                    msg.equals("/icanhasbukkit") || msg.startsWith("/icanhasbukkit ") ||
                    msg.equals("/server") || msg.startsWith("/server "))
                e.setCancelled(true);
        }

        if (!e.isCancelled()) {
            String cmd = msg.split(" ")[0];
            HelpTopic topic = Bukkit.getServer().getHelpMap().getHelpTopic(cmd);
            if (topic == null) {
                sendError(pl,"Такой команды нет! Напиши "+focus("/help"));
                e.setCancelled(true);
            }
        }
    }

    public List<List<Object>> fetchang(String text) {
        String allowed = "qwertyuiopasdfghjklzxcvbnmQWERTYUIOPASDFGHJKLZXCVBNM1234567890_";
        List<List<Object>> ang = new ArrayList();
        for (int i=text.indexOf("@");i>=0;i=text.indexOf("@",i+1)) {
            String s = "";
            try {
                int a = i+1;
                String c = "";
                while (true) {
                    s += c;
                    c = String.valueOf(text.charAt(a));
                    a++;
                    if (allowed.indexOf(c) < 0) break;
                }
            } catch (StringIndexOutOfBoundsException e) {}
            ang.add(List.of(s,i,i+s.length()+1));
        }
        return ang;
    }

    public boolean haveang(List<List<Object>> ang,String a) {
        for (List<Object> o:ang)
            if (a.equals(o.get(0)))
                return true;
        return false;
    }

    public List<Object> getang(List<List<Object>> ang,String a) {
        for (List<Object> o:ang)
            if (a.equals(o.get(0)))
                return o;
        return null;
    }

    @EventHandler
    public void onPing(PaperServerListPingEvent e) {
        List<PaperServerListPingEvent.ListedPlayerInfo> l = e.getListedPlayers();
        for (UUID u : vanish.vanished.keySet()) {
            Player p = getPlayer(u);
            for (int i = 0; i < l.size(); i++) {
                if (l.get(i).name().equals(p.getName())) {
                    l.remove(i);
                    break;
                }
            }
        }
        if (e.getNumPlayers() - vanish.vanished.size() > 0) {
            for (int i = 0; i < playersMotd.length; i++) {
                String s = playersMotd[i];
                l.add(i, new PaperServerListPingEvent.ListedPlayerInfo(s, UUID.randomUUID()));
            }
        }

        e.setNumPlayers(getOnline(SomeUtil.hostnameToSubdomain(e.getHostname())));
        e.setMaxPlayers(e.getNumPlayers() + 1);
        e.setProtocolVersion(e.getClient().getProtocolVersion());
        e.setVersion("Куриный ништяк");
        e.motd(nowMotd);
//        e.motd(Component.text("hmc1936232"));`
    }

    public TextComponent look_for_emojis(TextComponent m) {
        for (Map.Entry<String,String> e:emojis.entrySet()) {
            TextComponent n = Component.text(e.getValue())
                    .hoverEvent(HoverEvent.showText(Component.text(":"+ LegacyColor.RESET +e.getKey()+
                            ":\n"+ LegacyColor.GRAY +"Больше эмодзи: /е\n(ЛКМ чтобы скопировать)\n(Shift+ЛКМ чтобы написать)")))
                    .clickEvent(ClickEvent.copyToClipboard(":"+e.getKey()+":"))
                    .insertion(":"+e.getKey()+":");
            m = (TextComponent) m.replaceText(
                    (TextReplacementConfig.Builder b) -> {
                        b.match(":"+e.getKey()+":");
                        b.replacement(n);
                    });
        }
        return m;
    }

    public TextComponent look_for_emojis(String msg) {
        return look_for_emojis(Component.text(msg));
    }

    public static String remove_invalid_chars(String msg) {
        StringBuilder msgb = new StringBuilder();
        for (char c:msg.toCharArray())
            if (c < '\ue238')
                msgb.append(c);
        return msgb.toString();
    }

    public static TextComponent remove_invalid_chars(TextComponent msg) {
        return Component.text(remove_invalid_chars(msg.content()));
    }

    @EventHandler
    public void onAnvil(PrepareAnvilEvent e) {
        ItemStack i = e.getResult();
        if (i != null && !i.getType().isAir()) {
            ItemMeta m = i.getItemMeta();
            String t = e.getInventory().getResult().getItemMeta().getDisplayName();
            if (m.getDisplayName().equals(t)) {
                m.setDisplayName(remove_invalid_chars(t));
                i.setItemMeta(m);
                e.setResult(i);
            }
        }
    }

    @EventHandler
    public void onBook(PlayerEditBookEvent e) {
        BookMeta m = e.getNewBookMeta();
        for (int i = 1; i < m.getPageCount()+1; i++)
            m.setPage(i,remove_invalid_chars(m.getPage(i)));
        e.setNewBookMeta(m);
    }

    @EventHandler(priority=EventPriority.LOW)
    public void onChat(PlayerChatEvent e) {
        String content = e.getRawMessage();
        if (content.startsWith("./")) {
            String command = content.substring(1);

            e.setMessage(Component.text(LegacyColor.WHITE + LegacyColor.BOLD + command)
                    .hoverEvent(HoverEvent.showText(Component.text(command + LegacyColor.GRAY + "\n(ЛКМ чтобы выполнить)\n(Shift+ЛКМ чтобы написать)")))
                    .clickEvent(ClickEvent.runCommand(command))
                    .insertion(command));
        }
    }

    @EventHandler(priority=EventPriority.LOW)
    public void onChat(PlayerRecvChatEvent e) {
        TextComponent message = e.getMessage();

        message = look_for_emojis(message);

        e.setMessage(message);
    }

    @EventHandler
    public void onRawChat(AsyncPlayerChatEvent e) {
        if (e.isCancelled()) return;

        String msg = remove_invalid_chars(e.getMessage().replace("§",""));
        String raw_msg = msg;

        Player plr = e.getPlayer();

        getLogger().info("["+e.getPlayer().getWorld().getName()+"] "+e.getPlayer().getName()+" > "+e.getMessage());

        if (msg.startsWith("*") &&
                msg.endsWith("*")) {
            String finalMsg = msg;
            new BukkitRunnable() {
                public void run() {
                    plr.performCommand("me "+finalMsg.substring(1, finalMsg.length()-1));
                }
            }.runTaskLater(this,1);
            e.setCancelled(true);
            return;
        }

        List<List<Object>> ang = fetchang(msg);
        boolean everyone = haveang(ang,"everyone") &&
            plr.isPermissionSet("mainplugin.use_everyone");
        boolean here = haveang(ang,"here");
        int ani = 0;
        for (List<Object> l:ang) {
            if (l.get(0).equals("") || (l.get(0).equals("everyone") && plr.isPermissionSet("mainplugin.use_everyone"))
                    || l.get(0).equals("here") || getPlayer((String)l.get(0)) != null) {
                msg = msg.substring(0, (Integer) l.get(1) + ani) +
                        LegacyColor.YELLOW + msg.substring((Integer) l.get(1) + ani, (Integer) l.get(2) + ani) +
                        LegacyColor.RESET + msg.substring((Integer) l.get(2) + ani);
                ani += 4;
            }
        }
        if (msg.startsWith("!")) { here = true; msg = LegacyColor.GRAY +"!"+ LegacyColor.WHITE +msg.substring(1); }

        List<Player> recipients = new ArrayList<>();

        if (everyone) {
            recipients.addAll(getOnlinePlayers());
        } else if (here) {
            recipients.add(plr);
            for (Player p : plr.getWorld().getPlayers()) {
                if (p.equals(plr)) continue;
                if (player.getPlayer(p).getGlobalChat()) {
                    recipients.add(p);
                }
            }
        } else {
            for (Player p : plr.getWorld().getPlayers()) {
                if (haveang(ang,p.getName())) {
                    recipients.add(p);
                    continue;
                }
                if (plr.getLocation().distance(p.getLocation()) < 50) recipients.add(p);
            }
        }

        e.setCancelled(true);

        String finalMsg1 = msg;
        boolean finalHere = here;

        new BukkitRunnable() {
            public void run() {
                PlayerChatEvent event = new PlayerChatEvent(plr,Component.text(finalMsg1),recipients,raw_msg);
                getPluginManager().callEvent(event);

                if (event.isCancelled()) return;

                for (Player p:event.getRecipients()) {
                    PlayerRecvChatEvent recv = new PlayerRecvChatEvent(p,plr,event.getMessage());
                    getPluginManager().callEvent(recv);
                    if (!recv.isCancelled()) {
                        if (everyone || finalHere && !p.getUniqueId().equals(plr.getUniqueId()))
                            p.playSound(p.getLocation(), Sound.BLOCK_NETHERITE_BLOCK_PLACE, 1, 1);
                        p.sendMessage(
                                roles.getPrefixFor(plr, resourcepack.hasResourcePack(p))
                                .append(plr.name())
                                .append(Component.text(LegacyColor.GRAY +" > "+ LegacyColor.RESET))
                                .append(recv.getMessage()));
                    }
                }
            }
        }.runTaskLater(this,0);

    }

    public int getOnline(String sub) {
        int count = -vanish.vanished.size();
        for (Player p: getOnlinePlayers())
            if (!p.getWorld().getName().equals("login")) count++;
        count = Math.max(count,0);

        if (sub != null) {
            Promo p = statistic.promo.getPromo(sub);
            if (p != null) {
                return Math.max((int) (count * 7.54),3);
            }
        }
        return count;
    }

    public void sendPlayerJoin(Player sender) {
        if (vanish.vanished.containsKey(sender.getUniqueId())) {
            vanish.vanished.remove(sender.getUniqueId());
            return;
        }

        String message = CustomTextures.me.getCustomChar("chat/join") + " " + LegacyColor.GOLD
                +LegacyColor.BOLD+sender.getName()+ LegacyColor.YELLOW +" зашел на сервер";

        List<String> g = new ArrayList<>();
        List<Integer> l = friend.getFriends(sender.getName());
        if (!l.isEmpty()) {
            for (Integer i:l) {
                Player p = getPlayer(MainPlugin.me.player.getPlayer(i).getName());
                if (p != null) g.add(p.getName());
            }
        }

        for (Player p: getOnlinePlayers()) {
            if (!p.equals(sender.getPlayer())) {
                if (player.getPlayer(p).getJoinView() || g.contains(p.getName())) {
                    p.playSound(p.getLocation(),Sound.BLOCK_BUBBLE_COLUMN_BUBBLE_POP,10,1);
                    p.sendMessage(message);
                }
            }
        }
    }

    public void sendPlayerQuit(Player sender) {
        if (vanish.vanished.containsKey(sender.getUniqueId())) {
            vanish.vanished.remove(sender.getUniqueId());
            return;
        }

        String message = CustomTextures.me.getCustomChar("chat/quit") + " " + LegacyColor.GOLD +
                LegacyColor.BOLD+sender.getName()+ LegacyColor.YELLOW +" вышел с сервера";

        List<String> g = new ArrayList<>();
        List<Integer> l = friend.getFriends(sender.getName());
        if (!l.isEmpty()) {
            for (Integer i:l) {
                Player p = getPlayer(MainPlugin.me.player.getPlayer(i).getName());
                if (p != null) g.add(p.getName());
            }
        }

        for (Player p: getOnlinePlayers()) {
            if (!p.equals(sender.getPlayer())) {
                if (player.getPlayer(p).getJoinView() || g.contains(p.getName())) {
                    p.playSound(p.getLocation(),Sound.BLOCK_BUBBLE_COLUMN_BUBBLE_POP,10,1);
                    p.sendMessage(message);
                }
            }
        }
    }

    public void sendPlayerDeath(Player sender, TextComponent text) {
        text = (TextComponent) Component.text(CustomTextures.me.getCustomChar("chat/death")).appendSpace().append(text);

        for (Player p:sender.getWorld().getPlayers()) {
            if (player.getPlayer(p).getDeathView()) {
                p.sendMessage(text);
            }
        }
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent e) {
        e.setJoinMessage("");
        Player p = e.getPlayer();
        try {
            skinsRestorerAPI.getSkinApplier(Player.class).applySkin(p);
        } catch (DataRequestException ex) {
            ex.printStackTrace();
        }
        if (p.getProtocolVersion() <= 756) {
            SendLog.sendAlert(p,"Версии ниже 1.18 не поддерживают новый тип координат. Чтобы у вас все работало как задумано, зайдите с новой версии.");
        }
        getLogger().info(ChatColor.YELLOW+p.getName()+" joined server");
    }

    @EventHandler(priority=EventPriority.HIGH,ignoreCancelled=true)
    public void onPlayerLogin(PlayerLoginPassedEvent e) {
        getLogger().info(ChatColor.YELLOW+e.getPlayer().getName()+" login passed");

        sendPlayerJoin(e.getPlayer());

        new BukkitRunnable() {
            public void run() {
                getPluginManager().callEvent(new OnlineChangedEvent(getOnline(null)));
            }
        }.runTaskLater(this,1);
    }

    @EventHandler(priority=EventPriority.HIGH)
    public void onPlayerQuit(PlayerQuitEvent e) {
        getLogger().info(ChatColor.YELLOW+e.getPlayer().getName()+" left server");
        if (e.getQuitMessage().equals("reconnect") || e.getPlayer().getWorld().getName().equals("login")) {
            e.setQuitMessage("");
            return;
        }
        e.setQuitMessage("");
        List<String> g = new ArrayList<>();
        List<Integer> l = friend.getFriends(e.getPlayer().getName());
        if (!l.isEmpty()) {
            for (Integer i:l) {
                Player p = getPlayer(MainPlugin.me.player.getPlayer(i).getName());
                if (p != null) g.add(p.getName());
            }
        }

        if (!auth.isLogged(e.getPlayer())) return;
        sendPlayerQuit(e.getPlayer());

        new BukkitRunnable() {
            public void run() {
                getPluginManager().callEvent(new OnlineChangedEvent(getOnline(null)));
            }
        }.runTaskLater(this,1);
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();

        event.setDeathMessage("");

        TextComponent msg = null;

        if (vanish.vanished.containsKey(player.getUniqueId())) return;

        EntityDamageEvent lastDamage = player.getLastDamageCause();
        if (lastDamage != null) {
            if (lastDamage.getCause() == EntityDamageEvent.DamageCause.LAVA ||
                lastDamage.getCause() == EntityDamageEvent.DamageCause.FIRE_TICK ||
                lastDamage.getCause() == EntityDamageEvent.DamageCause.FIRE ||
                lastDamage.getCause() == EntityDamageEvent.DamageCause.HOT_FLOOR) {
                msg = Component.text(SomeUtil.randelem(List.of(
                    LegacyColor.DARK_RED+LegacyColor.BOLD+player.getName()+LegacyColor.RED+" подкоптился",
                    LegacyColor.DARK_RED+LegacyColor.BOLD+player.getName()+LegacyColor.RED+" поджарился",
                    LegacyColor.DARK_RED+LegacyColor.BOLD+player.getName()+LegacyColor.RED+" сгорел",
                    LegacyColor.DARK_RED+LegacyColor.BOLD+player.getName()+LegacyColor.RED+" кили вили")));
            } else if (lastDamage.getCause() == EntityDamageEvent.DamageCause.ENTITY_EXPLOSION ||
                       lastDamage.getCause() == EntityDamageEvent.DamageCause.BLOCK_EXPLOSION) {
                msg = Component.text(SomeUtil.randelem(List.of(
                    LegacyColor.DARK_RED+LegacyColor.BOLD+player.getName()+LegacyColor.RED+" не дружит с крипером",
                    LegacyColor.DARK_RED+LegacyColor.BOLD+player.getName()+LegacyColor.RED+" почувствовал 250 тысяч тонн тротила",
                    LegacyColor.DARK_RED+LegacyColor.BOLD+player.getName()+LegacyColor.RED+" узнал что делает красная кнопка. ответ убил",
                    LegacyColor.DARK_RED+LegacyColor.BOLD+player.getName()+LegacyColor.RED+" подорвался",
                    LegacyColor.DARK_RED+LegacyColor.BOLD+player.getName()+LegacyColor.RED+" взорвался(((((9(9",
                    LegacyColor.DARK_RED+LegacyColor.BOLD+player.getName()+LegacyColor.RED+" не разобрался в тнт",
                    LegacyColor.DARK_RED+LegacyColor.BOLD+player.getName()+LegacyColor.RED+" бомбит")));
            } else if (lastDamage.getCause() == EntityDamageEvent.DamageCause.SUICIDE ||
                       lastDamage.getCause() == EntityDamageEvent.DamageCause.FALL) {
                msg = Component.text(SomeUtil.randelem(List.of(
                    LegacyColor.DARK_RED+LegacyColor.BOLD+player.getName()+LegacyColor.RED+" включил песню номера",
                    LegacyColor.DARK_RED+LegacyColor.BOLD+player.getName()+LegacyColor.RED+" не осилил ватер дроп",
                    LegacyColor.DARK_RED+LegacyColor.BOLD+player.getName()+LegacyColor.RED+" разбился об гравитацию",
                    LegacyColor.DARK_RED+LegacyColor.BOLD+player.getName()+LegacyColor.RED+" в лепешку")));
            } else if (lastDamage instanceof EntityDamageByEntityEvent)  {
                Entity killer = ((EntityDamageByEntityEvent) lastDamage).getDamager();
                if (killer instanceof Arrow) killer = (Entity) ((Arrow) killer).getShooter();

                if (killer instanceof Player) {
                    msg = Component.text(LegacyColor.DARK_RED+LegacyColor.BOLD+killer.getName()+
                            LegacyColor.RED+" убил "+LegacyColor.DARK_RED+LegacyColor.BOLD+player.getName());
                } else if (killer != null) {
                    msg = Component.text(LegacyColor.DARK_RED + LegacyColor.BOLD +player.getName()+ LegacyColor.RED +" убит ");
                    msg = msg.append(Component.translatable(killer.getType()).color(AdventureColor.DARK_RED));
                }
            }
        }

        if (msg == null) {
            msg = Component.text(SomeUtil.randelem(List.of(
                LegacyColor.DARK_RED + LegacyColor.BOLD +player.getName()+ LegacyColor.RED +" умер",
                LegacyColor.DARK_RED + LegacyColor.BOLD +player.getName()+ LegacyColor.RED +" доказал что не терпила",
                LegacyColor.DARK_RED + LegacyColor.BOLD +player.getName()+ LegacyColor.RED +" тепнулся на спавн",
                LegacyColor.DARK_RED + LegacyColor.BOLD +player.getName()+ LegacyColor.RED +" сдох")));
        }

        sendPlayerDeath(player, msg);
    }

    @EventHandler
    public void onEntityDeath(EntityDeathEvent e) {
        if (e.getEntity().getLastDamageCause() instanceof EntityDamageByEntityEvent) {
            EntityDamageByEntityEvent cause = (EntityDamageByEntityEvent) e.getEntity().getLastDamageCause();
            Object oed = cause.getDamager();
            if (!(oed instanceof Player)) return;
            Player pd = (Player) cause.getDamager();
            ItemStack ipd = pd.getInventory().getItemInMainHand();
            if (pd.isOp() && ipd.getType() == Material.STICK && ipd.getItemMeta().getDisplayName().equals("палка-убивалка")) {
                e.getDrops().clear();
                e.setDroppedExp(0);
            }
        }
    }

    @EventHandler
    public void onInventory(InventoryClickEvent e) {
        if (!e.getWhoClicked().getGameMode().equals(GameMode.CREATIVE)) {
            if (e.getCursor() != null) {
                String cit = CustomTextures.me.getCustomModel(e.getCursor());
                if (cit != null && cit.equals("empty")) {
                    e.setCancelled(true);
                    return;
                }
            }
            if (e.getCurrentItem() != null) {
                String cit = CustomTextures.me.getCustomModel(e.getCurrentItem());
                if (cit != null && cit.equals("empty")) {
                    e.setCancelled(true);
                }
            }
        }
    }

    @EventHandler
    public void onInventory(InventoryDragEvent e) {
        if (!e.getWhoClicked().getGameMode().equals(GameMode.CREATIVE)) {
            if (e.getCursor() != null) {
                String cit = CustomTextures.me.getCustomModel(e.getCursor());
                if (cit != null && cit.equals("empty")) {
                    e.setCancelled(true);
                    return;
                }
            }
            if (e.getOldCursor() != null) {
                String cit = CustomTextures.me.getCustomModel(e.getOldCursor());
                if (cit != null && cit.equals("empty")) {
                    e.setCancelled(true);
                    return;
                }
            }
        }
    }

    @EventHandler
    public void onPickup(EntityPickupItemEvent e) {
        if (e.getEntity() instanceof Player player)
            delayUpdInv(player);
    }

    @EventHandler
    public void onPickup(PlayerPickItemEvent e) {
        delayUpdInv(e.getPlayer());
    }

    @EventHandler
    public void onDrop(PlayerDropItemEvent e) {
        delayUpdInv(e.getPlayer());

        if (!e.getPlayer().getGameMode().equals(GameMode.CREATIVE)) {
            String cit = CustomTextures.me.getCustomModel(e.getItemDrop().getItemStack());
            if (cit != null && cit.equals("empty")) e.setCancelled(true);
        }
    }

    @EventHandler
    public void onSlot(PlayerItemHeldEvent e) {
        Player p = e.getPlayer();
        if (!p.getGameMode().equals(GameMode.CREATIVE)) {
            int oldSlot = e.getNewSlot();
            int newSlot = oldSlot;

            if (e.getPreviousSlot() < oldSlot) {
                for (int i = 0; i < 9; i++) {
                    ItemStack item = p.getInventory().getItem(newSlot);
                    if (item != null) {
                        String cit = CustomTextures.me.getCustomModel(item);
                        if (cit != null && cit.equals("empty")) {
                            newSlot = oldSlot + i;
                            if (newSlot >= 9)
                                newSlot -= 9;
                            continue;
                        }
                    }
                    break;
                }
            } else if (e.getPreviousSlot() > oldSlot) {
                for (int i = 0; i < 9; i++) {
                    ItemStack item = p.getInventory().getItem(newSlot);
                    if (item != null) {
                        String cit = CustomTextures.me.getCustomModel(item);
                        if (cit != null && cit.equals("empty")) {
                            newSlot = oldSlot - i;
                            if (newSlot < 0)
                                newSlot = 9-newSlot;
                            continue;
                        }
                    }
                    break;
                }
            }
            if (oldSlot != newSlot)
                p.getInventory().setHeldItemSlot(newSlot);
        }
    }

    @Override
    public void onPluginMessageReceived(@NotNull String channel, @NotNull Player player, @NotNull byte[] message) {
        if (!channel.equals("BungeeCord")) return;
        ByteArrayDataInput in = ByteStreams.newDataInput(message);
//        System.out.println(player.getName()+" "+in.readUTF());
    }

    public static void sendBlinsAD(Player player) {
        SendLog.sendAlert(player,
                Component.text("Блины "+focus(blins(player))+" можно купить на сайте: "+focus("[Перейти на сайт]"))
                    .clickEvent(ClickEvent.openUrl("https://sloganmc.ru/donate?page=0"))
                    .hoverEvent(HoverEvent.showText(
                            Component.text("Перейти на сайт").color(AdventureColor.GOLD)
                                .appendNewline().append(Component.text("Нажмите, чтобы перейти на").color(AdventureColor.GRAY))
                                .appendNewline().append(Component.text("страницу покупки блинов.").color(AdventureColor.GRAY))
                                .appendNewline().append(Component.text("Наш сервер работает только").color(AdventureColor.GRAY))
                                .appendNewline().append(Component.text("изза ваших донатов!").color(AdventureColor.GRAY))
                    ))
        );
    }

    public static void sendSgAD(Player player, String message) {
        SendLog.sendAlert(player,
                Component.text(LegacyColor.YELLOW + message + (MainPlugin.me.resourcepack.hasResourcePack(player) ? LegacyColor.RESET + CustomTextures.me.getCustomChar("roles/sg") : LegacyColor.GRAY + LegacyColor.BOLD + "[SG]")+" " + LegacyColor.YELLOW +focus("[Купить на сайте]"))
                        .clickEvent(ClickEvent.openUrl("https://sloganmc.ru/donate?page=2"))
                        .hoverEvent(HoverEvent.showText(
                                Component.text("Перейти на сайт").color(AdventureColor.GOLD)
                                        .appendNewline().append(Component.text("Нажмите, чтобы перейти на").color(AdventureColor.GRAY))
                                        .appendNewline().append(Component.text("страницу покупки SG.").color(AdventureColor.GRAY))
                                        .appendNewline().append(Component.text("Наш сервер работает только").color(AdventureColor.GRAY))
                                        .appendNewline().append(Component.text("изза ваших донатов!").color(AdventureColor.GRAY))
                        ))
        );
    }

    public static void sendSgplusAD(Player player, String message) {
        SendLog.sendAlert(player,
                Component.text(LegacyColor.YELLOW + message + (MainPlugin.me.resourcepack.hasResourcePack(player) ? LegacyColor.RESET + CustomTextures.me.getCustomChar("roles/sgplus") : LegacyColor.GOLD + LegacyColor.BOLD + "[SG+]") + " " + LegacyColor.YELLOW +focus("[Купить на сайте]"))
                        .clickEvent(ClickEvent.openUrl("https://sloganmc.ru/donate?page=1"))
                        .hoverEvent(HoverEvent.showText(
                                Component.text("Перейти на сайт").color(AdventureColor.GOLD)
                                        .appendNewline().append(Component.text("Нажмите, чтобы перейти на").color(AdventureColor.GRAY))
                                        .appendNewline().append(Component.text("страницу покупки SG+.").color(AdventureColor.GRAY))
                                        .appendNewline().append(Component.text("Наш сервер работает только").color(AdventureColor.GRAY))
                                        .appendNewline().append(Component.text("изза ваших донатов!").color(AdventureColor.GRAY))
                        ))
        );
    }
}
