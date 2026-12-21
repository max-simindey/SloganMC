package ru.themixray.mainplugin.everyday;

import de.tr7zw.nbtapi.NBTItem;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Rotation;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.ItemFrame;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.CauldronLevelChangeEvent;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.money.MoneyBalance;
import ru.themixray.mainplugin.util.CustomTextures;
import ru.themixray.mainplugin.util.SomeUtil;
import ru.themixray.mainplugin.util.LegacyColor;
import ru.themixray.mainplugin.util.menu.ButtonMenu;

import java.util.*;

import static ru.themixray.mainplugin.util.Icons.money;

public class GraffitiListener implements Listener {
    public JavaPlugin plugin;
    public String[] sprays;
    public Map<String,String> graffiti;
    public Map<String,String> gif_graffiti;
    public List<Entity> frames = new ArrayList<>();
    public List<String> timeout = new ArrayList<>();

    public GraffitiListener(JavaPlugin plugin) {
        this.plugin = plugin;

        sprays = new String[] {
            "red_spray",
            "green_spray",
            "blue_spray",
            "purple_spray"};

        graffiti = new HashMap<>();
        gif_graffiti = new HashMap<>();

        for (Map.Entry<String, String> en : ((Map<String, String>) CustomTextures.me.getConf().get("graffiti")).entrySet()) {
            if (en.getKey().startsWith("graffiti_")) {
                graffiti.put(en.getKey(), en.getValue());
            } else if (en.getKey().startsWith("gif_graffiti_")) {
                gif_graffiti.put(en.getKey(), en.getValue());
            }
        }

        MainPlugin.me.onDisable.add(()->{
            for (Entity i:frames) i.remove();
        });

        plugin.getServer().getPluginManager().registerEvents(this,plugin);
    }

    public ItemStack getViewSpray() {
        return getViewSpray(sprays[SomeUtil.randint(0,sprays.length-1)]);
    }

    public ItemStack getViewSpray(String type) {
        ItemStack item = CustomTextures.me.setCustomModel(new ItemStack(Material.STONE_PICKAXE),type);
        ItemMeta meta = item.getItemMeta();
        if (type.equals("red_spray")) meta.setDisplayName(LegacyColor.RED +"Красный баллончик");
        if (type.equals("green_spray")) meta.setDisplayName(LegacyColor.GREEN +"Зеленый баллончик");
        if (type.equals("blue_spray")) meta.setDisplayName(LegacyColor.BLUE +"Синий баллончик");
        if (type.equals("purple_spray")) meta.setDisplayName(LegacyColor.DARK_PURPLE +"Фиолетовый баллончик");
        if (type.equals("gold_spray")) meta.setDisplayName(LegacyColor.GOLD +"Золотой баллончик");
        item.setItemMeta(meta);
        return item;
    }

    public ItemStack getSpray() {
        String type = sprays[SomeUtil.randint(0,sprays.length-1)];
        String gr = (String)(graffiti.keySet().toArray()[SomeUtil.randint(0,graffiti.size()-1)]);
        return getSpray(type,gr);
    }

    public ItemStack getSpray(String type) {
        String gr;
        if (!type.equals("gold_spray")) gr = (String)(graffiti.keySet().toArray()[SomeUtil.randint(0,graffiti.size()-1)]);
        else gr = (String)(gif_graffiti.keySet().toArray()[SomeUtil.randint(0,gif_graffiti.size()-1)]);
        return getSpray(type,gr);
    }

    public ItemStack getSpray(String type,String gr) {
        ItemStack item = getViewSpray(type);
        ItemMeta meta = item.getItemMeta();
        if (!type.equals("gold_spray")) meta.setLore(List.of(LegacyColor.GRAY +"Рисунок:", LegacyColor.GRAY +" "+graffiti.get(gr)));
        else meta.setLore(List.of(LegacyColor.GRAY +"Рисунок:", LegacyColor.GRAY +" "+gif_graffiti.get(gr)));
        item.setItemMeta(meta);
        NBTItem nmsItem = new NBTItem(item);
        nmsItem.setString("GraffitiType",gr);
        return setSprayDamage(nmsItem.getItem(),0);
    }

    public String getGraffitiType(ItemStack item) {
        NBTItem nmsItem = new NBTItem(item);
        return nmsItem.getString("GraffitiType");
    }

    public ItemStack setSprayDamage(ItemStack item,double d) {
        Damageable meta = (Damageable) item.getItemMeta();
        meta.setDamage((int)((1-d)*item.getType().getMaxDurability()));
        item.setItemMeta(meta);
        return item;
    }

    public double getSprayDamage(ItemStack item) {
        Damageable meta = (Damageable) item.getItemMeta();
        return 1-(meta.getDamage()/131d);
    }

