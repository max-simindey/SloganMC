package ru.themixray.mainplugin.minigames.hidenseek;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.events.*;
import com.comphenix.protocol.wrappers.BlockPosition;
import com.comphenix.protocol.wrappers.WrappedBlockData;
import com.destroystokyo.paper.event.player.PlayerPostRespawnEvent;
import com.xxmicloxx.NoteBlockAPI.model.*;
import io.papermc.paper.event.packet.PlayerChunkLoadEvent;
import io.papermc.paper.event.player.PlayerFlowerPotManipulateEvent;
import org.bukkit.*;
import org.bukkit.block.data.Openable;
import org.bukkit.command.Command;
import org.bukkit.configuration.MemorySection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.*;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockCanBuildEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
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

import static ru.themixray.mainplugin.util.Icons.money;
import static ru.themixray.mainplugin.util.Icons.points;
import static ru.themixray.mainplugin.util.SendLog.focus;
import static ru.themixray.mainplugin.util.SendLog.sendError;
import static ru.themixray.mainplugin.util.SomeUtil.randint;

public class HidenseekMinigame implements Listener, Minigame {
    public JavaPlugin plugin;
    public FileConfiguration file;
    public List<HidenseekWorld> worlds;
    public List<HidenseekProcess> processes;
    public List<Material> default_blocks;
    public Song[] songs;

    public HidenseekMinigame(JavaPlugin plugin) {
        this.plugin = plugin;
        ConfigReader conf = new ConfigReader(plugin,
                "./", "hidenseek.yml");
        conf.saveDefaultConfig();
        file = conf.getConfig();

        worlds = new ArrayList<>();
        Map<String,Object> wmsv = file.getValues(false);
        for (Map.Entry<String,Object> m:wmsv.entrySet())
            worlds.add(new HidenseekWorld(m.getKey(),(MemorySection)m.getValue()));

        processes = new ArrayList<>();

        default_blocks = List.of(
                Material.BARREL,
                Material.BEEHIVE,
                Material.CAULDRON,
                Material.STONECUTTER,
                Material.BLAST_FURNACE,
                Material.CRAFTING_TABLE,
                Material.STONE_BRICKS,
                Material.POLISHED_BLACKSTONE_BRICKS,
                Material.AMETHYST_BLOCK,
                Material.DIAMOND_BLOCK);

        MainPlugin.manager.addPacketListener(new PacketAdapter(plugin,
                ListenerPriority.NORMAL, PacketType.Play.Server.BLOCK_CHANGE) {
            @Override
            public void onPacketSending(PacketEvent e) {
                PacketContainer packet = e.getPacket();
                Player player = e.getPlayer();

                if (e.getPacketType() == PacketType.Play.Server.BLOCK_CHANGE) {
                    BlockPosition pos = packet.getBlockPositionModifier().readSafely(0);
                    if (pos == null) return;
                    WrappedBlockData b = packet.getBlockData().readSafely(0);
                    if (b == null) return;

                    HidenseekProcess p = getProcess(player);
                    if (p != null) {
                        HidenseekPlayer hp = p.getPlayer(player);
                        for (HidenseekPlayer pl : p.getHidingNonLeft()) {
                            if (pl.hiding != null) {
                                if (!hp.player.getName().equals(pl.player.getName()) &&
                                        pl.hiding.attached && pl.hiding.block != null &&
                                        pl.hiding.block.getBlockX() == pos.getX() &&
                                        pl.hiding.block.getBlockY() == pos.getY() &&
                                        pl.hiding.block.getBlockZ() == pos.getZ() &&
                                        !pl.hiding.blockdata.getMaterial().equals(b.getType())) {
                                    packet.getBlockData().write(0,WrappedBlockData.createData(pl.hiding.blockdata));
                                    e.setPacket(packet);
                                    return;
                                }
                            }
                        }
                    }
                }
            }
        });

        Minigames.registerMinigame(this);

        MainPlugin.me.onDisable.add(()->{
            for (HidenseekProcess p:new ArrayList<>(processes)) p.delete();
        });

        songs = MainPlugin.me.tntrun.songs;

        Bukkit.getServer().getPluginManager()
                .registerEvents(this, plugin);
    }

