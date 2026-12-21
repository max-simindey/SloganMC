package ru.themixray.mainplugin.minigames.duels;

import org.bukkit.*;
import org.bukkit.command.Command;
import org.bukkit.configuration.MemorySection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockCanBuildEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.player.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.plugin.java.JavaPlugin;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.minigames.abc.Minigame;
import ru.themixray.mainplugin.minigames.abc.Minigames;
import ru.themixray.mainplugin.minigames.abc.points.PointsType;
import ru.themixray.mainplugin.scoreboard.ScoreMenu;
import ru.themixray.mainplugin.util.*;
import ru.themixray.mainplugin.util.*;
import ru.themixray.mainplugin.event.WorldPreTeleportEvent;
import ru.themixray.mainplugin.util.menu.ButtonMenu;

import java.util.*;

import static ru.themixray.mainplugin.util.Icons.points;
import static ru.themixray.mainplugin.util.SendLog.sendError;
import static ru.themixray.mainplugin.util.SomeUtil.randint;

public class DuelsMinigame implements Listener, Minigame {
    public JavaPlugin plugin;
    public FileConfiguration file;
    public List<DuelsWorld> worlds;
    public List<DuelsProcess> processes;
    public KitManager kits;

    public DuelsMinigame(JavaPlugin plugin) {
        this.plugin = plugin;
        ConfigReader conf = new ConfigReader(plugin,
                "./", "duels.yml");
        conf.saveDefaultConfig();
        file = conf.getConfig();

        worlds = new ArrayList<>();
        Map<String,Object> wmsv = ((MemorySection)file.get("worlds")).getValues(false);
        for (Map.Entry<String,Object> m:wmsv.entrySet())
            worlds.add(new DuelsWorld(m.getKey(),(MemorySection)m.getValue()));

        kits = new KitManager((MemorySection)file.get("kits"),new HashMap<>());

        processes = new ArrayList<>();

        new DuelCommand(plugin);

        MainPlugin.me.onDisable.add(()->{
            for (DuelsProcess p:new ArrayList<>(processes)) p.delete();
        });

        Minigames.registerMinigame(this);

        Bukkit.getServer().getPluginManager()
                .registerEvents(this, plugin);
    }

    @EventHandler
    public void onCmd(PlayerCommandPreprocessEvent e) {
        Player pl = e.getPlayer();
        DuelsProcess p = getProcess(pl);
        if (p != null) {
            Command cmd = plugin.getCommand("sit");
            List<String> sitcmds = new ArrayList<>();
            sitcmds.add("/" + cmd.getLabel());
            for (String a : cmd.getAliases()) sitcmds.add("/" + a);
            for (String m : sitcmds)
                if (e.getMessage().startsWith(m))
                    e.setCancelled(true);
        }
    }

    @EventHandler
    public void onLeave(PlayerQuitEvent e) {
        Player pl = e.getPlayer();
        DuelsProcess p = getProcess(pl);
        if (p != null) {
            p.quit(pl,true);
        }
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent e) {
        Player pl = e.getEntity();
        DuelsProcess p = getProcess(pl);
        if (p != null) {
            if (p.getStarted()) {
                p.death(pl);
            }
        }
    }

    @EventHandler
    public void onWorldTP(WorldPreTeleportEvent e) {
        Player pl = e.getPlayer();
        DuelsProcess p = getProcess(pl);
        if (p != null) {p.quit(pl,true);}
    }

    @EventHandler
    public void onFood(FoodLevelChangeEvent e) {
        Player pl = (Player)e.getEntity();
        DuelsProcess p = getProcess(pl);
        if (p != null && !p.getStarted()) e.setCancelled(true);
    }

    @EventHandler
    public void onDamage(EntityDamageEvent e) {
        if (e.getEntity() instanceof Player) {
            Player pl = (Player) e.getEntity();
            DuelsProcess p = getProcess(pl);
            if (p != null && !p.getStarted() && !e.getCause().equals(
                    EntityDamageEvent.DamageCause.VOID))
                e.setCancelled(true);
        }
    }

