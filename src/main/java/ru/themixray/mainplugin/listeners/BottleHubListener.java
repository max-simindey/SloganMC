package ru.themixray.mainplugin.listeners;

import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket;
import org.bukkit.*;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.craftbukkit.v1_21_R5.entity.CraftPlayer;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryMoveItemEvent;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.util.ConfigReader;
import ru.themixray.mainplugin.util.CustomTextures;
import ru.themixray.mainplugin.util.SomeUtil;
import ru.themixray.mainplugin.util.LegacyColor;
import ru.themixray.mainplugin.event.WorldTeleportEvent;

import java.util.*;

public class BottleHubListener implements Listener {
    public JavaPlugin plugin;
    public FileConfiguration file;
    public ConfigReader conf;

    public Map<Location,String> bottles;
    public List<ArmorStand> entities;
    public World hub;

    public Map<UUID,Inventory> inventories;
    public Map<String,Double> add_moneys;

    public BottleHubListener(JavaPlugin plugin) {
        this.plugin = plugin;

        conf = new ConfigReader(plugin,
                "./", "bottles.yml");
        conf.saveDefaultConfig();
        file = conf.getConfig();

        entities = new ArrayList<>();
        bottles = new HashMap<>();
        inventories = new HashMap<>();
        add_moneys = new HashMap<>();

        hub = Bukkit.getWorld("hub");

        for (String c:List.of("red","green","blue","can")) {
            for (String s:file.getStringList(c)) {
                String[] ss = s.split(",");
                bottles.put(new Location(hub,
                                Double.parseDouble(ss[0]),
                                Double.parseDouble(ss[1]),
                                Double.parseDouble(ss[2])),
                        c+"_bottle");
            }
        }

        for (Map.Entry<Location,String> e:bottles.entrySet()) {
            Chunk c = e.getKey().getChunk();
            new BukkitRunnable() {
                public void run() {
                    if (!(c.isLoaded() && c.isEntitiesLoaded())) {
                        this.runTaskLater(plugin, 5);
                        return;
                    }
                    spawn_bottle(e.getKey(), e.getValue());
                }
            }.runTaskLater(plugin,5);
        }

        MainPlugin.me.onDisable.add(()->{
            for (ArmorStand a:entities)
                a.remove();
        });

        plugin.getServer().getPluginManager()
            .registerEvents(this,plugin);
    }

    public void spawn_bottle(Location l,String n) {
        l.setY(l.getY() - 0.2);

        boolean is_spawned = false;
        for (Entity e:l.getWorld().getEntitiesByClasses(ArmorStand.class)){
            if (e.getLocation().distance(l) < 0.25) {
                if (is_spawned) {
                    e.remove();
                } else {
                    is_spawned = true;
                }
            }
        }

        if (!is_spawned) {
            String cit;
            if (!n.equals("blue_bottle") &&
                    SomeUtil.randint(0, 10) == 5)
                cit = "can_bottle";
            else cit = n;

            ArmorStand e = hub.spawn(l,
                    ArmorStand.class,
                    (ArmorStand a) -> {
                        a.setSmall(true);
                        a.setInvisible(true);
                        a.setBasePlate(false);
                        a.setGravity(false);
                        a.getEquipment().setHelmet(CustomTextures.me.setCustomModel(
                                new ItemStack(Material.GLASS_BOTTLE), cit), true);
                    });
            for (Player p : Bukkit.getOnlinePlayers()) {
                if (!MainPlugin.me.resourcepack.hasResourcePack(p)) {
                    ((CraftPlayer) p).getHandle().connection.send(
                            new ClientboundRemoveEntitiesPacket(e.getEntityId()));
                }
            }
            entities.add(e);
        }
    }

    public void open_buyer(Player p) {
        Inventory i = Bukkit.createInventory(null,27,
                MainPlugin.me.resourcepack.hasResourcePack(p) ?
                        CustomTextures.me.getCustomMenu("buyer_menu") :
                        "Скупка бутылок");
        p.openInventory(i);
        inventories.put(p.getUniqueId(),i);
    }

    public boolean is_bottle(ItemStack i) {
        if (i != null && i.getType().equals(Material.GLASS_BOTTLE)) {
            String cit = CustomTextures.me.getCustomModel(i);
            return cit != null && cit.endsWith("_bottle");
        }
        return false;
    }