    @EventHandler
    public void onCmd(PlayerCommandPreprocessEvent e) {
        Player pl = e.getPlayer();
        HidenseekProcess p = getProcess(pl);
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
        HidenseekProcess p = getProcess(pl);
        if (p != null) {
            p.quit(pl,true);
        }
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent e) {
        Player pl = e.getEntity();
        HidenseekProcess p = getProcess(pl);
        if (p != null) {
            p.killPlayer(pl);
            e.setShouldDropExperience(false);
            e.getDrops().clear();
            Player killer = pl.getKiller();
            if (killer != null) {
                MainPlugin.me.points.plusPoints(killer,
                        PointsType.HIDENSEEK, 20);
                setGlowing(killer.getInventory(), killer);
                setSpeed(killer.getInventory(), killer);
                HidenseekPlayer bp = p.getPlayer(killer);
                if (bp != null) bp.kills += 1;
            }
        }
    }

    @EventHandler
    public void onRespawn(PlayerRespawnEvent e) {
        Player pl = e.getPlayer();
        HidenseekProcess p = getProcess(pl);
        if (p != null) {
            Location l = p.prop.pos.toLocation(p.world);
            l.setYaw(90);
            e.setRespawnLocation(l);
        }
    }

    @EventHandler
    public void onPostRespawn(PlayerPostRespawnEvent e) {
        Player pl = e.getPlayer();
        HidenseekProcess p = getProcess(pl);
        if (p != null) {
            if (p.getPlayer(pl).seeker) {
                setSpeed(pl.getInventory(),pl);
                setGlowing(pl.getInventory(),pl);
                SomeUtil.giveItem(pl,
                    new ItemStack(Material.IRON_SWORD),
                    new ItemStack(Material.SPYGLASS));
            }
        }
    }

    @EventHandler
    public void onFood(FoodLevelChangeEvent e) {
        Player pl = (Player)e.getEntity();
        HidenseekProcess p = getProcess(pl);
        if (p != null) {
            e.setCancelled(true);
        }
    }

    @EventHandler
    public void onDamage(EntityDamageByEntityEvent e) {
        if (e.getDamager() instanceof Player) {
            Player pl = (Player) e.getDamager();
            HidenseekProcess p = getProcess(pl);
            if (p != null) {
                if (p.seek_started && p.getPlayer(pl).seeker &&
                        pl.getInventory().getItemInMainHand()
                        .getType().equals(Material.IRON_SWORD)) {
                    if (e.getEntity() instanceof Player &&
                        !p.getPlayer((Player)e.getEntity()).seeker) {
                        e.setDamage(4);
                        return;
                    } else if (e.getEntity().getType().equals(EntityType.SLIME)) {
                        e.setCancelled(true);
                        for (HidenseekPlayer k:p.getHidingNonLeft()) {
                            if (k.hiding != null) {
                                if (k.hiding.hitbox != null &&
                                        k.hiding.hitbox.getEntityId()
                                        == e.getEntity().getEntityId()) {
                                    k.player.damage(4,pl);
                                    return;
                                }
                            }
                        }
                    }
                }
                e.setCancelled(true);
            }
        }
    }

    public boolean isSpeed(ItemStack item) {
        return item != null && item.getItemMeta() != null && item.getItemMeta().getDisplayName().equals(
                LegacyColor.WHITE + "Скорость" + LegacyColor.GRAY + " - " + LegacyColor.AQUA + LegacyColor.BOLD +"30"+points())
                && item.getType().equals(Material.FEATHER);
    }

    public void setSpeed(PlayerInventory inv, Player p) {
        ItemStack speed;
        int balance = MainPlugin.me.points.getPoints(p, PointsType.HIDENSEEK);
        if (balance >= 30) {
            speed = new ItemStack(Material.FEATHER);
            ItemMeta meta = speed.getItemMeta();
            meta.setDisplayName(LegacyColor.WHITE + "Скорость" + LegacyColor.GRAY + " - " + LegacyColor.AQUA + LegacyColor.BOLD +"30"+points());
            speed.setItemMeta(meta);
        } else {
            speed = new ItemStack(Material.BARRIER);
            ItemMeta meta = speed.getItemMeta();
            meta.setDisplayName(LegacyColor.RED + "Скорость" + LegacyColor.GRAY + " - " + LegacyColor.AQUA + LegacyColor.BOLD +"30"+points());
            speed.setItemMeta(meta);
        }

        inv.setItem(0,speed);
    }