    public boolean isSpray(ItemStack item) {
        if (item != null && item.getType().equals(Material.STONE_PICKAXE)) {
            List<String> l = new ArrayList<>(List.of(sprays));
            l.add("gold_spray");
            if (l.contains(CustomTextures.me.getCustomModel(item))) {
                return true;
            }
        }
        return false;
    }

    public Rotation getRotation(float yaw) {
        if (yaw > 135 || yaw < -135) return Rotation.NONE;
        else if (yaw < -45) return Rotation.CLOCKWISE;
        else if (yaw < 45 && yaw > -45) return Rotation.FLIPPED;
        else if (yaw > 45) return Rotation.COUNTER_CLOCKWISE;
        return Rotation.NONE;
    }

    public void genSellerMenu(Player player) {
        ButtonMenu menu = new ButtonMenu("Продавец "+ LegacyColor.GRAY +"спреев",3,plugin);

        menu.add((p) -> {
            MoneyBalance b = MainPlugin.me.money.getBalance(p.getName());
            if (b.count >= 100) {
                b.minus(100);
                SomeUtil.giveItem(player, getSpray("red_spray"));
                return true;
            }
            return false;
        },getViewSpray("red_spray"),2,1,
            LegacyColor.RED +"Красный баллончик", LegacyColor.GOLD + LegacyColor.BOLD +"100"+money(player));

        menu.add((p) -> {
            MoneyBalance b = MainPlugin.me.money.getBalance(p.getName());
            if (b.count >= 100) {
                b.minus(100);
                SomeUtil.giveItem(player, getSpray("green_spray"));
                return true;
            }
            return false;
        },getViewSpray("green_spray"),3,1,
        LegacyColor.GREEN +"Зеленый баллончик", LegacyColor.GOLD + LegacyColor.BOLD +"100"+money(player));

        menu.add((p) -> {
            MoneyBalance b = MainPlugin.me.money.getBalance(p.getName());
            if (b.count >= 100) {
                b.minus(100);
                SomeUtil.giveItem(player, getSpray("blue_spray"));
                return true;
            }
            return false;
        },getViewSpray("blue_spray"),4,1,
        LegacyColor.BLUE +"Синий баллончик", LegacyColor.GOLD + LegacyColor.BOLD +"100"+money(player));

        menu.add((p) -> {
            MoneyBalance b = MainPlugin.me.money.getBalance(p.getName());
            if (b.count >= 100) {
                b.minus(100);
                SomeUtil.giveItem(player, getSpray("purple_spray"));
                return true;
            }
            return false;
        },getViewSpray("purple_spray"),5,1,
        LegacyColor.DARK_PURPLE +"Фиолетовый баллончик", LegacyColor.GOLD + LegacyColor.BOLD +"100"+money(player));

        menu.add((p) -> {
            MoneyBalance b = MainPlugin.me.money.getBalance(p.getName());
            if (b.count >= 300) {
                b.minus(300);
                SomeUtil.giveItem(player, getSpray("gold_spray"));
                return true;
            }
            return false;
        },getViewSpray("gold_spray"),6,1,
        LegacyColor.GOLD +"Золотой баллончик", LegacyColor.GOLD + LegacyColor.BOLD +"300"+money(player));

        menu.open(player);
    }

    @EventHandler
    public void onCauldron(CauldronLevelChangeEvent e) {
        if (e.getBlock().getWorld().getName().equals("hub")) {
            new BukkitRunnable() {
                public void run() {
                    e.getBlock().setType(Material.LAVA_CAULDRON);
                }
            }.runTaskLater(plugin,10);
            new BukkitRunnable() {
                public void run() {
                    e.getBlock().setType(Material.CAULDRON);
                }
            }.runTaskLater(plugin,20);
        }
    }

    @EventHandler
    public void onPrepareCraft(PrepareItemCraftEvent e) {
        ItemStack[] contents = e.getInventory().getContents();
        List<ItemStack> items = List.of(contents).subList(1,contents.length);
        ItemStack result = e.getInventory().getResult();

        int spray_count = 0;
        for (ItemStack i:items) {
            if (isSpray(i)) {
                spray_count++;
            }
        }
        if (spray_count < 3 && spray_count > 0) {
            e.getInventory().setResult(null);
        } else if (spray_count == 3) {
            e.getInventory().setResult(getSpray("gold_spray"));
        }
    }

