package ru.themixray.mainplugin.listeners;

import io.papermc.paper.event.player.PlayerOpenSignEvent;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.Sign;
import org.bukkit.block.data.Openable;
import org.bukkit.configuration.MemorySection;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockFormEvent;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryMoveItemEvent;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.LeatherArmorMeta;
import org.bukkit.loot.LootContext;
import org.bukkit.loot.LootTables;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.event.PlayerSitEvent;
import ru.themixray.mainplugin.util.CustomTextures;
import ru.themixray.mainplugin.util.SomeUtil;

import java.util.*;

public class HubFeaturesListener implements Listener {
    private JavaPlugin plugin;

    public Map<UUID,Inventory> inventories;
    public Map<Material,Integer> fishes;
    public List<Location> spec_allowed;
    public List<Location> pink_scam;
    public Location pozor;
    public Map<Location,String> commands;

    public Map<String,Integer> fishing_luck;
    // k = player_name
    // v = luck 1 - 100

    public HubFeaturesListener(JavaPlugin plugin) {
        this.plugin = plugin;

        inventories = new HashMap<>();
        fishes = new HashMap<>();

        fishes.put(Material.COD, 3);
        fishes.put(Material.SALMON, 4);
        fishes.put(Material.PUFFERFISH, 7);
        fishes.put(Material.TROPICAL_FISH, 10);

        fishing_luck = new HashMap<>();

        World hub = Bukkit.getWorld("hub");

        spec_allowed = new ArrayList<>();
        for (String s:MainPlugin.me.file.
                getStringList("hub_spec.allowed")) {
            String[] ss = s.split(",");
            spec_allowed.add(new Location(hub,
                    Double.parseDouble(ss[0]),
                    Double.parseDouble(ss[1]),
                    Double.parseDouble(ss[2])));
        }

        commands = new HashMap<>();
        for (Map.Entry<String,Object> s:((MemorySection)MainPlugin.me.file.
                get("hub_spec.commands")).getValues(false).entrySet()) {
            String[] ss = s.getKey().split(",");
            commands.put(new Location(hub,
                    Double.parseDouble(ss[0]),
                    Double.parseDouble(ss[1]),
                    Double.parseDouble(ss[2])),
                    (String) s.getValue());
        }

        pink_scam = new ArrayList<>();
        for (String s:MainPlugin.me.file.
                getStringList("hub_spec.pink_scam")) {
            String[] ss = s.split(",");
            pink_scam.add(new Location(hub,
                    Double.parseDouble(ss[0]),
                    Double.parseDouble(ss[1]),
                    Double.parseDouble(ss[2])));
        }

        String[] ss = MainPlugin.me.file.
            getString("hub_spec.pozor").split(",");
        pozor = new Location(hub,
                Double.parseDouble(ss[0]),
                Double.parseDouble(ss[1]),
                Double.parseDouble(ss[2]));

        new BukkitRunnable() {
            public void run() {
                for (Player p:hub.getPlayers()) {
                    Location l = p.getLocation();
                    if (p.getWorld().getName().equals("hub") &&
                            l.getBlockX() == pozor.getBlockX() &&
                            l.getBlockY() == pozor.getBlockY() &&
                            l.getBlockZ() == pozor.getBlockZ()) {
                        p.addPotionEffect(new PotionEffect(PotionEffectType.GLOWING,
                        30,0, false, false, false));
                    }
                }
            }
        }.runTaskTimer(MainPlugin.me, 20, 20);

        plugin.getServer().getPluginManager().registerEvents(this,plugin);
    }

    @EventHandler
    public void onFish(PlayerFishEvent e) {
        Player p = e.getPlayer();

        if (!p.getWorld().getName().equals("hub") ||
            !e.getState().equals(PlayerFishEvent.State.CAUGHT_FISH)) return;

        if (e.getCaught() instanceof Item fish) {
            ItemStack item = fish.getItemStack();

            int luck = fishing_luck.getOrDefault(p.getName(),SomeUtil.randint(1,100));

            List<ItemStack> items = new ArrayList<>();
            Random rand = new Random();
            if (luck > 80) {
                // очень крутой лут
                items.addAll(List.of(new ItemStack(Material.TROPICAL_FISH),new ItemStack(Material.PUFFERFISH)));
                items.addAll(LootTables.FISHING_TREASURE.getLootTable().populateLoot(rand,
                        new LootContext.Builder(fish.getLocation()).luck(luck/100f).killer(p).build()));
            } else if (luck > 60) {
                items.addAll(LootTables.FISHING_FISH.getLootTable().populateLoot(rand,
                    new LootContext.Builder(fish.getLocation()).luck(luck/100f).killer(p).build()));
            } else {
                items.addAll(LootTables.FISHING_JUNK.getLootTable().populateLoot(rand,
                    new LootContext.Builder(fish.getLocation()).luck(luck/100f).killer(p).build()));
            }

            fish.setItemStack(items.get(rand.nextInt(items.size())));

            System.out.println(fish.getItemStack());
            System.out.println(luck);

            luck -= SomeUtil.rand.nextInt(5);
            if (luck < 0) luck = SomeUtil.randint(50,100);
            fishing_luck.put(p.getName(),luck);
        }
    }