    @EventHandler
    public void onMoveItem(InventoryMoveItemEvent e) {
        if (inventories.containsValue(e.getDestination())) {
            InventoryHolder holder = e.getSource().getHolder();
            if (holder instanceof Player) {
                if (is_bottle(e.getItem())) return;
                e.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onCloseInventory(InventoryCloseEvent e) {
        Player p = (Player) e.getPlayer();
        if (inventories.containsValue(e.getInventory())) {
            double add_money = 0;
            if (add_moneys.containsKey(p.getName()))
                add_money = add_moneys.get(p.getName());
            for (ItemStack i:e.getInventory().getContents()) {
                if (i != null && !i.getType().isAir()) {
                    if (is_bottle(i)) {
                        String cit = CustomTextures.me.getCustomModel(i);
                        if (cit.equals("red_bottle")) {
                            add_money += 0.2 * i.getAmount();
                        } else if (cit.equals("green_bottle")) {
                            add_money += 0.333 * i.getAmount();
                        } else if (cit.equals("blue_bottle")) {
                            add_money += 5 * i.getAmount();
                        } else if (cit.equals("can_bottle")) {
                            add_money += 1 * i.getAmount();
                        }
                    } else {
                        SomeUtil.giveItem(p, i);
                    }
                }
            }
            int rounded = (int) Math.round(add_money);
            add_moneys.put(p.getName(),add_money-rounded);
            MainPlugin.me.money.getBalance(p.getName()).plus(rounded);
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        inventories.remove(e.getPlayer().getUniqueId());
    }

    @EventHandler
    public void onWorldTP(WorldTeleportEvent e) {
        if (e.getTo() != null && e.getTo().getWorldName().equals("hub")) {
            Player p = e.getPlayer();
            if (!MainPlugin.me.resourcepack.hasResourcePack(p)) {
                for (ArmorStand a : entities) {
                    ((CraftPlayer) p).getHandle().connection.send(
                        new ClientboundRemoveEntitiesPacket(a.getEntityId()));
                }
            }
        }
    }

    public ItemStack get_bottle(String cit) {
        ItemStack item = new ItemStack(Material.GLASS_BOTTLE);
        ItemMeta meta = item.getItemMeta();
        if (cit.equals("red_bottle")) {
            meta.setDisplayName(LegacyColor.RED +"Красная бутылка");
            meta.setLore(List.of(LegacyColor.GRAY +"Редкость:",
                    LegacyColor.UNDERLINE + LegacyColor.BLUE +" Редкая"));
        } else if (cit.equals("green_bottle")) {
            meta.setDisplayName(LegacyColor.GREEN +"Зеленая бутылка");
            meta.setLore(List.of(LegacyColor.GRAY +"Редкость:",
                    LegacyColor.UNDERLINE + LegacyColor.GRAY +" Обычная"));
        } else if (cit.equals("blue_bottle")) {
            meta.setDisplayName(LegacyColor.BLUE +"Синяя бутылка");
            meta.setLore(List.of(LegacyColor.GRAY +"Редкость:",
                    LegacyColor.UNDERLINE + LegacyColor.GOLD +" Легендарная"));
        } else if (cit.equals("can_bottle")) {
            meta.setDisplayName(LegacyColor.BLUE +"Жестяная банка");
            meta.setLore(List.of(LegacyColor.GRAY +"Редкость:",
                    LegacyColor.UNDERLINE + LegacyColor.DARK_PURPLE +" Эпическая"));
        }
        item.setItemMeta(meta);
        return CustomTextures.me.setCustomModel(item,cit);
    }

    @EventHandler
    public void onDamage(EntityDamageByEntityEvent e) {
        if (e.getDamager().getWorld().getName().equals("hub")) {
            if (e.getEntity() instanceof ArmorStand) {
                ArmorStand entity = (ArmorStand) e.getEntity();
                ItemStack helmet = entity.getEquipment().getHelmet().clone();
                String cit = CustomTextures.me.getCustomModel(helmet);
                if (is_bottle(helmet)) {
                    helmet = get_bottle(cit);
                    entity.getLocation().getWorld()
                        .dropItem(entity.getLocation(),helmet);
                    entities.remove(entity);
                    entity.remove();
                    int delay = 20*60*10;
                    if (cit.equals("blue_bottle"))
                        delay = delay * 3;
                    new BukkitRunnable() {
                        public void run() {
                            Location ml = entity.getLocation().add(0,0.2,0);
                            for (Map.Entry<Location,String> v:bottles.entrySet()) {
                                if (v.getKey().distance(ml) < 0.25) {
                                    spawn_bottle(ml,v.getValue());
                                    break;
                                }
                            }
                        }
                    }.runTaskLater(plugin,delay);
                    e.setDamage(0);
                    e.setCancelled(true);

                    if (e.getDamager() instanceof Player) {
                        Player p = (Player) e.getDamager();
                        if (cit.endsWith("_bottle")) {
                            switch (cit) {
                                case "red_bottle" -> MainPlugin.me.quests.progressQuest(p.getName(), "count_red_bottle");
                                case "green_bottle" -> MainPlugin.me.quests.progressQuest(p.getName(), "count_green_bottle");
                                case "can_bottle" -> MainPlugin.me.quests.progressQuest(p.getName(), "count_can_bottle");
                                case "blue_bottle" -> MainPlugin.me.quests.progressQuest(p.getName(), "count_blue_bottle");
                            }
                        }
                    }
                }
            }
        }
    }

    @EventHandler
    public void onPrepareCraft(PrepareItemCraftEvent e) {
        ItemStack[] contents = e.getInventory().getContents();
        List<ItemStack> items = List.of(contents).subList(1,contents.length);
        ItemStack result = e.getInventory().getResult();

        if (result == null) {
            int count = 0;
            for (ItemStack i:items) {
                if (is_bottle(i) && CustomTextures.me.getCustomModel(i).equals("blue_bottle")) {
                    count++;
                }
            }
            if (count == 2) {
                ItemStack i = CustomTextures.me.setCustomModel(new ItemStack(Material.CHORUS_FRUIT),"rich_robax");
                ItemMeta m = i.getItemMeta();
                m.setDisplayName(LegacyColor.GREEN +"Богатый робукс");
                m.setLore(List.of(LegacyColor.DARK_GREEN +"Теперь пантуйтесь"));
                i.setItemMeta(m);
                e.getInventory().setResult(i);
            }
        }
    }

    @EventHandler
    public void onCraft(CraftItemEvent e) {
        ItemStack[] contents = e.getInventory().getContents();
        List<ItemStack> items = List.of(contents).subList(1,contents.length);
        ItemStack result = e.getInventory().getResult();

        if (result == null) {
            int count = 0;
            for (ItemStack i:items) {
                if (is_bottle(i) && CustomTextures.me.getCustomModel(i).equals("blue_bottle")) {
                    count++;
                }
            }
            if (count == 2) {
                ItemStack i = new ItemStack(Material.CHORUS_FRUIT);
                e.getInventory().setResult(CustomTextures.me.setCustomModel(i,"rich_robax"));
            }
        }
    }
}