    public boolean isGlowing(ItemStack item) {
        return item != null && item.getItemMeta() != null && item.getItemMeta().getDisplayName().equals(
                LegacyColor.WHITE + "Свечение" + LegacyColor.GRAY + " - " + LegacyColor.AQUA + LegacyColor.BOLD +"50"+points())
                && item.getType().equals(Material.NETHER_STAR);
    }

    public void setGlowing(PlayerInventory inv, Player p) {
        HidenseekProcess pr = getProcess(p);

        ItemStack speed;
        int balance = MainPlugin.me.points.getPoints(p, PointsType.HIDENSEEK);
        if (balance >= 50 && pr.can_use_glowing) {
            speed = new ItemStack(Material.NETHER_STAR);
            ItemMeta meta = speed.getItemMeta();
            meta.setDisplayName(LegacyColor.WHITE + "Свечение" + LegacyColor.GRAY + " - " + LegacyColor.AQUA + LegacyColor.BOLD +"50"+points());
            speed.setItemMeta(meta);
        } else {
            speed = new ItemStack(Material.BARRIER);
            ItemMeta meta = speed.getItemMeta();
            meta.setDisplayName(LegacyColor.RED + "Свечение" + LegacyColor.GRAY + " - " + LegacyColor.AQUA + LegacyColor.BOLD +"50"+points());
            speed.setItemMeta(meta);
        }

        inv.setItem(1,speed);
    }

    @EventHandler
    public void onDamage(EntityDamageEvent e) {
        if (e.getEntity() instanceof Player) {
            Player pl = (Player) e.getEntity();
            HidenseekProcess p = getProcess(pl);
            if (p != null) {
                if (!e.getCause().equals(EntityDamageEvent.DamageCause.ENTITY_ATTACK) &&
                        !e.getCause().equals(EntityDamageEvent.DamageCause.VOID)) {
                    e.setCancelled(true);
                }
            }
        } else {
            HidenseekProcess p = getProcess(e.getEntity().getWorld());
            if (p != null) {
                if (!e.getCause().equals(EntityDamageEvent.DamageCause.VOID)) {
                    e.setCancelled(true);
                }
            }
        }
    }

    @EventHandler
    public void onBreak(BlockBreakEvent e) {
        Player pl = e.getPlayer();
        HidenseekProcess p = getProcess(pl);
        if (p != null) e.setCancelled(true);
    }

    @EventHandler
    public void onPlace(BlockCanBuildEvent e) {
        Player pl = e.getPlayer();
        HidenseekProcess p = getProcess(pl);
        if (p != null) e.setBuildable(false);
    }

