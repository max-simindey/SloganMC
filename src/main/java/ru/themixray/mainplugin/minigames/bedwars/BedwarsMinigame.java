package ru.themixray.mainplugin.minigames.bedwars;

import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.ShulkerBox;
import org.bukkit.block.data.type.Bed;
import org.bukkit.configuration.MemorySection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockBurnEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.entity.VillagerCareerChangeEvent;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.MerchantRecipe;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.BlockStateMeta;
import org.bukkit.inventory.meta.LeatherArmorMeta;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionData;
import org.bukkit.potion.PotionType;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.event.PlayerChatEvent;
import ru.themixray.mainplugin.minigames.abc.Minigame;
import ru.themixray.mainplugin.minigames.abc.Minigames;
import ru.themixray.mainplugin.minigames.abc.MinigamesTable;
import ru.themixray.mainplugin.minigames.abc.points.PointsType;
import ru.themixray.mainplugin.scoreboard.ScoreMenu;
import ru.themixray.mainplugin.util.*;
import ru.themixray.mainplugin.util.*;
import ru.themixray.mainplugin.event.WorldPreTeleportEvent;
import ru.themixray.mainplugin.util.menu.ButtonMenu;

import java.util.*;

import static ru.themixray.mainplugin.util.Icons.money;
import static ru.themixray.mainplugin.util.Icons.points;
import static ru.themixray.mainplugin.util.SendLog.focus;
import static ru.themixray.mainplugin.util.SendLog.sendError;
import static ru.themixray.mainplugin.util.SomeUtil.randint;
import static ru.themixray.mainplugin.util.SomeUtil.sendActionBar;

public class BedwarsMinigame implements Listener, Minigame {
    public JavaPlugin plugin;

    public FileConfiguration file;
    public List<BedwarsProcess> processes;
    public List<BedwarsWorld> worlds;
    public BedwarsChoice choice;
    public KitManager kitManager;

    public static int maxPlayers = 16;
    public static int normPlayers = 8;
    public static int minPlayers = 4;

    public static int RED_TEAM = 0;
    public static int YELLOW_TEAM = 1;
    public static int GREEN_TEAM = 2;
    public static int BLUE_TEAM = 3;

    public BedwarsMinigame(JavaPlugin plugin) {
        this.plugin = plugin;

        ConfigReader conf = new ConfigReader(plugin, "./", "bedwars.yml");
        conf.saveDefaultConfig();
        file = conf.getConfig();

        kitManager = new KitManager((MemorySection) file.get("kits"),new HashMap<>());

        choice = new BedwarsChoice((MemorySection) file.get("choice"));

        worlds = new ArrayList<>();
        Map<String, Object> wmsv = ((MemorySection) file.get("worlds")).getValues(false);
        for (Map.Entry<String, Object> m : wmsv.entrySet())
            worlds.add(new BedwarsWorld(m.getKey(), (MemorySection) m.getValue()));

        processes = new ArrayList<>();

        MainPlugin.me.onDisable.add(()->{
            for (BedwarsProcess p:processes) p.delete();
        });

        Minigames.registerMinigame(this);

        Bukkit.getServer().getPluginManager()
                .registerEvents(this, plugin);
    }

