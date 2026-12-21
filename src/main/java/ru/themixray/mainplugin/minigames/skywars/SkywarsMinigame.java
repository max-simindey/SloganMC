package ru.themixray.mainplugin.minigames.skywars;

import org.bukkit.*;
import org.bukkit.block.*;
import org.bukkit.util.Vector;
import org.bukkit.configuration.MemorySection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BlockStateMeta;
import org.bukkit.plugin.java.JavaPlugin;
import ru.themixray.mainplugin.MainPlugin;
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

public class SkywarsMinigame implements Listener, Minigame {
    public JavaPlugin plugin;

    public List<SkywarsProcess> processes;
    public int chestwaittime = 100000;
    public FileConfiguration file;
    public List<SkywarsWorld> worlds;
    public KitManager kitManager;

    public SkywarsMinigame(JavaPlugin plugin) {
        this.plugin = plugin;
        ConfigReader conf = new ConfigReader(plugin, "./", "skywars.yml");
        conf.saveDefaultConfig();
        file = conf.getConfig();

        kitManager = new KitManager((MemorySection) file.get("kits"),new HashMap<>());

        worlds = new ArrayList<>();
        Map<String,Object> wmsv = ((MemorySection)file.get("worlds")).getValues(false);
        for (Map.Entry<String,Object> m:wmsv.entrySet())
            worlds.add(new SkywarsWorld(this, m.getKey(),(MemorySection)m.getValue()));

        processes = new ArrayList<>();

        MainPlugin.me.onDisable.add(()->{
            for (SkywarsProcess p:new ArrayList<>(processes)) p.delete();
        });

        Minigames.registerMinigame(this);

        Bukkit.getServer().getPluginManager()
                .registerEvents(this, plugin);
    }

    public ItemStack getShulker(Material type,ItemStack[] items) {
        ItemStack itemStack = new ItemStack(type);
        BlockStateMeta bsm = (BlockStateMeta) itemStack.getItemMeta();
        ShulkerBox box = (ShulkerBox) bsm.getBlockState();
        box.getInventory().setContents(items);
        box.update();
        bsm.setBlockState(box);
        itemStack.setItemMeta(bsm);
        return itemStack;
    }