    public void openFishBuyer(Player p) {
        Inventory i = Bukkit.createInventory(null,27,
                MainPlugin.me.resourcepack.hasResourcePack(p) ?
                        CustomTextures.me.getCustomMenu("buyer_menu") :
                        "Скупка рыбы");
        p.openInventory(i);
        inventories.put(p.getUniqueId(),i);
    }

    @EventHandler
    public void onSnowball(ProjectileHitEvent e) {
        Entity hitEntity = e.getHitEntity();
        Projectile projectile = e.getEntity();

        if (hitEntity == null) return;
        if (!hitEntity.getWorld().getName().equals("hub")) return;
        if (projectile instanceof Snowball snowball &&
                hitEntity instanceof Player player) {
            player.setVelocity(snowball.getVelocity().multiply(1.5));
        }
    }

    @EventHandler(priority=EventPriority.HIGH)
    public void onSignEdit(PlayerOpenSignEvent e) {
        e.setCancelled(false);
        if (!e.getPlayer().getWorld().getName().equals("hub")) return;
        if (e.getPlayer().isOp() ||
                (e.getPlayer().hasPermission("mainplugin.break_worlds"))) {
            e.getSign().setWaxed(false);
            return;
        }
        Sign b = e.getSign();
        if (!spec_allowed.contains(b.getLocation())) {
            e.setCancelled(true);
            b.setWaxed(true);
        }
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent e) {
        if (!e.getPlayer().getWorld().getName().equals("hub")) return;

        Block b = e.getClickedBlock();

        if (b != null) {
            if (e.getPlayer().isOp() ||
                    (e.getPlayer().hasPermission("mainplugin.break_worlds"))) {
                if (b.getState() instanceof Sign)
                    ((Sign) b.getState()).setWaxed(false);
                return;
            }

            switch (e.getAction()) {
                case PHYSICAL -> {
                    if (!spec_allowed.contains(b.getLocation()))
                        e.setCancelled(true);
                } case RIGHT_CLICK_BLOCK -> {
                    if (!spec_allowed.contains(b.getLocation()))
                        if (b.getBlockData() instanceof Openable &&
                                !b.getType().equals(Material.BARREL))
                            e.setCancelled(true);
                    if (commands.containsKey(b.getLocation()))
                        e.getPlayer().performCommand(commands.get(b.getLocation()));
                }
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onBlockForm(BlockFormEvent e) {
        if (e.getNewState().getType().equals(Material.ICE) &&
                e.getBlock().getWorld().getName().equals("hub"))
            e.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onFood(FoodLevelChangeEvent e) {
        if (!e.getEntity().getWorld().getName().equals("hub")) return;
        if (e.getEntity() instanceof Player) {
            Player p = (Player) e.getEntity();

            int old_fl = p.getFoodLevel();
            int new_fl = e.getFoodLevel();

            if (new_fl > old_fl)
                e.setFoodLevel(20);
            else e.setFoodLevel(18);
            e.setCancelled(false);
        }
    }

    @EventHandler
    public void onMoveItem(InventoryMoveItemEvent e) {
        if (inventories.containsValue(e.getDestination())) {
            InventoryHolder holder = e.getSource().getHolder();
            if (holder instanceof Player) {
                if (fishes.containsKey(e.getItem().getType())) return;
                e.setCancelled(true);
            }
        }
    }

    public boolean containsPinkScam(Location l) {
        for (Location k:pink_scam) {
            if (k.getBlockX() == l.getBlockX() &&
                    k.getBlockY() == l.getBlockY() &&
                    k.getBlockZ() == l.getBlockZ()) {
                return true;
            }
        }
        return false;
    }

    @EventHandler
    public void onSit(PlayerSitEvent e) {
        if (!e.getPlayer().getWorld().getName().equals("hub")) return;
        if (containsPinkScam(e.getLocation())) {
            Player p = e.getPlayer();
            ItemStack item = p.getInventory().getLeggings();
            if (item != null && item.getType().equals(Material.LEATHER_LEGGINGS)) {
                LeatherArmorMeta meta = (LeatherArmorMeta)item.getItemMeta();
                meta.setColor(Color.fromRGB(240,136,168));
                item.setItemMeta(meta);
                p.getInventory().setLeggings(item);
            }
        }
    }

    @EventHandler
    public void onCloseInventory(InventoryCloseEvent e) {
        Player p = (Player) e.getPlayer();
        if (inventories.containsValue(e.getInventory())) {
            int count = 0;
            for (ItemStack i:e.getInventory().getContents()) {
                if (i != null && !i.getType().isAir()) {
                    if (fishes.containsKey(i.getType())) {
                        count += fishes.get(i.getType())*i.getAmount();
                    } else {
                        SomeUtil.giveItem(p, i);
                    }
                }
            }
            MainPlugin.me.money.getBalance(p.getName()).plus(count);
        }
    }
}