    @EventHandler
    public void onMove(PlayerMoveEvent e) {
        Player pl = e.getPlayer();
        DuelsProcess p = getProcess(pl);
        if (p != null && !p.getStarted())
            if (e.getTo().getY() < 249)
                e.setTo(new Location(e.getTo().getWorld(),0.5,
                        252-(e.getTo().getY()-249),0.5,
                        e.getTo().getYaw(),e.getTo().getPitch()));
    }

    @EventHandler
    public void onBreak(BlockBreakEvent e) {
        Player pl = e.getPlayer();
        DuelsProcess p = getProcess(pl);
        if (p != null && !p.getStarted())
            e.setCancelled(true);
    }

    @EventHandler
    public void onPlace(BlockCanBuildEvent e) {
        Player pl = e.getPlayer();
        DuelsProcess p = getProcess(pl);
        if (p != null && !p.getStarted()) e.setBuildable(false);
    }

    @EventHandler
    public void onExp(PlayerExpChangeEvent e) {
        Player pl = e.getPlayer();
        DuelsProcess p = getProcess(pl);
        if (p != null) e.setAmount(0);
    }

    public void create(Player p, boolean hide, KitManager.Kit kit) {
        DuelsProcess exists = getProcess(p);
        if (exists != null) return;
        DuelsWorld prop = worlds.get(randint(0,worlds.size()-1));
        DuelsProcess sgp = new DuelsProcess(this, prop,kit,hide);
        processes.add(sgp);
        sgp.join(p);
    }

    public void join(Player p, DuelsProcess process) {
        process.join(p);
    }

    public DuelsProcess getProcess(World w) {
        for (DuelsProcess s:processes) {
            if (s.getWorld().equals(w))
                return s;
        }
        return null;
    }

    public void genDuelsCallMainMenu(Player player) {
        ButtonMenu menu = new ButtonMenu("Меню "+ LegacyColor.GRAY +"Вызова",6,plugin);

        menu.add((p) -> false,new ItemStack(Material.GRAY_STAINED_GLASS_PANE),0,0, LegacyColor.GRAY +"Пусто");
        menu.add((p) -> false,new ItemStack(Material.GRAY_STAINED_GLASS_PANE),1,0, LegacyColor.GRAY +"Пусто");
        menu.add((p) -> false,new ItemStack(Material.GRAY_STAINED_GLASS_PANE),2,0, LegacyColor.GRAY +"Пусто");
        menu.add((p) -> false,new ItemStack(Material.GRAY_STAINED_GLASS_PANE),3,0, LegacyColor.GRAY +"Пусто");
        menu.add((p) -> false,new ItemStack(Material.GRAY_STAINED_GLASS_PANE),4,0, LegacyColor.GRAY +"Пусто");
        menu.add((p) -> false,new ItemStack(Material.GRAY_STAINED_GLASS_PANE),5,0, LegacyColor.GRAY +"Пусто");
        menu.add((p) -> false,new ItemStack(Material.GRAY_STAINED_GLASS_PANE),6,0, LegacyColor.GRAY +"Пусто");
        menu.add((p) -> false,new ItemStack(Material.GRAY_STAINED_GLASS_PANE),7,0, LegacyColor.GRAY +"Пусто");

        menu.add((p)->{
                    MainPlugin.me.menu.genDuelsHubMainMenu(p);
                    return true;
                }, CustomTextures.me.setCustomModel(
                        new ItemStack(Material.RED_DYE),"no"),
                8,0, LegacyColor.RED +"Назад");

        int i = 0;
        for (Player to:Bukkit.getWorld("duels_hub").getPlayers()) {
            ItemStack skull = new ItemStack(Material.PLAYER_HEAD);
            SkullMeta skullmeta = (SkullMeta) skull.getItemMeta();
            skullmeta.setOwningPlayer(to);
            skull.setItemMeta(skullmeta);
            menu.add(new ButtonMenu.onClick() {
                         public boolean run(Player p) {
                             return true;
                         }
                         public boolean run(Player p, ButtonMenu.button b, ClickType ct) {
                             String n = b.item.getItemMeta().getDisplayName().substring(2);
                             p.performCommand("duel call "+n);
                             return true;
                         }
                     }, skull, i / 5, 1+i - (i / 5) * 5,
                    LegacyColor.GREEN + to.getName(),
                    LegacyColor.DARK_GREEN + "Вызвать на дуэль");
            i++;
        }

        menu.open(player);
    }