    public void genKitsMenu(Player p) {
        ButtonMenu menu = new ButtonMenu("Меню "+ LegacyColor.GRAY +"китов скайварса",3,plugin);

        int id = (int) MainPlugin.me.player.getPlayer(p).getID();
        String selected = MinigamesTable.getSkywarsSelectedKit(id);

        int i = 0;
        for (KitManager.Kit k:kitManager.kits) {
            menu.add(new ButtonMenu.onClick() {
                @Override
                public boolean run(Player p, ButtonMenu.button b, ClickType ct) {
                    KitManager.Kit kit = kitManager.kits.get(b.x-1);
                    if (!MinigamesTable.getSkywarsHasKits(id).contains(kit.name)) {
                        if (MainPlugin.me.points.getPoints(p, PointsType.SKYWARS) >= kit.cost) {
                            MainPlugin.me.points.minusPoints(p, PointsType.SKYWARS, kit.cost);
                            MinigamesTable.setSkywarsKit(id, kit.name);
                            sendActionBar(p, LegacyColor.DARK_GREEN +"Вы купили кит "+ LegacyColor.GREEN +kit.display_name);
                            genKitsMenu(p);
                            return true;
                        } else {
                            sendActionBar(p, LegacyColor.RED +"У вас не удалось купить кит");
                        }
                    } else {
                        MinigamesTable.setSkywarsKit(id, kit.name);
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

        menu.add((g)->{
            sendMenu(g);
            return true;
        }, CustomTextures.me.setCustomModel(new ItemStack(Material.RED_DYE),"no"),
        8,0, LegacyColor.RED +"Назад");

        menu.open(p);
    }

    @EventHandler
    public void onLeave(PlayerQuitEvent e) {
        Player pl = e.getPlayer();
        SkywarsProcess p = getProcess(pl);
        if (p != null) {
            p.quit(pl,true);
        }
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent e) {
        Player pl = e.getEntity();
        SkywarsProcess p = getProcess(pl);
        if (p != null) {
            Player killer = pl.getKiller();
            if (killer != null) {
                MainPlugin.me.points.plusPoints(killer,
                        PointsType.SKYWARS, 2);
                SkywarsPlayer bp = p.getPlayer(killer);
                if (bp != null) bp.kills += 1;
            }
            p.killPlayer(pl);
        }
    }

    @EventHandler
    public void onBreak(BlockBreakEvent e) {
        Block b = e.getBlock();
        Player pl = e.getPlayer();
        SkywarsProcess p = getProcess(pl);
        if (p != null) {
            Location l = b.getLocation();
            if (p.prop.isEnderChest(l) || p.prop.isChest(l)) {
                e.setCancelled(true);
                World w = b.getWorld();
                Inventory inv = ((Chest)b.getState()).getInventory();
                Location dl = l.clone();
                dl.setY(dl.getY()+1.5);
                dl.setZ(dl.getZ()+0.5);
                dl.setX(dl.getX()+0.5);
                for (ItemStack i:inv.getContents())
                    if (i != null)
                        w.dropItem(dl,i);
                inv.clear();
            }
        }
    }

    @EventHandler
    public void onRespawn(PlayerRespawnEvent e) {
        Player pl = e.getPlayer();
        SkywarsProcess p = getProcess(pl);
        if (p != null) {
            e.setRespawnLocation(p.getIsland(pl));
        }
    }

    @EventHandler
    public void onChestOpen(InventoryOpenEvent e) {
        Player pl = (Player) e.getPlayer();
        SkywarsProcess p = getProcess(pl);
        if (p != null) {

            InventoryHolder holder = e.getInventory().getHolder();
            if (holder instanceof Chest) {
                Chest ender = (Chest) holder;
                Location l = ender.getLocation();
                Vector v = l.toVector();
                if (!p.chest_opened.contains(v))
                    p.chest_opened.add(v);

//                if (p.prop.isEnderChest(l)) {
//                    p.redrawEnderChest(ender.getBlock());
//                }
            }
        }
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent e) {
        Player pl = e.getPlayer();
        SkywarsProcess p = getProcess(pl);
        if (p != null) {
            if (e.getAction() == Action.RIGHT_CLICK_BLOCK ||
                    e.getAction() == Action.LEFT_CLICK_BLOCK) {
                Block block = e.getClickedBlock();
                if (block instanceof Chest) {
                    Chest ender = (Chest) block;
                    Location l = ender.getLocation();
                    if (p.prop.isEnderChest(l)) {
//                        p.preRedrawEnderChest(ender.getBlock(),pl);
                        e.setCancelled(false);
                    }
                }
            }
        }
    }

    @EventHandler
    public void onMove(PlayerMoveEvent e) {
        Player pl = e.getPlayer();
        SkywarsProcess p = getProcess(pl);
        if (p != null) {
            if (!p.isStarted()) {
                Location island = p.getIsland(pl);
                if (island.getBlockX() != e.getTo().getBlockX() ||
                        island.getBlockY() != e.getTo().getBlockY() ||
                        island.getBlockZ() != e.getTo().getBlockZ()) {
                    e.setTo(island.clone().add(0.5, 0, 0.5));
                }
            }
        }
    }

    @EventHandler
    public void onChestClose(InventoryCloseEvent e) {
        Player pl = (Player) e.getPlayer();
        SkywarsProcess p = getProcess(pl);
        if (p != null) {
            InventoryHolder holder = e.getInventory().getHolder();
            if (holder instanceof Chest) {
                Chest ender = (Chest) holder;
                Location l = ender.getLocation();
//                if (p.prop.isEnderChest(l)) {
//                    p.redrawEnderChest(ender.getBlock());
//                }
            }
        }
    }

    @EventHandler
    public void onWorldTP(WorldPreTeleportEvent e) {
        Player pl = e.getPlayer();
        SkywarsProcess p = getProcess(pl);
        if (p != null) {
            if (!p.isStarted() || p.getPlayer(pl) != null && p.getPlayer(pl).dead) p.quit(pl,false);
            else if (p.getPlayer(pl) != null && !p.getPlayer(pl).dead) {p.killPlayer(pl); p.quit(pl,false);}
        }
    }

    @Override
    public boolean joinPlayer(Player p) {
        if (Minigames.inMinigame(p) || getProcess(p) != null) return false;

        for (SkywarsProcess sp:processes)
            if (sp.joinPlayer(p))
                return true;

        SkywarsProcess sgp = new SkywarsProcess(this,
                worlds.get(randint(0,worlds.size()-1)));
        sgp.containChests(false);

        processes.add(sgp);
        return sgp.joinPlayer(p);
    }

    public SkywarsProcess getProcess(World w) {
        for (SkywarsProcess s:processes) 
            if (s.getWorld().equals(w))
                return s;
        return null;
    }

    @Override
    public boolean joinToFriend(Player player, Player friend) {
        if (Minigames.inMinigame(player)) return false;
        SkywarsProcess process = getProcess(friend);
        return process != null && process.joinPlayer(player);
    }

    @Override
    public boolean quitToHub(Player player) {
        SkywarsProcess process = getProcess(player);
        if (process != null) {
            process.quitPlayer(player);
            return true;
        }
        return false;
    }

    @Override
    public boolean hasPlayer(Player player) {
        return getProcess(player) != null && getProcess(player).getPlayer(player) != null && !getProcess(player).getPlayer(player).isLeft();
    }

    @Override
    public ScoreMenu updateScoreboard(Player p, ScoreMenu scoreboard) {
        SkywarsProcess process = getProcess(p);

        scoreboard.set(LegacyColor.GRAY + "Скайварс");
        scoreboard.set("");
        scoreboard.set(LegacyColor.GOLD + "Ранг: " + LegacyColor.WHITE + MainPlugin.me.points.getRankSymbol(MainPlugin.me.points.getRank(p, PointsType.SKYWARS)));
        scoreboard.set(LegacyColor.DARK_AQUA + "Жетоны: " + LegacyColor.AQUA + MainPlugin.me.points.getPoints(p, PointsType.SKYWARS)+points(p));
        if (process.started) {
            scoreboard.set(LegacyColor.DARK_RED + "Убийств: " + LegacyColor.RED + process.getPlayer(p).kills);
            scoreboard.set("");
            int c0 = 0;
            for (SkywarsPlayer pl : process.players)
                if (!pl.dead && !pl.left) c0++;
            scoreboard.set(LegacyColor.YELLOW + c0 + LegacyColor.GOLD + " / " +
                    LegacyColor.YELLOW + process.players.size() + LegacyColor.GOLD + " игроков");
        } else {
            scoreboard.set("");
            scoreboard.set(LegacyColor.YELLOW + process.players.size() + LegacyColor.GOLD + " / " +
                    LegacyColor.YELLOW + process.prop.maxPlayers + LegacyColor.GOLD + " игроков");
            scoreboard.set("");
            scoreboard.set(LegacyColor.GRAY + "Выйти в хаб: /hub");
        }
        return scoreboard;
    }

    @Override
    public void sendMenu(Player player) {
        ButtonMenu menu = new ButtonMenu("Меню "+ LegacyColor.GRAY +"скайварса",3,plugin);

        menu.add((p) -> {
            SkywarsProcess pin = getProcess(p);
            if (pin.isFinished()||!pin.isStarted()) {
                pin.quit(p,true);
            } else {
                sendError(p,"нет");
            }
            return true;
        },new ItemStack(Material.NETHER_STAR),4,1,
        LegacyColor.YELLOW +"Хаб", LegacyColor.GOLD +"Телепортироваться в хаб");

        menu.add((p) -> {
            SkywarsProcess pin = getProcess(p);
            if (!pin.started && pin.getPlayersNonLeft().size() >= 2) {
                if (p.hasPermission("mainplugin.start_minigame")) {
                    pin.start();
                } else if (MainPlugin.me.points.getPoints(p, PointsType.SKYWARS) >= 5){
                    MainPlugin.me.points.minusPoints(p, PointsType.SKYWARS, 5);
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

        menu.add((p)->{MainPlugin.me.skywars.genKitsMenu(p);return true;},
                new ItemStack(Material.GOLDEN_APPLE),7,1, LegacyColor.GOLD +"Киты");

        menu.open(player);
    }

    @Override
    public int getMaxProcessOnline() {
        int max = 0;
        for (SkywarsProcess process : processes) {
            if (!process.isStarted()) continue;
            int now = process.getPlayers(true, false).size();
            if (now > max) max = now;
        }
        return max;
    }

    @Override
    public int getTotalOnline() {
        int online = 0;
        for (SkywarsProcess process : processes) {
            if (!process.isStarted()) continue;
            online += process.getPlayers(true, false).size();
        }
        return online;
    }

    @Override
    public String getName() {
        return "skywars";
    }

    public SkywarsProcess getProcess(Player p) {
        for (SkywarsProcess sp:processes)
            for (SkywarsPlayer pl:sp.players)
                if (!pl.left)
                    if (pl.uuid.equals(p.getUniqueId()))
                        return sp;
        return null;
    }
    
    public SkywarsWorld getWorld(String name) {
        for (SkywarsWorld w:worlds) {
            if (w.name.equals(name)) {
                return w;
            }
        }
        return null;
    }

    public List<ItemStack> randomInventory(Inventory inv,
                                List<ChanceItem> items,
                                int min,int max,int rand) {
        List<ItemStack> added = new ArrayList<>();
        inv.clear();
        int count = 0;
        while (count < min) {
            for (int i = 0; i < inv.getSize(); i++) {
                ChanceItem it = items.get(randint(0,items.size()-1));
                if (randint(0, rand) == 0) {
                    if (it.check()) {
                        ItemStack it0 = it.getItem();
                        ItemStack was = inv.getItem(i);
                        if (was == null || was.isEmpty()) {
                            inv.setItem(i, it0);
                            added.add(it0);
                        }
                        count++;
                        if (count == max) {
                            break;
                        }
                    }
                }
            }
        }
        return added;
    }
}