    @EventHandler
    public void onWorldTP(WorldPreTeleportEvent e) {
        Player pl = e.getPlayer();
        HidenseekProcess p = getProcess(pl);
        if (p != null) {
            if (!p.getStarted() || (p.getPlayer(pl) != null && p.getPlayer(pl).dead)) p.quit(pl, false);
            else if (p.getPlayer(pl) != null && !p.getPlayer(pl).dead) {p.killPlayer(pl); p.quit(pl,false);}
        }
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent e) {
        Player pl = e.getPlayer();
        HidenseekProcess p = getProcess(pl);
        if (p != null) {
            HidenseekPlayer pk = p.getPlayer(pl);
            if (p.seek_started) {
                if (isSpeed(e.getItem()) && pl.getCooldown(Material.FEATHER) <= 0) {
                    MainPlugin.me.points.minusPoints(pl, PointsType.HIDENSEEK, 30);
                    if (pk.seeker) {
                        pl.addPotionEffect(new PotionEffect(PotionEffectType.SPEED,400,2,false,false,false));
                        pl.setCooldown(Material.FEATHER,400);
                        setGlowing(pl.getInventory(),pl);
                    } else {
                        pl.addPotionEffect(new PotionEffect(PotionEffectType.SPEED,200,3,false,false,false));
                        pl.setCooldown(Material.FEATHER,600);
                    }
                    setSpeed(pl.getInventory(),pl);
                }
                if (isGlowing(e.getItem()) && pl.getCooldown(Material.NETHER_STAR) <= 0) {
                    MainPlugin.me.points.minusPoints(pl, PointsType.HIDENSEEK, 50);
                    List<HidenseekPlayer> was_attached = new ArrayList<>();
                    for (HidenseekPlayer ple:p.getHidingNonLeft()) {
                        if (ple.hiding != null) {
                            if (ple.hiding.attached) {
                                ple.hiding.unattach();
                                was_attached.add(ple);
                            }
                            ple.hiding.fall.setGlowing(true);
                        }
                    }
                    new BukkitRunnable() {
                        public void run() {
                            for (HidenseekPlayer ple:p.getHidingNonLeft()) {
                                if (ple.hiding != null) {
                                    ple.hiding.fall.setGlowing(false);
                                }
                            }
                            for (HidenseekPlayer ple:was_attached) {
                                if (ple.hiding != null) {
                                    if (ple.hiding.canAttach(ple.player.getLocation()))
                                        ple.hiding.attach(ple.player.getLocation());
                                }
                            }
                        }
                    }.runTaskLater(plugin,40);
                    pl.setCooldown(Material.NETHER_STAR,20*60);
                    setSpeed(pl.getInventory(),pl);
                    setGlowing(pl.getInventory(),pl);
                }
            }
            if (e.getClickedBlock() != null) {
                if (pk.seeker) {
                    for (HidenseekPlayer k : p.getHidingNonLeft()) {
                        if (!k.seeker && k.hiding != null) {
                            if (k.hiding.block != null &&
                                    k.hiding.block.getBlock().getLocation().getBlockX() == e.getClickedBlock().getX() &&
                                    k.hiding.block.getBlock().getLocation().getBlockY() == e.getClickedBlock().getY() &&
                                    k.hiding.block.getBlock().getLocation().getBlockZ() == e.getClickedBlock().getZ() &&
                                    k.hiding.block.getWorld().getName().equals(e.getClickedBlock().getWorld().getName())) {
                                if (e.getAction().isLeftClick()) k.player.damage(4,pl);
                                return;
                            }
                        }
                    }
                } else if (pk.hiding != null && e.getAction().equals(Action.RIGHT_CLICK_BLOCK)) {
                    if (e.getItem() != null && e.getItem().getType().equals(Material.FIREWORK_ROCKET)) {
                        MainPlugin.me.points.plusPoints(pk.player, PointsType.HIDENSEEK, 1);
                        setSpeed(pk.player.getInventory(),pk.player);
                    } else if ((SomeUtil.isCube(e.getClickedBlock()) ||
                            List.of(Material.CAULDRON,Material.WATER_CAULDRON,
                                    Material.LAVA_CAULDRON,Material.LAVA_CAULDRON,
                                    Material.STONECUTTER,Material.COMPOSTER,
                                    Material.BREWING_STAND,Material.STONECUTTER,
                                    Material.FLOWER_POT,Material.CAKE)
                                    .contains(e.getClickedBlock().getType())) &&
                                    !List.of(Material.AIR,Material.BARRIER)
                                            .contains(e.getClickedBlock().getType())) {
                        pk.hiding.setMaterial(e.getClickedBlock().getBlockData());
                    }
                }
                if (e.getItem() == null || !e.getItem().getType().equals(Material.FIREWORK_ROCKET))
                    if (!(e.getClickedBlock().getBlockData() instanceof Openable))
                        e.setUseInteractedBlock(Event.Result.DENY);
            } else if (e.getAction().equals(Action.RIGHT_CLICK_AIR)) {
                if (!pk.seeker) {
                    if (e.getItem() != null && e.getItem().getType().equals(Material.FIREWORK_ROCKET)) {
                        e.getPlayer().getWorld().spawn(e.getPlayer().getLocation(), Firework.class);
                        ItemStack i = e.getItem().clone();
                        i.setAmount(i.getAmount()-1);
                        if (i.getAmount() == 0) i = new ItemStack(Material.AIR);
                        e.getPlayer().getInventory().setItem(e.getHand(),i);
                        MainPlugin.me.points.plusPoints(pk.player, PointsType.HIDENSEEK, 1);
                        setSpeed(pk.player.getInventory(),pk.player);
                    }
                }
            }
        }
    }


    @EventHandler
    public void onFlowerPot(PlayerFlowerPotManipulateEvent e) {
        Player pl = e.getPlayer();
        HidenseekProcess p = getProcess(pl);
        if (p != null) {
            e.setCancelled(true);
        }
    }

    @EventHandler
    public void onChunkPlayer(PlayerChunkLoadEvent e) {
        Player pl = e.getPlayer();
        HidenseekProcess p = getProcess(pl);
        if (p != null) {
            Chunk c = e.getChunk();
            for (HidenseekPlayer h:p.getHidingNonLeft()) {
                if (h.hiding != null) {
                    if (h.player.getChunk().equals(c)) {
                        h.hiding.sendPackets(pl);
                    }
                }
            }
        }
    }