    public void genDuelsQueueMainMenu(Player player) {
        ButtonMenu menu = new ButtonMenu("Меню "+ LegacyColor.GRAY +"очереди",6,plugin);

        menu.add((p) -> false,new ItemStack(Material.GRAY_STAINED_GLASS_PANE),0,0, LegacyColor.GRAY +"Пусто");
        menu.add((p) -> false,new ItemStack(Material.GRAY_STAINED_GLASS_PANE),1,0, LegacyColor.GRAY +"Пусто");
        menu.add((p) -> false,new ItemStack(Material.GRAY_STAINED_GLASS_PANE),2,0, LegacyColor.GRAY +"Пусто");
        menu.add((p) -> false,new ItemStack(Material.GRAY_STAINED_GLASS_PANE),3,0, LegacyColor.GRAY +"Пусто");
        menu.add((p) -> false,new ItemStack(Material.GRAY_STAINED_GLASS_PANE),4,0, LegacyColor.GRAY +"Пусто");
        menu.add((p) -> false,new ItemStack(Material.GRAY_STAINED_GLASS_PANE),5,0, LegacyColor.GRAY +"Пусто");
        menu.add((p) -> false,new ItemStack(Material.GRAY_STAINED_GLASS_PANE),6,0, LegacyColor.GRAY +"Пусто");
        menu.add((p) -> false,new ItemStack(Material.GRAY_STAINED_GLASS_PANE),7,0, LegacyColor.GRAY +"Пусто");

        menu.add((p)->{
                    MainPlugin.me.menu.genDuelsHubMainMenu(p);
                    return true;
                }, CustomTextures.me.setCustomModel(
                        new ItemStack(Material.RED_DYE),"no"),
                8,0, LegacyColor.RED +"Назад");

        int i = 0;
        for (DuelsProcess to:getQueue()) {
            Player top = to.players.get(0).getPlayer();
            ItemStack skull = new ItemStack(Material.PLAYER_HEAD);
            SkullMeta skullmeta = (SkullMeta) skull.getItemMeta();
            skullmeta.setOwningPlayer(top);
            skull.setItemMeta(skullmeta);
            menu.add(new ButtonMenu.onClick() {
                         public boolean run(Player p) {
                             return true;
                         }
                         public boolean run(Player p, ButtonMenu.button b, ClickType ct) {
                             String n = b.item.getItemMeta().getDisplayName().substring(2);
                             for (DuelsProcess to:processes) {
                                 Player top = to.players.get(0).getPlayer();
                                 if (top.getName().equals(n)) {
                                     to.join(p);
                                     return true;
                                 }
                             }
                             return true;
                         }
                     }, skull, i / 9, 1+i - (i / 9) * 5,
                    LegacyColor.GREEN + top.getName(),
                    LegacyColor.DARK_GREEN + to.kit.display_name);
            i++;
        }

        menu.open(player);
    }

    public void genDuelsCreateMainMenu(Player player) {
        ButtonMenu menu = new ButtonMenu("Меню "+ LegacyColor.GRAY +"дуэли",3,plugin);

        menu.add((p) -> {
                    create(player,false,kits.getKit("classic"));
                    return true;
                }, SomeUtil.enchantedItem(new ItemStack(Material.NETHERITE_HELMET)),1,1,
                LegacyColor.WHITE +"Классик",
                LegacyColor.GRAY +"Незеритка, 1 тотем, для классик пвп");

        menu.add((p) -> {
                    create(player,false,kits.getKit("noob"));
                    return true;
                },new ItemStack(Material.WOODEN_SWORD),2,1,
                LegacyColor.WHITE +"Бомжик",
                LegacyColor.GRAY +"Кожанка, меч и яблоки");


        menu.add((p) -> {
                    create(player,false,kits.getKit("normal"));
                    return true;
                },SomeUtil.enchantedItem(new ItemStack(Material.DIAMOND_HELMET)),3,1,
                LegacyColor.WHITE +"Нормал",
                LegacyColor.GRAY +"Алмазка, меч и геплы");

        menu.add((p) -> {
                    create(player,false,kits.getKit("crystal"));
                    return true;
                },new ItemStack(Material.END_CRYSTAL),4,1,
                LegacyColor.WHITE +"Кристаллы-якори",
                LegacyColor.GRAY +"Кристалл-пвп");

        menu.add((p) -> {
                    create(player,false,kits.getKit("combo"));
                    return true;
                },new ItemStack(Material.DIAMOND_BOOTS),5,1,
                LegacyColor.WHITE +"Комбо",
                LegacyColor.GRAY +"Кожанка и алмазка, сами решайте как пвпшится");

        menu.add((p) -> {
                    create(player,false,
                            kits.getKit(List.of("classic","noob",
                                    "normal","crystal","combo").get(SomeUtil.randint(0,4))));
                    return true;
                }, CustomTextures.me.setCustomModel(new ItemStack(Material.BLACK_DYE),"question"),7,1,
                LegacyColor.WHITE +"Рандом кит",
                LegacyColor.GRAY +"Рандомный кит из этих всех");

        menu.add((p)->{
                    MainPlugin.me.menu.genDuelsHubMainMenu(p);
                    return true;
                }, CustomTextures.me.setCustomModel(
                        new ItemStack(Material.RED_DYE),"no"),
                8,0, LegacyColor.RED +"Назад");

        menu.open(player);
    }
    