    public void genKitsMenu(Player p) {
        ButtonMenu menu = new ButtonMenu("Меню "+ LegacyColor.GRAY +"китов бедварса",3,plugin);

        int id = (int) MainPlugin.me.player.getPlayer(p).getID();
        String selected = MinigamesTable.getBedwarsSelectedKit(id);

        int i = 0;
        for (KitManager.Kit k:kitManager.kits) {
            menu.add(new ButtonMenu.onClick() {
                @Override
                public boolean run(Player p, ButtonMenu.button b, ClickType ct) {
                    KitManager.Kit kit = kitManager.kits.get(b.x-1);
                    if (!MinigamesTable.getBedwarsHasKits(id).contains(kit.name)) {
                        if (MainPlugin.me.points.getPoints(p, PointsType.BEDWARS) >= kit.cost) {
                            MainPlugin.me.points.minusPoints(p, PointsType.BEDWARS, kit.cost);
                            MinigamesTable.setBedwarsKit(id, kit.name);
                            sendActionBar(p, LegacyColor.DARK_GREEN +"Вы купили кит "+ LegacyColor.GREEN +kit.display_name);
                            genKitsMenu(p);
                            return true;
                        } else {
                            sendActionBar(p, LegacyColor.RED +"У вас не удалось купить кит");
                        }
                    } else {
                        MinigamesTable.setBedwarsKit(id, kit.name);
                        sendActionBar(p, LegacyColor.DARK_GREEN +"Вы купили кит "+ LegacyColor.GREEN +kit.display_name);
                        genKitsMenu(p);
                        return true;
                    }
                    return false;
                }

                @Override
                public boolean run(Player p) {
                    return false;
                }
            },getShulker((selected != null && selected.equals(k.name)) ? Material.LIME_SHULKER_BOX :
                    Material.WHITE_SHULKER_BOX,k.items.getItems()),i+1,1,k.display_name, LegacyColor.AQUA + LegacyColor.BOLD +k.cost+points(p));
            i++;
        }

        menu.open(p);
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent e) {
        Player p = e.getEntity();
        BedwarsProcess pr = getProcess(p);
        if (pr != null) {
            if (pr.started) {
                pr.killPlayer(p);
                Player killer = p.getKiller();
                if (killer != null) {
                    MainPlugin.me.points.plusPoints(killer,PointsType.BEDWARS,2);
                    BedwarsPlayer bp = pr.getPlayer(killer);
                    if (bp != null) bp.kills += 1;
                }
            } else {
                p.teleport(choice.spawn.toLocation(pr.choice_world));
            }
        }
    }