    @EventHandler
    public void onMove(PlayerMoveEvent e) {
        Player pl = e.getPlayer();
        HidenseekProcess p = getProcess(pl);
        if (p != null) {
            HidenseekPlayer h = p.getPlayer(pl);
            if (h != null) {
                if (!h.seeker && h.hiding != null) {
                    if (!e.getFrom().toVector().equals(e.getTo().toVector())) {
                        if (e.getTo().getX() < p.prop.min.getX() ||
                            e.getTo().getY() < p.prop.min.getY() ||
                            e.getTo().getZ() < p.prop.min.getZ() ||
                            e.getTo().getX() > p.prop.max.getX() ||
                            e.getTo().getY() > p.prop.max.getY() ||
                            e.getTo().getZ() > p.prop.max.getZ()) {
                            e.setCancelled(true);
                            return;
                        }
                        if (h.hiding.attached)
                            h.hiding.unattach();
                        h.hiding.moveEntity(e.getTo());

                        if (h.hiding.attach_task != null) {
                            h.hiding.attach_task.cancel();
                            h.hiding.attach_task = null;
                        }

                        h.hiding.attach_task = new BukkitRunnable() {
                            public void run() {
                                if (h.hiding == null) return;
                                if (h.hiding.canAttach(e.getTo()))
                                    h.hiding.attach(e.getTo());
                            }
                        }.runTaskLater(plugin, 30);
                    }
                } else if (h.seeker && !p.seek_started) {
                    if (!e.getFrom().toVector().equals(e.getTo().toVector())) {
                        e.setCancelled(true);
                    }
                }
            }
        }
    }