    public List<DuelsProcess> getQueue() {
        List<DuelsProcess> queue = new ArrayList<>();
        for (DuelsProcess process : processes)
            if (!process.getStarted() && process.players.size() == 1 && !process.hide)
                queue.add(process);
        return queue;
    }

    @Override
    public boolean joinPlayer(Player player) {
        if (Minigames.inMinigame(player)) return false;
        return SomeUtil.randelem(getQueue()).joinPlayer(player);
    }

    @Override
    public boolean joinToFriend(Player player, Player friend) {
        if (Minigames.inMinigame(player)) return false;

        DuelsProcess process = getProcess(friend);
        return process != null && process.joinPlayer(player);
    }

    @Override
    public boolean quitToHub(Player player) {
        DuelsProcess process = getProcess(player);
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
        DuelsProcess process = getProcess(p);

        scoreboard.set(LegacyColor.GRAY + "Дуэль");
        scoreboard.set("");
        scoreboard.set(LegacyColor.GOLD + "Ранг: " + LegacyColor.WHITE + MainPlugin.me.points.getRankSymbol(MainPlugin.me.points.getRank(p, PointsType.DUELS)));
        scoreboard.set(LegacyColor.DARK_AQUA + "Жетоны: " + LegacyColor.AQUA + MainPlugin.me.points.getPoints(p, PointsType.DUELS)+points(p));
        scoreboard.set("");
        scoreboard.set(LegacyColor.DARK_GREEN + "Кит: "+ LegacyColor.GREEN +process.kit.display_name);
        if (!process.getStarted()) {
            scoreboard.set("");
            scoreboard.set(LegacyColor.GRAY + "Выйти в хаб: /hub");
        }

        return scoreboard;
    }

    @Override
    public void sendMenu(Player player) {
        ButtonMenu menu = new ButtonMenu("Меню "+ LegacyColor.GRAY +"дуэли",3,plugin);

        menu.add((p) -> {
                    DuelsProcess pin = getProcess(p);
                    if (pin.getFinished()||!pin.getStarted()) { pin.quit(p,true); } else { sendError(p,"нет"); }
                    return true;
                },new ItemStack(Material.NETHER_STAR),4,1,
                LegacyColor.YELLOW +"Хаб", LegacyColor.GOLD +"Телепортироваться в хаб");

        menu.open(player);
    }

    @Override
    public int getMaxProcessOnline() {
        int max = 0;
        for (DuelsProcess process : processes) {
            if (!process.isStarted()) continue;
            int now = process.getPlayers(true, false).size();
            if (now > max) max = now;
        }
        return max;
    }

    @Override
    public int getTotalOnline() {
        int online = 0;
        for (DuelsProcess process : processes) {
            if (!process.isStarted()) continue;
            online += process.getPlayers(true, false).size();
        }
        return online;
    }

    @Override
    public String getName() {
        return "duels";
    }

    public DuelsProcess getProcess(Player p) {
        for (DuelsProcess sp:processes)
            for (DuelsPlayer pl:sp.players)
                if (pl.getPlayer().equals(p))
                    return sp;
        return null;
    }
}