    @EventHandler
    public void onRespawn(PlayerRespawnEvent e) {
        Player p = e.getPlayer();
        BedwarsProcess pr = getProcess(p);
        if (pr != null) {
            if (pr.started) {
                for (BedwarsTeam t : pr.teams) {
                    for (BedwarsPlayer pl : t.players) {
                        if (pl.uuid.equals(p.getUniqueId())) {
                            e.setRespawnLocation(t.island.spawn.toLocation(pr.game_world));
                        }
                    }
                }
            } else {
                e.setRespawnLocation(choice.spawn.toLocation(pr.choice_world));
            }
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        Player p = e.getPlayer();
        BedwarsProcess pr = getProcess(p);
        if (pr != null) pr.quit(p,true);
    }

    @EventHandler
    public void onWorldTP(WorldPreTeleportEvent e) {
        Player pl = e.getPlayer();
        BedwarsProcess p = getProcess(pl);
        if (p != null) {
            if (!p.started || p.getPlayer(pl) != null && p.getPlayer(pl).dead) p.quit(pl,false);
            else if (p.getPlayer(pl) != null && !p.getPlayer(pl).dead) {p.killPlayer(pl); p.quit(pl,false);}
        }
    }

    @EventHandler
    public void onWorkChange(VillagerCareerChangeEvent e) {
        if (getProcess(e.getEntity().getWorld()) != null) {
            if (e.getProfession().equals(Villager.Profession.NONE)) {
                e.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onCraft(CraftItemEvent e) {
        Player p = (Player) e.getWhoClicked();
        BedwarsProcess pr = getProcess(p);
        if (pr != null) e.setCancelled(true);
    }

    @EventHandler
    public void onBreak(BlockBreakEvent e) {
        Player p = e.getPlayer();
        BedwarsProcess pr = getProcess(p);
        if (pr != null) {
            Material m = e.getBlock().getType();

            int bi = -1;
            if (m.equals(Material.RED_BED)) bi = 0;
            if (m.equals(Material.YELLOW_BED)) bi = 1;
            if (m.equals(Material.LIME_BED)) bi = 2;
            if (m.equals(Material.BLUE_BED)) bi = 3;

            if (bi != -1) {
                for (int i = 0; i < pr.teams.size(); i++) {
                    BedwarsTeam t = pr.teams.get(i);
                    if (bi == i) {
                        boolean cu = false;
                        for (BedwarsPlayer pl : t.players) {
                            if (pl.uuid.equals(p.getUniqueId())) {
                                e.setCancelled(true);

                                sendError(p,"чо самый умный");
                                cu = true;
                                break;
                            }
                        }

                        if (!cu) {
                            t.have_bed = false;
                            for (BedwarsPlayer pl:pr.getPlayersNonLeft()) {
                                if (!t.players.contains(pl)) {
                                    pl.player.sendTitle(LegacyColor.DARK_RED + "Кровать " + List.of(
                                                    LegacyColor.RED +"Красных", LegacyColor.YELLOW +"Желтых",
                                                    LegacyColor.GREEN +"Зеленых", LegacyColor.BLUE +"Синих").get(i)
                                                    + LegacyColor.DARK_RED + " сломана!",
                                            LegacyColor.GOLD +"Теперь они не смогут воздраждаться!",30,120,30);
                                } else {
                                    pl.player.sendTitle(LegacyColor.DARK_RED + "Ваша кровать сломана!",
                                            LegacyColor.GOLD +"Теперь вы не сможете воздраждаться!",30,120,30);
                                }
                                e.setDropItems(false);
                                MainPlugin.me.scoreboard.update(pl.player);
                            }
                        }
                    }
                }
            } else {
                Material k = e.getBlock().getLocation().add(0,1,0).getBlock().getType();
                if (k.equals(Material.RED_BED) ||
                        k.equals(Material.YELLOW_BED) ||
                        k.equals(Material.LIME_BED) ||
                        k.equals(Material.BLUE_BED) ||
                        m.equals(Material.ENDER_CHEST) ||
                        m.equals(Material.CHEST)) {
                    e.setCancelled(true);
                    sendError(p,"чо самый умный");
                }
            }
        }
    }

    @EventHandler
    public void onDamage(EntityDamageByEntityEvent e) {
        if (e.getDamager() instanceof Player) {
            Player p = (Player) e.getDamager();
            BedwarsProcess pr = getProcess(p);
            if (pr != null) {
                if (!pr.started || e.getEntity().getType().equals(EntityType.VILLAGER) ||
                        (e.getEntity() instanceof Player && pr.getTeam((Player)e.getEntity()).equals(pr.getTeam(p)))) {
                    e.setCancelled(true);
                }
            }
        }
    }

    @EventHandler(priority = EventPriority.LOW)
    public void onChat(PlayerChatEvent e) {
        Player p = e.getPlayer();
        BedwarsProcess pr = getProcess(p);
        if (pr != null) {
            if (pr.started) {
                String msg = e.getRawMessage();
                if (!msg.startsWith("!")) {
                    List<Player> n = e.getRecipients();
                    for (Player pl : e.getRecipients())
                        if (!pr.getTeam(pl).equals(pr.getTeam(p)))
                            n.remove(pl);
                    e.setRecipients(n);
                }
            }
        }
    }

    @EventHandler
    public void onPlace(BlockPlaceEvent e) {
        Player p = e.getPlayer();
        BedwarsProcess pr = getProcess(p);
        if (pr != null) {
            if (pr.started) {
                if (e.getBlock().getType().equals(Material.TNT)) {
                    e.getBlockPlaced().setType(Material.AIR);
                    e.getBlock().getWorld().spawnEntity(e.getBlock().getLocation(),EntityType.TNT);
                }
            }
        }
    }

    @EventHandler
    public void onBreak(BlockBurnEvent e) {
        BedwarsProcess pr = getProcess(e.getBlock().getLocation().getWorld());
        if (pr != null) {
            if (e.getBlock().getBlockData() instanceof Bed) {
                e.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onBreak(EntityExplodeEvent e) {
        BedwarsProcess pr = getProcess(e.getEntity().getLocation().getWorld());
        if (pr != null) {
            e.blockList().removeIf((Block b) -> b.getBlockData() instanceof Bed);
        }
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent e) {
        Player p = e.getPlayer();
        BedwarsProcess pr = getProcess(p);
        if (pr != null) {
            if (pr.started) {
                if (e.getHand() != null && e.getHand().equals(EquipmentSlot.HAND)) {
                    if (e.getItem() != null && e.getItem().getType().equals(Material.FIRE_CHARGE)) {
                        e.setCancelled(true);
                        PlayerInventory inv = p.getInventory();
                        ItemStack item = inv.getItemInMainHand();
                        if (item.getType().equals(Material.FIRE_CHARGE)) {
                            if (item.getAmount() == 1) {
                                inv.setItemInMainHand(null);
                            } else {
                                item.setAmount(item.getAmount()-1);
                                inv.setItemInMainHand(item);
                            }
                            p.getWorld().spawn(p.getEyeLocation(), Fireball.class, (Fireball b) -> {
                                b.setShooter(p);
                                b.setDirection(p.getLocation().getDirection());
                            });
                        }
                    }
                }
            }
        }
    }

    @EventHandler
    public void onMove(PlayerMoveEvent e) {
        Player p = e.getPlayer();
        BedwarsProcess pr = getProcess(p);
        if (pr != null) {
            if (!pr.started) {
                int fi = -1;
                for (int i = 0; i < pr.teams.size(); i++) {
                    boolean b = false;
                    for (BedwarsPlayer pl : pr.teams.get(i).players) {
                        if (pl.uuid.equals(p.getUniqueId())) {
                            b = true;
                            break;
                        }
                    }
                    if (b) {
                        fi = i;
                        break;
                    }
                }

                int ti = choice.getTeam(e.getTo());

                if (ti != fi) {
                    if (fi != -1) pr.teams.get(fi).removePlayer(p);
                    if (ti == -1) {
                        for (int i = 0; i < pr.teams.size(); i++) {
                            if (pr.teams.get(i).players.size() == 0) {
                                ti = i;
                                break;
                            }
                        }
                    }
                    pr.teams.get(ti).addPlayer(p);
                    MainPlugin.me.scoreboard.update(p);
                }
            }
        }
    }

    public BedwarsProcess getProcess(World w) {
        for (BedwarsProcess sp : processes)
            if (sp.getWorldUUID().equals(w.getUID()))
                return sp;
        return null;
    }

    public BedwarsProcess getProcess(Player p) {
        for (BedwarsProcess sp : processes) {
            for (BedwarsPlayer pl : sp.getPlayers()) {
                if (pl.isLeft()) return null;
                if (pl.uuid.equals(p.getUniqueId())) {
                    return sp;
                }
            }
        }
        return null;
    }

    @Override
    public String getName() {
        return "bedwars";
    }

    @Override
    public boolean joinPlayer(Player p) {
        if (Minigames.inMinigame(p)) return false;

        for (BedwarsProcess pr:processes)
            if (pr.joinPlayer(p))
                return true;

        BedwarsProcess pr = new BedwarsProcess(this,
                worlds.get(randint(0,worlds.size()-1)));
        processes.add(pr);
        return pr.joinPlayer(p);
    }

    @Override
    public boolean joinToFriend(Player player, Player friend) {
        if (Minigames.inMinigame(player)) return false;
        BedwarsProcess process = getProcess(friend);
        if (process != null) return process.joinPlayer(player);
        return false;
    }

    @Override
    public boolean quitToHub(Player player) {
        BedwarsProcess process = getProcess(player);
        if (process != null) {
            if (process.getPlayer(player).isDead() ||
                    !process.isStarted() ||
                    process.isFinished()) {
                process.quit(player, true);
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean hasPlayer(Player player) {
        return getProcess(player) != null && getProcess(player).getPlayer(player) != null && !getProcess(player).getPlayer(player).isLeft();
    }

    @Override
    public ScoreMenu updateScoreboard(Player p, ScoreMenu scoreboard) {
        BedwarsProcess process = getProcess(p);

        scoreboard.set(LegacyColor.GRAY + "Бедварс");
        scoreboard.set("");
        scoreboard.set(LegacyColor.GOLD + "Ранг: " + LegacyColor.WHITE + MainPlugin.me.points.getRankSymbol(MainPlugin.me.points.getRank(p, PointsType.BEDWARS)));
        scoreboard.set(LegacyColor.DARK_AQUA + "Жетоны: " + LegacyColor.AQUA + MainPlugin.me.points.getPoints(p, PointsType.BEDWARS)+points(p));
        scoreboard.set("");

        int ni = -1;
        int k = 0;
        for (BedwarsTeam t:process.teams) {
            for (BedwarsPlayer pl:t.players) {
                if (pl.uuid.equals(p.getUniqueId())) {
                    ni = k;
                    break;
                }
            }
            if (ni != -1)
                break;
            k++;
        }

        List<String> wc = List.of(
                LegacyColor.RED, LegacyColor.YELLOW,
                LegacyColor.GREEN, LegacyColor.BLUE);

        List<String> ws = List.of(
                "Красная","Желтая",
                "Зеленая","Синяя");

        scoreboard.set("");
        scoreboard.set("Команда:");
        scoreboard.set(wc.get(ni)+ws.get(ni));
        scoreboard.set("");

        if (process.started) {
            for (int i = 0; i < process.teams.size(); i++) {
                BedwarsTeam t = process.teams.get(i);
                String y = " ■ ";
                if (!t.have_bed) y = " x ";
                if (!t.dead) {
                    scoreboard.set(wc.get(i) + y + ws.get(i) + ": " + t.players.size());
                } else {
                    scoreboard.set(LegacyColor.GRAY + LegacyColor.STRIKETHROUGH + y + ws.get(i) + ": " + t.players.size());
                }
            }
        } else {
            scoreboard.set(LegacyColor.YELLOW + process.getPlayers().size() + LegacyColor.GOLD + " / " +
                    LegacyColor.YELLOW + BedwarsMinigame.maxPlayers + LegacyColor.GOLD + " игроков");
            scoreboard.set("");
            scoreboard.set(LegacyColor.GRAY + "Выйти в хаб: /hub");
        }

        return scoreboard;
    }

    @Override
    public void sendMenu(Player player) {
        ButtonMenu menu = new ButtonMenu("Меню "+ LegacyColor.GRAY +"бедварса",3,plugin);

        menu.add((p) -> {
            BedwarsProcess pin = getProcess(p);
            if (pin.finished||!pin.started) {
                pin.quit(p,true);
            } else {
                sendError(p,"нет");
            }
            return true;
        },new ItemStack(Material.NETHER_STAR),4,1,
        LegacyColor.YELLOW +"Хаб", LegacyColor.GOLD +"Телепортироваться в хаб");

        menu.add((p) -> {
            BedwarsProcess pin = getProcess(p);
            if (!pin.started && pin.wait_time != -1) {
                if (p.hasPermission("mainplugin.start_minigame")) {
                    pin.start();
                } else if (MainPlugin.me.points.getPoints(p, PointsType.BEDWARS) >= 5){
                    MainPlugin.me.points.minusPoints(p, PointsType.BEDWARS, 5);
                    pin.start();
                } else {
                    SendLog.sendError(p, "У вас недостаточно жетонов для запуска "+
                            focus("("+ LegacyColor.AQUA + LegacyColor.BOLD +"5"+ LegacyColor.RESET +points(player)+ LegacyColor.DARK_RED + LegacyColor.BOLD +")"));
                    MainPlugin.sendSgAD(p, "Запуск игр бесплатен для ");
                }
            } else {
                SendLog.sendError(p, "Вы не можете запустить игру сейчас");
            }
            return true;
        }, CustomTextures.me.getCustomIcon(player, Material.EMERALD, "skip"), 1, 1,
        LegacyColor.GREEN + "Запустить игру"+ LegacyColor.GRAY +" - "+ LegacyColor.AQUA + LegacyColor.BOLD +"5"+points(player));

        menu.add((p) -> {
            genKitsMenu(p);
            return true;
        }, new ItemStack(Material.GOLDEN_APPLE),
        7, 1, LegacyColor.GOLD +"Киты");

        menu.open(player);
    }

    @Override
    public int getMaxProcessOnline() {
        int max = 0;
        for (BedwarsProcess process : processes) {
            if (!process.isStarted()) continue;
            int now = process.getPlayers(true, false).size();
            if (now > max) max = now;
        }
        return max;
    }

    @Override
    public int getTotalOnline() {
        int online = 0;
        for (BedwarsProcess process : processes) {
            if (!process.isStarted()) continue;
            online += process.getPlayers(true, false).size();
        }
        return online;
    }

    public static ItemStack getShulker(Material type,ItemStack[] items) {
        ItemStack itemStack = new ItemStack(type);
        BlockStateMeta bsm = (BlockStateMeta) itemStack.getItemMeta();
        ShulkerBox box = (ShulkerBox) bsm.getBlockState();
        box.getInventory().setContents(items);
        box.update();
        bsm.setBlockState(box);
        itemStack.setItemMeta(bsm);
        return itemStack;
    }

    public static List<MerchantRecipe> generateMerchants(Map<ItemStack,Map<Material, Integer>> data) {
        List<MerchantRecipe> recipes = new ArrayList<>();
        for (Map.Entry<ItemStack,Map<Material, Integer>> e1 : data.entrySet()) {
            ItemStack item = e1.getKey();
            MerchantRecipe rec = new MerchantRecipe(item,16384);
            for (Map.Entry<Material, Integer> e2 : e1.getValue().entrySet())
                rec.addIngredient(new ItemStack(e2.getKey(), e2.getValue()));
            recipes.add(rec);
        }
        return recipes;
    }

    private static ItemStack coloredLeather(Material m, Color c) {
        ItemStack item = new ItemStack(m);
        LeatherArmorMeta lmeta = (LeatherArmorMeta) item.getItemMeta();
        lmeta.setColor(c);
        item.setItemMeta(lmeta);
        return item;
    }

    private static ItemStack knockbackStick(int level) {
        ItemStack kb = new ItemStack(Material.STICK);
        kb.addUnsafeEnchantment(Enchantment.KNOCKBACK,level);
        return kb;
    }

    public static void generateLeftVillager(Location l, int t) {
        Villager vil = (Villager) l.getWorld().spawnEntity(l, EntityType.VILLAGER);

        vil.setCustomName("Инструменты");

        Color leather = List.of(Color.RED,Color.YELLOW,Color.GREEN,Color.BLUE).get(t);

        List<MerchantRecipe> recipes = generateMerchants(
                new MapBuilder<ItemStack,Map<Material, Integer>>()
                        .put(knockbackStick(1), MapBuilder.of(Material.GOLD_INGOT,1).build())

                        .put(new ItemStack(Material.STONE_SWORD), MapBuilder.of(Material.IRON_INGOT, 3).build())
                        .put(new ItemStack(Material.IRON_SWORD), MapBuilder.of(Material.IRON_INGOT, 10).put(Material.GOLD_INGOT, 2).build())
                        .put(new ItemStack(Material.DIAMOND_SWORD), MapBuilder.of(Material.EMERALD, 1).put(Material.GOLD_INGOT, 5).build())

                        .put(new ItemStack(Material.STONE_AXE), MapBuilder.of(Material.IRON_INGOT, 2).build())
                        .put(new ItemStack(Material.IRON_AXE), MapBuilder.of(Material.IRON_INGOT, 9).put(Material.GOLD_INGOT, 3).build())
                        .put(new ItemStack(Material.DIAMOND_AXE), MapBuilder.of(Material.GOLD_INGOT, 5).put(Material.EMERALD, 2).build())

                        .put(new ItemStack(Material.STONE_PICKAXE), MapBuilder.of(Material.IRON_INGOT, 2).build())
                        .put(new ItemStack(Material.IRON_PICKAXE), MapBuilder.of(Material.IRON_INGOT, 9).put(Material.GOLD_INGOT, 3).build())
                        .put(new ItemStack(Material.DIAMOND_PICKAXE), MapBuilder.of(Material.GOLD_INGOT, 5).put(Material.EMERALD, 2).build())

                        .put(new ItemStack(Material.BOW), MapBuilder.of(Material.GOLD_INGOT, 2).build())
                        .put(new ItemStack(Material.ARROW), MapBuilder.of(Material.IRON_INGOT, 1).build())
                        .put(new ItemStack(Material.SHEARS), MapBuilder.of(Material.GOLD_INGOT, 1).build())

                        .put(coloredLeather(Material.LEATHER_HELMET, leather), MapBuilder.of(Material.IRON_INGOT, 1).build())
                        .put(coloredLeather(Material.LEATHER_CHESTPLATE, leather), MapBuilder.of(Material.IRON_INGOT, 2).build())
                        .put(coloredLeather(Material.LEATHER_LEGGINGS, leather), MapBuilder.of(Material.IRON_INGOT, 2).build())
                        .put(coloredLeather(Material.LEATHER_BOOTS, leather), MapBuilder.of(Material.IRON_INGOT, 1).build())

                        .put(new ItemStack(Material.IRON_HELMET), MapBuilder.of(Material.IRON_INGOT, 3).build())
                        .put(new ItemStack(Material.IRON_CHESTPLATE), MapBuilder.of(Material.IRON_INGOT, 4).put(Material.GOLD_INGOT, 2).build())
                        .put(new ItemStack(Material.IRON_LEGGINGS), MapBuilder.of(Material.IRON_INGOT, 4).put(Material.GOLD_INGOT, 2).build())
                        .put(new ItemStack(Material.IRON_BOOTS), MapBuilder.of(Material.IRON_INGOT, 3).build())

                        .put(new ItemStack(Material.DIAMOND_HELMET), MapBuilder.of(Material.GOLD_INGOT, 4).build())
                        .put(new ItemStack(Material.DIAMOND_CHESTPLATE), MapBuilder.of(Material.GOLD_INGOT, 5).put(Material.EMERALD, 2).build())
                        .put(new ItemStack(Material.DIAMOND_LEGGINGS), MapBuilder.of(Material.GOLD_INGOT, 5).put(Material.EMERALD, 2).build())
                        .put(new ItemStack(Material.DIAMOND_BOOTS), MapBuilder.of(Material.GOLD_INGOT, 4).build())

                        .put(new ItemStack(Material.ENDER_PEARL,2), MapBuilder.of(Material.EMERALD, 3).build())
                        .put(new ItemStack(Material.TNT), MapBuilder.of(Material.EMERALD, 4).put(Material.GOLD_INGOT, 6).build())
                        .put(new ItemStack(Material.FIRE_CHARGE), MapBuilder.of(Material.EMERALD, 3).put(Material.GOLD_INGOT, 10).build())
                        .build());

        vil.setProfession(Villager.Profession.LIBRARIAN);
        vil.setRecipes(recipes);
    }

    public static void generateRightVillager(Location l, int t) {
        Villager vil = (Villager) l.getWorld().spawnEntity(l, EntityType.VILLAGER);

        vil.setCustomName("Блоки и еда");

        Material wool = List.of(
                Material.RED_WOOL,
                Material.YELLOW_WOOL,
                Material.GREEN_WOOL,
                Material.BLUE_WOOL).get(t);

        ItemStack potion = new ItemStack(Material.POTION);
        PotionMeta potion_meta = (PotionMeta) potion.getItemMeta();
        potion_meta.setBasePotionData(new PotionData(PotionType.INVISIBILITY));
        potion.setItemMeta(potion_meta);

        List<MerchantRecipe> recipes = generateMerchants(
                new MapBuilder<ItemStack, Map<Material, Integer>>()
                        .put(new ItemStack(wool,4), MapBuilder.of(Material.IRON_INGOT,1).build())
                        .put(new ItemStack(Material.OAK_PLANKS), MapBuilder.of(Material.IRON_INGOT,2).build())
                        .put(new ItemStack(Material.COBBLESTONE), MapBuilder.of(Material.IRON_INGOT,1).build())
                        .put(new ItemStack(Material.GLASS), MapBuilder.of(Material.IRON_INGOT,1).build())
                        .put(new ItemStack(Material.OBSIDIAN), MapBuilder.of(Material.EMERALD,2).build())
                        .put(new ItemStack(Material.POTATO), MapBuilder.of(Material.IRON_INGOT,1).build())
                        .put(new ItemStack(Material.BAKED_POTATO), MapBuilder.of(Material.IRON_INGOT,2).build())
                        .put(new ItemStack(Material.COOKIE), MapBuilder.of(Material.IRON_INGOT,3).build())
                        .put(new ItemStack(Material.BREAD), MapBuilder.of(Material.IRON_INGOT,4).build())
                        .put(new ItemStack(Material.CAKE), MapBuilder.of(Material.IRON_INGOT,5).build())
                        .put(new ItemStack(Material.GOLDEN_CARROT), MapBuilder.of(Material.GOLD_INGOT,1).build())
                        .put(potion, MapBuilder.of(Material.GOLD_INGOT,5).put(Material.EMERALD, 10).build())
                        .build());

        vil.setProfession(Villager.Profession.LIBRARIAN);
        vil.setRecipes(recipes);
    }
}