    @EventHandler
    public void onItemMove(InventoryDragEvent e) {
        Player pl = (Player) e.getWhoClicked();
        HidenseekProcess p = getProcess(pl);
        if (p != null) {
            if (p.started) {
                if (isSpeed(e.getOldCursor()) || isGlowing(e.getOldCursor()) || e.getOldCursor().getType().equals(Material.BARRIER)) e.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onItemClick(InventoryClickEvent e) {
        Player pl = (Player) e.getWhoClicked();
        HidenseekProcess p = getProcess(pl);
        if (p != null) {
            if (p.started) {
                if (e.getCurrentItem() == null ||
                        isSpeed(e.getCurrentItem()) ||
                        isGlowing(e.getCurrentItem()) ||
                        e.getCurrentItem().getType().equals(Material.BARRIER))
                    e.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onItemDrop(PlayerDropItemEvent e) {
        Player pl = e.getPlayer();
        HidenseekProcess p = getProcess(pl);
        if (p != null) {
            if (p.started) {
                if (isSpeed(e.getItemDrop().getItemStack()) ||
                        isGlowing(e.getItemDrop().getItemStack()) ||
                        e.getItemDrop().getItemStack().getType()
                                .equals(Material.BARRIER))
                    e.setCancelled(true);
            }
        }
    }

    @Override
    public boolean joinPlayer(Player p) {
        if (Minigames.inMinigame(p) || getProcess(p) != null) return false;

        for (HidenseekProcess sp:processes)
            if (sp.joinPlayer(p))
                return true;

        HidenseekProcess sgp = new HidenseekProcess(this,
                worlds.get(randint(0,worlds.size()-1)));
        processes.add(sgp);
        return sgp.joinPlayer(p);
    }

    public HidenseekProcess getProcess(World w) {
        for (HidenseekProcess s:processes) 
            if (s.getWorld().equals(w))
                return s;
        return null;
    }

    @Override
    public boolean joinToFriend(Player player, Player friend) {
        if (Minigames.inMinigame(player)) return false;

        HidenseekProcess process = getProcess(friend);
        return process != null && process.joinPlayer(player);
    }

    @Override
    public boolean quitToHub(Player player) {
        HidenseekProcess process = getProcess(player);
        if (process != null){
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
        HidenseekProcess process = getProcess(p);

        scoreboard.set(LegacyColor.GRAY + "Прятки");
        scoreboard.set("");
        scoreboard.set(LegacyColor.GOLD + "Ранг: " + LegacyColor.WHITE + MainPlugin.me.points.getRankSymbol(MainPlugin.me.points.getRank(p, PointsType.HIDENSEEK)));
        scoreboard.set(LegacyColor.DARK_AQUA + "Жетоны: " + LegacyColor.AQUA + MainPlugin.me.points.getPoints(p, PointsType.HIDENSEEK)+points(p));
        scoreboard.set("");
        if (process.started) {
            int hc = 0;
            int sc = 0;
            for (HidenseekPlayer pl : process.players) {
                if (!pl.dead && !pl.left) {
                    if (pl.seeker) sc++;
                    else hc++;
                }
            }
            if (process.seek_started) {
                scoreboard.set(LegacyColor.GREEN +"Ищите!");
            } else {
                scoreboard.set(LegacyColor.YELLOW +"Прячьтесь!");
            }
            scoreboard.set("");
            HidenseekPlayer pl = process.getPlayer(p);
            if (pl.seeker) {
                scoreboard.set(LegacyColor.DARK_GREEN + "Ты" + LegacyColor.GREEN + " хантер");
            } else {
                scoreboard.set(LegacyColor.DARK_GREEN + "Ты" + LegacyColor.GREEN + " блок");
            }
            scoreboard.set(LegacyColor.GOLD + "Блоки: "+ LegacyColor.YELLOW +hc);
            scoreboard.set(LegacyColor.DARK_AQUA + "Хантеры: "+ LegacyColor.AQUA +sc);
        } else {
            scoreboard.set(LegacyColor.YELLOW + process.players.size() + LegacyColor.GOLD + " / " +
                    LegacyColor.YELLOW + process.prop.maxPlayers + LegacyColor.GOLD + " игроков");
            scoreboard.set("");
            scoreboard.set(LegacyColor.GRAY + "Выйти в хаб: /hub");
        }

        return scoreboard;
    }

    @Override
    public void sendMenu(Player player) {
        ButtonMenu menu = new ButtonMenu("Меню "+ LegacyColor.GRAY +"пряток",3,plugin);

        menu.add((p) -> {
                    HidenseekProcess pin = getProcess(p);
                    if (pin.finished || !pin.started) {
                        pin.quit(p,true);
                    } else {
                        sendError(p,"нет");
                    }
                    return true;
                },new ItemStack(Material.NETHER_STAR),4,1,
                LegacyColor.YELLOW +"Хаб", LegacyColor.GOLD +"Телепортироваться в хаб");

        menu.add((p) -> {
            HidenseekProcess pin = getProcess(p);
            if (!pin.started && pin.getPlayersNonLeft().size() >= 2) {
                if (p.hasPermission("mainplugin.start_minigame")) {
                    pin.start();
                } else if (MainPlugin.me.points.getPoints(p, PointsType.HIDENSEEK) >= 5){
                    MainPlugin.me.points.minusPoints(p, PointsType.HIDENSEEK, 5);
                    pin.start();
                } else {
                    SendLog.sendError(p, "У вас недостаточно жетонов для запуска "+
                            focus("("+ LegacyColor.AQUA + LegacyColor.BOLD +"5"+ LegacyColor.RESET +points(player)+ LegacyColor.DARK_RED + LegacyColor.BOLD +")"));
                    MainPlugin.sendSgAD(p, "Запуск игр бесплатен для ");
                }
            } else {
                SendLog.sendError(p, "Вы не можете запустить игру сейчас");
            }
            SendLog.sendError(p, "У вас недостаточно жетонов для запуска "+focus("(5"+points(player)+")"));
            return true;
        }, CustomTextures.me.getCustomIcon(player, Material.EMERALD, "skip"), 1, 1,
        LegacyColor.GREEN + "Запустить игру"+ LegacyColor.GRAY +" - "+ LegacyColor.AQUA + LegacyColor.BOLD +"5"+points(player));

        menu.open(player);
    }

    @Override
    public int getMaxProcessOnline() {
        int max = 0;
        for (HidenseekProcess process : processes) {
            if (!process.isStarted()) continue;
            int now = process.getPlayers(true, false).size();
            if (now > max) max = now;
        }
        return max;
    }

    @Override
    public int getTotalOnline() {
        int online = 0;
        for (HidenseekProcess process : processes) {
            if (!process.isStarted()) continue;
            online += process.getPlayers(true, false).size();
        }
        return online;
    }

    @Override
    public String getName() {
        return "hidenseek";
    }

    public HidenseekProcess getProcess(Player p) {
        for (HidenseekProcess sp:processes)
            for (HidenseekPlayer pl:sp.players)
                if (!pl.left)
                    if (pl.uuid.equals(p.getUniqueId()))
                        return sp;
        return null;
    }
}