    @EventHandler
    public void onCraft(CraftItemEvent e) {
        ItemStack[] contents = e.getInventory().getContents();
        List<ItemStack> items = List.of(contents).subList(1,contents.length);
        ItemStack result = e.getInventory().getResult();

        int spray_count = 0;
        for (ItemStack i:items) {
            if (isSpray(i)) {
                spray_count++;
            }
        }
        if (spray_count < 3 && spray_count > 0) {
            e.getInventory().setResult(null);
        } else if (spray_count == 3) {
            e.getInventory().setResult(getSpray("gold_spray"));
        }
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent e) {
        Player p = e.getPlayer();
        if (p.getWorld().getName().equals("hub")) {
            if (e.getAction().isLeftClick()) {
                ItemStack i = e.getItem();
                if (isSpray(i)) {
                    if (e.getAction().equals(Action.LEFT_CLICK_BLOCK)) {
                        if (timeout.contains(p.getName())) {
                            e.setCancelled(true);
                            return;
                        } else {
                            timeout.add(p.getName());
                            new BukkitRunnable() {
                                public void run() {
                                    timeout.remove(p.getName());
                                }
                            }.runTaskLater(plugin,20);
                        }
                    } else {
                        if (timeout.contains(p.getName())) {
                            e.setCancelled(true);
                            return;
                        } else {
                            timeout.add(p.getName());
                            new BukkitRunnable() {
                                public void run() {
                                    timeout.remove(p.getName());
                                }
                            }.runTaskLater(plugin,5);
                        }
                    }
                    p.getWorld().playSound(p.getLocation(),
                            "custom:custom.spray.shake",1,1);
                    double d = getSprayDamage(i);
                    if (d != 1) {
                        d += SomeUtil.randint(10,45)/100d;
                        if (d > 1) d = 1;
                        p.getInventory().setItemInMainHand(
                                setSprayDamage(i,d));
                    }
                }
            } else if (e.getAction().equals(Action.RIGHT_CLICK_BLOCK)) {
                Block b = e.getClickedBlock();
                Location ip = e.getInteractionPoint();
                if (SomeUtil.isCube(b) && ip != null) {
                    ItemStack i = e.getItem();
                    if (isSpray(i) && e.getHand().equals(EquipmentSlot.HAND)) {
                        if (getSprayDamage(i) == 1) {
                            BlockFace face = e.getBlockFace();
                            if (new Location(b.getWorld(),
                                    b.getX()+face.getModX(),
                                    b.getY()+face.getModY(),
                                    b.getZ()+face.getModZ())
                                    .getBlock().getType().isAir()) {
                                Location pos = ip.clone().add(
                                        (face.getModX() < 1) ? face.getModX() : 0,
                                        (face.getModY() < 1) ? face.getModY() : 0,
                                        (face.getModZ() < 1) ? face.getModZ() : 0);
                                Collection<Entity> entities = pos.getWorld().getNearbyEntities(
                                        new Location(pos.getWorld(), pos.getBlockX() + 0.5, pos.getBlockY() + 0.5, pos.getBlockZ() + 0.5),
                                        0.5, 0.5, 0.5, (k) -> k.getType().equals(EntityType.ITEM_FRAME));
                                if (entities.size() == 0) {
                                    p.getWorld().playSound(ip, "custom:custom.spray.paint", 1, 1);
                                    if (isSpray(p.getInventory().getItemInMainHand()))
                                        p.getInventory().setItemInMainHand(setSprayDamage(i, 0));

                                    for (double x = -0.5; x < 0.75; x += 0.5)
                                        for (double y = -0.5; y < 0.75; y += 0.5)
                                            for (double z = -0.5; z < 0.75; z += 0.5)
                                                p.getWorld().spawnParticle(Particle.CLOUD,
                                                        ip.getX() + x, ip.getY() + y, ip.getZ() + z,
                                                        1, 0, 0, 0, 0);

                                    Entity en = p.getWorld().spawn(pos,
                                            ItemFrame.class, (ItemFrame f) -> {
                                                f.setVisible(false);
                                                f.setFixed(true);
                                                f.setItemDropChance(0);
                                                f.setItem(CustomTextures.me.setCustomModel(
                                                        new ItemStack(Material.PAINTING),
                                                        getGraffitiType(i)), false);
                                                f.setFacingDirection(face);
                                                if (face.equals(BlockFace.DOWN) || face.equals(BlockFace.UP))
                                                    f.setRotation(getRotation(p.getLocation().getYaw()));
                                            });
                                    frames.add(en);

                                    MainPlugin.me.quests.progressQuest(p.getName(),"count_graffiti");

                                    new BukkitRunnable() {
                                        public void run() {
                                            en.remove();
                                        }
                                    }.runTaskLater(plugin, 2400);

                                }
                            }
                        } else {
                            SomeUtil.sendActionBar(p, LegacyColor.RED +"Встряхните баллончик, чтобы рисовать");
                        }
                    }
                }
            }
        }
    }
}
