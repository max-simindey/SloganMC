package ru.themixray.mainplugin.everyday;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.events.ListenerPriority;
import com.comphenix.protocol.events.PacketAdapter;
import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.events.PacketEvent;
import com.comphenix.protocol.wrappers.*;
import io.papermc.paper.event.packet.PlayerChunkLoadEvent;
import io.papermc.paper.event.packet.PlayerChunkUnloadEvent;
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket;
import net.minecraft.server.network.ServerPlayerConnection;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.craftbukkit.v1_21_R5.entity.CraftPlayer;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.inventory.*;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SuspiciousStewMeta;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitScheduler;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.EulerAngle;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.event.ResourcePackLoadedEvent;
import ru.themixray.mainplugin.event.WorldTeleportEvent;
import ru.themixray.mainplugin.flyingtext.HologramManager;
import ru.themixray.mainplugin.listeners.PlayerManager;
import ru.themixray.mainplugin.util.CustomTextures;
import ru.themixray.mainplugin.util.SomeUtil;
import ru.themixray.mainplugin.util.LegacyColor;
import ru.themixray.mainplugin.event.WorldPreTeleportEvent;
import ru.themixray.mainplugin.util.menu.ButtonMenu;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

import static ru.themixray.mainplugin.util.Icons.blins;
import static ru.themixray.mainplugin.util.SendLog.sendAlert;
import static ru.themixray.mainplugin.util.SendLog.sendSuccess;
import static ru.themixray.mainplugin.util.SomeUtil.enchantedItem;
import static ru.themixray.mainplugin.util.SomeUtil.sendActionBar;

public class EverydayManager implements Listener {
    private JavaPlugin plugin;
    public List<WheelItem> items;
    public List<WheelItem> christmas_items;

    public List<WheelInventory> views;

    public Location everyday_chest;
    public HologramManager.hologram title_holo;
    public HologramManager.hologram before_holo;
    public HologramManager.hologram time_holo;
    public ArmorStand mega_box_bottom;
    public ArmorStand mega_box_top;
    public Map<String,Integer> arms = new HashMap<>();
    public Map<String, BukkitTask> box_state = new HashMap<>();
    public List<Chunk> chunks = new ArrayList<>();
    public List<String> loaded = new ArrayList<>();

    public World hub;

    public EverydayManager(JavaPlugin plugin) {
        this.plugin = plugin;

        hub = Bukkit.getWorld("hub");

        String[] ss = MainPlugin.me.file.getString("everyday.chest").split(",");
        everyday_chest = new Location(hub,Integer.parseInt(ss[0]),Integer.parseInt(ss[1]),Integer.parseInt(ss[2]));

        for (String s:MainPlugin.me.file.getStringList("everyday.chunks")) {
            ss = s.split(",");
            Chunk c = hub.getChunkAt(
                Integer.parseInt(ss[0]),
                Integer.parseInt(ss[1]));
            c.load();
            chunks.add(c);
        }

        new BukkitRunnable() {
            public void run() {
                title_holo = MainPlugin.me.holo.getHologram(UUID.fromString(MainPlugin.me.file.getString("everyday.title_holo")));
                title_holo.setText(LegacyColor.GREEN + LegacyColor.BOLD +"Бесплатный ящик");
                before_holo = MainPlugin.me.holo.getHologram(UUID.fromString(MainPlugin.me.file.getString("everyday.before_holo")));
                before_holo.setText(LegacyColor.GRAY +"До следующего:");
                time_holo = MainPlugin.me.holo.getHologram(UUID.fromString(MainPlugin.me.file.getString("everyday.time_holo")));
                time_holo.setText(LegacyColor.GRAY + LegacyColor.BOLD +"Сундук наполнен!");
                mega_box_bottom = (ArmorStand) Bukkit.getEntity(UUID.fromString(MainPlugin.me.file.getString("everyday.mega_box_bottom")));
                mega_box_bottom.setTicksLived(999999999);
                mega_box_bottom.setVisible(false);
                mega_box_bottom.setGravity(false);
                mega_box_bottom.setMarker(true);
                mega_box_bottom.setCanTick(false);
                mega_box_bottom.getEquipment().setHelmet(CustomTextures.me.setCustomModel(
                        new ItemStack(Material.OBSERVER),
                        "mega_box_bottom"),true);
                mega_box_bottom.setRotation(0,0);

                mega_box_top = (ArmorStand) Bukkit.getEntity(UUID.fromString(MainPlugin.me.file.getString("everyday.mega_box_top")));

                mega_box_top.setArms(true);
                mega_box_top.getEquipment().setItemInOffHand(CustomTextures.me.setCustomModel(
                        new ItemStack(Material.OBSERVER),
                        "mega_box_top"),true);
                mega_box_top.setTicksLived(999999999);
                mega_box_top.setVisible(false);
                mega_box_top.setGravity(false);
                mega_box_top.setMarker(true);
                mega_box_top.setRotation(0,0);
                mega_box_top.setLeftArmPose(new EulerAngle(
                        Math.toRadians(270),
                        Math.toRadians(180),
                        Math.toRadians(0)));
            }
        }.runTaskLater(plugin,5);

        items = new ArrayList<>();

        items.add(new WheelItem(MainPlugin.me.pets.getItem("pig_pet"),3,"pet"));
        items.add(new WheelItem(MainPlugin.me.pets.getItem("creeper_pet"),1,"pet"));
        items.add(new WheelItem(MainPlugin.me.pets.getItem("zombie_pet"),2,"pet"));
        items.add(new WheelItem(MainPlugin.me.pets.getItem("dog_pet"),2,"pet"));
        items.add(new WheelItem(MainPlugin.me.pets.getItem("cat_pet"),3,"pet"));
        items.add(new WheelItem(MainPlugin.me.pets.getItem("parrot_pet"),1,"pet"));

        ItemStack hat = CustomTextures.me.setCustomModel(new ItemStack(Material.RED_STAINED_GLASS),"new_year"); ItemMeta hatmeta = hat.getItemMeta();
        hatmeta.setDisplayName((String) MainPlugin.me.sgplus.hat_options.get("new_year").get(0)); hat.setItemMeta(hatmeta);
        items.add(new WheelItem(hat.clone(),new WheelHatCallback("new_year"),0.5,"hat"));

        hat = CustomTextures.me.setCustomModel(new ItemStack(Material.RED_STAINED_GLASS),"my_hat"); hatmeta = hat.getItemMeta();
        hatmeta.setDisplayName((String) MainPlugin.me.sgplus.hat_options.get("my_hat").get(0)); hat.setItemMeta(hatmeta);
        items.add(new WheelItem(hat.clone(),new WheelHatCallback("my_hat"),0.5,"hat"));

        hat = CustomTextures.me.setCustomModel(new ItemStack(Material.RED_STAINED_GLASS),"crown"); hatmeta = hat.getItemMeta();
        hatmeta.setDisplayName((String) MainPlugin.me.sgplus.hat_options.get("crown").get(0)); hat.setItemMeta(hatmeta);
        items.add(new WheelItem(hat.clone(),new WheelHatCallback("crown"),0.5,"hat"));

        hat = CustomTextures.me.setCustomModel(new ItemStack(Material.RED_STAINED_GLASS),"siga"); hatmeta = hat.getItemMeta();
        hatmeta.setDisplayName((String) MainPlugin.me.sgplus.hat_options.get("siga").get(0)); hat.setItemMeta(hatmeta);
        items.add(new WheelItem(hat.clone(),new WheelHatCallback("siga"),0.5,"hat"));

        hat = CustomTextures.me.setCustomModel(new ItemStack(Material.RED_STAINED_GLASS),"winterphones"); hatmeta = hat.getItemMeta();
        hatmeta.setDisplayName((String) MainPlugin.me.sgplus.hat_options.get("winterphones").get(0)); hat.setItemMeta(hatmeta);
        items.add(new WheelItem(hat.clone(),new WheelHatCallback("winterphones"),0.5,"hat"));

        hat = CustomTextures.me.setCustomModel(new ItemStack(Material.RED_STAINED_GLASS),"sunglasses"); hatmeta = hat.getItemMeta();
        hatmeta.setDisplayName((String) MainPlugin.me.sgplus.hat_options.get("sunglasses").get(0)); hat.setItemMeta(hatmeta);
        items.add(new WheelItem(hat.clone(),new WheelHatCallback("sunglasses"),0.5,"hat"));

        hat = CustomTextures.me.setCustomModel(new ItemStack(Material.RED_STAINED_GLASS),"small_hat"); hatmeta = hat.getItemMeta();
        hatmeta.setDisplayName((String) MainPlugin.me.sgplus.hat_options.get("small_hat").get(0)); hat.setItemMeta(hatmeta);
        items.add(new WheelItem(hat.clone(),new WheelHatCallback("small_hat"),0.5,"hat"));

        hat = CustomTextures.me.setCustomModel(new ItemStack(Material.RED_STAINED_GLASS),"kitty"); hatmeta = hat.getItemMeta();
        hatmeta.setDisplayName((String) MainPlugin.me.sgplus.hat_options.get("kitty").get(0)); hat.setItemMeta(hatmeta);
        items.add(new WheelItem(hat.clone(),new WheelHatCallback("kitty"),0.5,"hat"));

        hat = CustomTextures.me.setCustomModel(new ItemStack(Material.RED_STAINED_GLASS),"kaska"); hatmeta = hat.getItemMeta();
        hatmeta.setDisplayName((String) MainPlugin.me.sgplus.hat_options.get("kaska").get(0)); hat.setItemMeta(hatmeta);
        items.add(new WheelItem(hat.clone(),new WheelHatCallback("kaska"),0.5,"hat"));

        hat = CustomTextures.me.setCustomModel(new ItemStack(Material.RED_STAINED_GLASS),"hat_pan"); hatmeta = hat.getItemMeta();
        hatmeta.setDisplayName((String) MainPlugin.me.sgplus.hat_options.get("hat_pan").get(0)); hat.setItemMeta(hatmeta);
        items.add(new WheelItem(hat.clone(),new WheelHatCallback("hat_pan"),0.5,"hat"));

        hat = CustomTextures.me.setCustomModel(new ItemStack(Material.RED_STAINED_GLASS),"clown"); hatmeta = hat.getItemMeta();
        hatmeta.setDisplayName((String) MainPlugin.me.sgplus.hat_options.get("clown").get(0)); hat.setItemMeta(hatmeta);
        items.add(new WheelItem(hat.clone(),new WheelHatCallback("clown"),0.5,"hat"));

        hat = CustomTextures.me.setCustomModel(new ItemStack(Material.RED_STAINED_GLASS),"blat"); hatmeta = hat.getItemMeta();
        hatmeta.setDisplayName((String) MainPlugin.me.sgplus.hat_options.get("blat").get(0)); hat.setItemMeta(hatmeta);
        items.add(new WheelItem(hat.clone(),new WheelHatCallback("blat"),0.5,"hat"));

        hat = CustomTextures.me.setCustomModel(new ItemStack(Material.RED_STAINED_GLASS),"anonimus"); hatmeta = hat.getItemMeta();
        hatmeta.setDisplayName((String) MainPlugin.me.sgplus.hat_options.get("anonimus").get(0)); hat.setItemMeta(hatmeta);
        items.add(new WheelItem(hat.clone(),new WheelHatCallback("anonimus"),0.5,"hat"));

        hat = CustomTextures.me.setCustomModel(new ItemStack(Material.RED_STAINED_GLASS),"amogus_mask"); hatmeta = hat.getItemMeta();
        hatmeta.setDisplayName((String) MainPlugin.me.sgplus.hat_options.get("amogus_mask").get(0)); hat.setItemMeta(hatmeta);
        items.add(new WheelItem(hat.clone(),new WheelHatCallback("amogus_mask"),0.5,"hat"));

        items.add(new WheelItem(MainPlugin.me.money.tagGold(new ItemStack(Material.GOLD_BLOCK,1)),0.5,"money"));
        items.add(new WheelItem(MainPlugin.me.money.tagGold(new ItemStack(Material.GOLD_INGOT,7)),1,"money"));
        items.add(new WheelItem(MainPlugin.me.money.tagGold(new ItemStack(Material.GOLD_INGOT,4)),4,"money"));
        items.add(new WheelItem(MainPlugin.me.money.tagGold(new ItemStack(Material.GOLD_INGOT,2)),6,"money"));
        items.add(new WheelItem(MainPlugin.me.money.tagGold(new ItemStack(Material.GOLD_NUGGET,10)),9,"money"));
        items.add(new WheelItem(MainPlugin.me.money.tagGold(new ItemStack(Material.GOLD_NUGGET,5)),15,"money"));

        items.add(new WheelItem(MainPlugin.me.gum.getViewGum(),
                p -> MainPlugin.me.gum.getWrapGum(),80));

        items.add(new WheelItem(new ItemStack(Material.FISHING_ROD),25));
        items.add(new WheelItem(new ItemStack(Material.BRICK),40));
        items.add(new WheelItem(new ItemStack(Material.STRING),35));
        items.add(new WheelItem(new ItemStack(Material.LANTERN),25));
        items.add(new WheelItem(new ItemStack(Material.HONEY_BOTTLE),30));
        items.add(new WheelItem(new ItemStack(Material.WRITABLE_BOOK),25));
        items.add(new WheelItem(new ItemStack(Material.FEATHER),35));
        items.add(new WheelItem(new ItemStack(Material.GOLD_NUGGET),25));
        items.add(new WheelItem(new ItemStack(Material.SNOWBALL,6),50));
        items.add(new WheelItem(new ItemStack(Material.EGG,6),40));
        items.add(new WheelItem(new ItemStack(Material.COAL),45));
        items.add(new WheelItem(new ItemStack(Material.ENDER_PEARL),1));
        items.add(new WheelItem(new ItemStack(Material.BEDROCK),1));
        items.add(new WheelItem(new ItemStack(Material.SPYGLASS),25));
        items.add(new WheelItem(new ItemStack(Material.FIREWORK_ROCKET,25),(p)->{
            ItemStack firework = new ItemStack(Material.FIREWORK_ROCKET,3);
            FireworkMeta firemeta = (FireworkMeta) firework.getItemMeta();
            firemeta.addEffect(FireworkEffect.builder().withColor(randomColor())
                    .withFade(randomColor(),randomColor()).withFlicker().withTrail().build());
            firework.setItemMeta(firemeta);
            return firework;},10));
        items.add(new WheelItem(new ItemStack(Material.NETHERITE_INGOT),1));
        items.add(new WheelItem(new ItemStack(Material.OAK_BOAT),5));
        items.add(new WheelItem(new ItemStack(Material.CHORUS_FRUIT),10));

        items.add(new WheelItem(new ItemStack(Material.MUSIC_DISC_11),0.05));
        items.add(new WheelItem(new ItemStack(Material.MUSIC_DISC_13),0.05));
        items.add(new WheelItem(new ItemStack(Material.MUSIC_DISC_BLOCKS),0.05));
        items.add(new WheelItem(new ItemStack(Material.MUSIC_DISC_CAT),0.05));
        items.add(new WheelItem(new ItemStack(Material.MUSIC_DISC_CHIRP),0.05));
        items.add(new WheelItem(new ItemStack(Material.MUSIC_DISC_FAR),0.05));
        items.add(new WheelItem(new ItemStack(Material.MUSIC_DISC_MALL),0.05));
        items.add(new WheelItem(new ItemStack(Material.MUSIC_DISC_MELLOHI),0.05));
        items.add(new WheelItem(new ItemStack(Material.MUSIC_DISC_PIGSTEP),0.05));
        items.add(new WheelItem(new ItemStack(Material.MUSIC_DISC_STAL),0.05));
        items.add(new WheelItem(new ItemStack(Material.MUSIC_DISC_STRAD),0.05));
        items.add(new WheelItem(new ItemStack(Material.MUSIC_DISC_WAIT),0.05));
        items.add(new WheelItem(new ItemStack(Material.MUSIC_DISC_WARD),2));

        items.add(new WheelItem(MainPlugin.me.graffiti.getViewSpray("red_spray"),
                p -> MainPlugin.me.graffiti.getSpray("red_spray"), 50));
        items.add(new WheelItem(MainPlugin.me.graffiti.getViewSpray("green_spray"),
                p -> MainPlugin.me.graffiti.getSpray("green_spray"), 50));
        items.add(new WheelItem(MainPlugin.me.graffiti.getViewSpray("blue_spray"),
                p -> MainPlugin.me.graffiti.getSpray("blue_spray"), 50));
        items.add(new WheelItem(MainPlugin.me.graffiti.getViewSpray("purple_spray"),
                p -> MainPlugin.me.graffiti.getSpray("purple_spray"), 50));
        items.add(new WheelItem(MainPlugin.me.graffiti.getViewSpray("gold_spray"),
                p -> MainPlugin.me.graffiti.getSpray("gold_spray"), 45));

        ItemStack stew = new ItemStack(Material.SUSPICIOUS_STEW);
        SuspiciousStewMeta meta = (SuspiciousStewMeta) stew.getItemMeta();

        meta.clearCustomEffects(); meta.addCustomEffect(new PotionEffect(
                PotionEffectType.SATURATION,100,0),true);
        stew.setItemMeta(meta); items.add(new WheelItem(stew.clone(),20));

        meta.clearCustomEffects(); meta.addCustomEffect(new PotionEffect(
                PotionEffectType.BLINDNESS,100,0),true);
        stew.setItemMeta(meta); items.add(new WheelItem(stew.clone(),20));

        meta.clearCustomEffects(); meta.addCustomEffect(new PotionEffect(
                PotionEffectType.LEVITATION,100,0),true);
        stew.setItemMeta(meta); items.add(new WheelItem(stew.clone(),20));

        meta.clearCustomEffects(); meta.addCustomEffect(new PotionEffect(
                PotionEffectType.SPEED,100,0),true);
        stew.setItemMeta(meta); items.add(new WheelItem(stew.clone(),20));

        meta.clearCustomEffects(); meta.addCustomEffect(new PotionEffect(
                PotionEffectType.JUMP_BOOST,100,0),true);
        stew.setItemMeta(meta); items.add(new WheelItem(stew.clone(),20));

        meta.clearCustomEffects(); meta.addCustomEffect(new PotionEffect(
                PotionEffectType.GLOWING,100,0),true);
        stew.setItemMeta(meta); items.add(new WheelItem(stew.clone(),20));

        meta.clearCustomEffects(); meta.addCustomEffect(new PotionEffect(
                PotionEffectType.SLOWNESS,100,0),true);
        stew.setItemMeta(meta); items.add(new WheelItem(stew.clone(),20));

        meta.clearCustomEffects(); meta.addCustomEffect(new PotionEffect(
                PotionEffectType.WITHER,100,0),true);
        stew.setItemMeta(meta); items.add(new WheelItem(stew.clone(),20));

        meta.clearCustomEffects(); meta.addCustomEffect(new PotionEffect(
                PotionEffectType.POISON,100,0),true);
        stew.setItemMeta(meta); items.add(new WheelItem(stew.clone(),20));

        meta.clearCustomEffects(); meta.addCustomEffect(new PotionEffect(
                PotionEffectType.SLOW_FALLING,100,0),true);
        stew.setItemMeta(meta); items.add(new WheelItem(stew.clone(),20));

        items.add(new WheelItem(new ItemStack(Material.IRON_CHESTPLATE),20));
        items.add(new WheelItem(new ItemStack(Material.IRON_LEGGINGS),20));
        items.add(new WheelItem(new ItemStack(Material.IRON_BOOTS),20));
        items.add(new WheelItem(new ItemStack(Material.LEATHER_CHESTPLATE),25));
        items.add(new WheelItem(new ItemStack(Material.LEATHER_LEGGINGS),25));
        items.add(new WheelItem(new ItemStack(Material.LEATHER_BOOTS),25));

        ItemStack glass;
        ItemMeta gmeta;

        glass = CustomTextures.me.setCustomModel(new ItemStack(Material.GLASS_BOTTLE),"red_bottle");
        gmeta = glass.getItemMeta();
        gmeta.setDisplayName(LegacyColor.RED +"Красная бутылка");
        gmeta.setLore(List.of(LegacyColor.GRAY +"Редкость:", LegacyColor.UNDERLINE + LegacyColor.BLUE +" Редкая"));
        glass.setItemMeta(gmeta);
        items.add(new WheelItem(glass.clone(),25));

        glass = CustomTextures.me.setCustomModel(new ItemStack(Material.GLASS_BOTTLE),"green_bottle");
        gmeta = glass.getItemMeta();
        gmeta.setDisplayName(LegacyColor.GREEN +"Зеленая бутылка");
        gmeta.setLore(List.of(LegacyColor.GRAY +"Редкость:", LegacyColor.UNDERLINE + LegacyColor.GRAY +" Обычная"));
        glass.setItemMeta(gmeta);
        items.add(new WheelItem(glass.clone(),20));

        glass = CustomTextures.me.setCustomModel(new ItemStack(Material.GLASS_BOTTLE),"can_bottle");
        gmeta = glass.getItemMeta();
        gmeta.setDisplayName(LegacyColor.BLUE +"Жестяная банка");
        gmeta.setLore(List.of(LegacyColor.GRAY +"Редкость:", LegacyColor.UNDERLINE + LegacyColor.DARK_PURPLE +" Эпическая"));
        glass.setItemMeta(gmeta);
        items.add(new WheelItem(glass.clone(),10));

        glass = CustomTextures.me.setCustomModel(new ItemStack(Material.GLASS_BOTTLE),"blue_bottle");
        gmeta = glass.getItemMeta();
        gmeta.setDisplayName(LegacyColor.BLUE +"Синяя бутылка");
        gmeta.setLore(List.of(LegacyColor.GRAY +"Редкость:", LegacyColor.UNDERLINE + LegacyColor.GOLD +" Легендарная"));
        glass.setItemMeta(gmeta);
        items.add(new WheelItem(glass.clone(),5));

        sortItems(items);

        christmas_items = new ArrayList<>();

        christmas_items.add(new WheelItem(MainPlugin.me.pets.getItem("pig_pet"),20,"pet"));
        christmas_items.add(new WheelItem(MainPlugin.me.pets.getItem("creeper_pet"),20,"pet"));
        christmas_items.add(new WheelItem(MainPlugin.me.pets.getItem("zombie_pet"),20,"pet"));
        christmas_items.add(new WheelItem(MainPlugin.me.pets.getItem("dog_pet"),20,"pet"));
        christmas_items.add(new WheelItem(MainPlugin.me.pets.getItem("cat_pet"),20,"pet"));
        christmas_items.add(new WheelItem(MainPlugin.me.pets.getItem("parrot_pet"),20,"pet"));

        hat = CustomTextures.me.setCustomModel(new ItemStack(Material.RED_STAINED_GLASS),"new_year"); hatmeta = hat.getItemMeta();
        hatmeta.setDisplayName((String) MainPlugin.me.sgplus.hat_options.get("new_year").get(0)); hat.setItemMeta(hatmeta);
        christmas_items.add(new WheelItem(hat.clone(),new WheelHatCallback("new_year"),2,"hat"));

        hat = CustomTextures.me.setCustomModel(new ItemStack(Material.RED_STAINED_GLASS),"my_hat"); hatmeta = hat.getItemMeta();
        hatmeta.setDisplayName((String) MainPlugin.me.sgplus.hat_options.get("my_hat").get(0)); hat.setItemMeta(hatmeta);
        christmas_items.add(new WheelItem(hat.clone(),new WheelHatCallback("my_hat"),2,"hat"));

        hat = CustomTextures.me.setCustomModel(new ItemStack(Material.RED_STAINED_GLASS),"crown"); hatmeta = hat.getItemMeta();
        hatmeta.setDisplayName((String) MainPlugin.me.sgplus.hat_options.get("crown").get(0)); hat.setItemMeta(hatmeta);
        christmas_items.add(new WheelItem(hat.clone(),new WheelHatCallback("crown"),2,"hat"));

        hat = CustomTextures.me.setCustomModel(new ItemStack(Material.RED_STAINED_GLASS),"siga"); hatmeta = hat.getItemMeta();
        hatmeta.setDisplayName((String) MainPlugin.me.sgplus.hat_options.get("siga").get(0)); hat.setItemMeta(hatmeta);
        christmas_items.add(new WheelItem(hat.clone(),new WheelHatCallback("siga"),2,"hat"));

        hat = CustomTextures.me.setCustomModel(new ItemStack(Material.RED_STAINED_GLASS),"winterphones"); hatmeta = hat.getItemMeta();
        hatmeta.setDisplayName((String) MainPlugin.me.sgplus.hat_options.get("winterphones").get(0)); hat.setItemMeta(hatmeta);
        christmas_items.add(new WheelItem(hat.clone(),new WheelHatCallback("winterphones"),2,"hat"));

        hat = CustomTextures.me.setCustomModel(new ItemStack(Material.RED_STAINED_GLASS),"sunglasses"); hatmeta = hat.getItemMeta();
        hatmeta.setDisplayName((String) MainPlugin.me.sgplus.hat_options.get("sunglasses").get(0)); hat.setItemMeta(hatmeta);
        christmas_items.add(new WheelItem(hat.clone(),new WheelHatCallback("sunglasses"),2,"hat"));

        hat = CustomTextures.me.setCustomModel(new ItemStack(Material.RED_STAINED_GLASS),"small_hat"); hatmeta = hat.getItemMeta();
        hatmeta.setDisplayName((String) MainPlugin.me.sgplus.hat_options.get("small_hat").get(0)); hat.setItemMeta(hatmeta);
        christmas_items.add(new WheelItem(hat.clone(),new WheelHatCallback("small_hat"),2,"hat"));

        hat = CustomTextures.me.setCustomModel(new ItemStack(Material.RED_STAINED_GLASS),"kitty"); hatmeta = hat.getItemMeta();
        hatmeta.setDisplayName((String) MainPlugin.me.sgplus.hat_options.get("kitty").get(0)); hat.setItemMeta(hatmeta);
        christmas_items.add(new WheelItem(hat.clone(),new WheelHatCallback("kitty"),2,"hat"));

        hat = CustomTextures.me.setCustomModel(new ItemStack(Material.RED_STAINED_GLASS),"kaska"); hatmeta = hat.getItemMeta();
        hatmeta.setDisplayName((String) MainPlugin.me.sgplus.hat_options.get("kaska").get(0)); hat.setItemMeta(hatmeta);
        christmas_items.add(new WheelItem(hat.clone(),new WheelHatCallback("kaska"),2,"hat"));

        hat = CustomTextures.me.setCustomModel(new ItemStack(Material.RED_STAINED_GLASS),"hat_pan"); hatmeta = hat.getItemMeta();
        hatmeta.setDisplayName((String) MainPlugin.me.sgplus.hat_options.get("hat_pan").get(0)); hat.setItemMeta(hatmeta);
        christmas_items.add(new WheelItem(hat.clone(),new WheelHatCallback("hat_pan"),2,"hat"));

        hat = CustomTextures.me.setCustomModel(new ItemStack(Material.RED_STAINED_GLASS),"clown"); hatmeta = hat.getItemMeta();
        hatmeta.setDisplayName((String) MainPlugin.me.sgplus.hat_options.get("clown").get(0)); hat.setItemMeta(hatmeta);
        christmas_items.add(new WheelItem(hat.clone(),new WheelHatCallback("clown"),2,"hat"));

        hat = CustomTextures.me.setCustomModel(new ItemStack(Material.RED_STAINED_GLASS),"blat"); hatmeta = hat.getItemMeta();
        hatmeta.setDisplayName((String) MainPlugin.me.sgplus.hat_options.get("blat").get(0)); hat.setItemMeta(hatmeta);
        christmas_items.add(new WheelItem(hat.clone(),new WheelHatCallback("blat"),2,"hat"));

        hat = CustomTextures.me.setCustomModel(new ItemStack(Material.RED_STAINED_GLASS),"anonimus"); hatmeta = hat.getItemMeta();
        hatmeta.setDisplayName((String) MainPlugin.me.sgplus.hat_options.get("anonimus").get(0)); hat.setItemMeta(hatmeta);
        christmas_items.add(new WheelItem(hat.clone(),new WheelHatCallback("anonimus"),2,"hat"));

        hat = CustomTextures.me.setCustomModel(new ItemStack(Material.RED_STAINED_GLASS),"amogus_mask"); hatmeta = hat.getItemMeta();
        hatmeta.setDisplayName((String) MainPlugin.me.sgplus.hat_options.get("amogus_mask").get(0)); hat.setItemMeta(hatmeta);
        christmas_items.add(new WheelItem(hat.clone(),new WheelHatCallback("amogus_mask"),2,"hat"));

        christmas_items.add(new WheelItem(MainPlugin.me.money.tagGold(new ItemStack(Material.GOLD_BLOCK,1)),20,"money"));
        christmas_items.add(new WheelItem(MainPlugin.me.money.tagGold(new ItemStack(Material.GOLD_INGOT,7)),20,"money"));
        christmas_items.add(new WheelItem(MainPlugin.me.money.tagGold(new ItemStack(Material.GOLD_INGOT,4)),20,"money"));
        christmas_items.add(new WheelItem(MainPlugin.me.money.tagGold(new ItemStack(Material.GOLD_INGOT,2)),20,"money"));
        christmas_items.add(new WheelItem(MainPlugin.me.money.tagGold(new ItemStack(Material.GOLD_NUGGET,10)),20,"money"));
        christmas_items.add(new WheelItem(MainPlugin.me.money.tagGold(new ItemStack(Material.GOLD_NUGGET,5)),20,"money"));

        christmas_items.add(new WheelItem(SomeUtil.renameItem(CustomTextures.me.setCustomModel(new ItemStack(Material.ORANGE_DYE), "blins_1"), LegacyColor.WHITE +"3 блина"),new WheelBlinsCallback(3),20));
        christmas_items.add(new WheelItem(SomeUtil.renameItem(CustomTextures.me.setCustomModel(new ItemStack(Material.ORANGE_DYE), "blins_2"), LegacyColor.WHITE +"5 блинов"),new WheelBlinsCallback(5),20));
        christmas_items.add(new WheelItem(SomeUtil.renameItem(CustomTextures.me.setCustomModel(new ItemStack(Material.ORANGE_DYE), "blins_3"), LegacyColor.WHITE +"10 блинов"),new WheelBlinsCallback(10),20));

        christmas_items.add(new WheelItem(MainPlugin.me.gum.getViewGum(),
                p -> MainPlugin.me.gum.getWrapGum(),20));

        christmas_items.add(new WheelItem(MainPlugin.me.graffiti.getViewSpray("red_spray"),
                p -> MainPlugin.me.graffiti.getSpray("red_spray"), 4));
        christmas_items.add(new WheelItem(MainPlugin.me.graffiti.getViewSpray("green_spray"),
                p -> MainPlugin.me.graffiti.getSpray("green_spray"), 4));
        christmas_items.add(new WheelItem(MainPlugin.me.graffiti.getViewSpray("blue_spray"),
                p -> MainPlugin.me.graffiti.getSpray("blue_spray"), 4));
        christmas_items.add(new WheelItem(MainPlugin.me.graffiti.getViewSpray("purple_spray"),
                p -> MainPlugin.me.graffiti.getSpray("purple_spray"), 4));
        christmas_items.add(new WheelItem(MainPlugin.me.graffiti.getViewSpray("gold_spray"),
                p -> MainPlugin.me.graffiti.getSpray("gold_spray"), 4));

        sortItems(christmas_items);

        views = new ArrayList<>();

        MainPlugin.manager.addPacketListener(
                new PacketAdapter(plugin, ListenerPriority.NORMAL,
                        PacketType.Play.Server.NAMED_SOUND_EFFECT) {
                    public void onPacketSending(PacketEvent e) {
                        if (e.getPacketType() != PacketType.Play.Server.NAMED_SOUND_EFFECT) return;
                        PacketContainer p = e.getPacket();
                        try {
                            String n = p.getSoundEffects().read(0).name();
                            if (n.equalsIgnoreCase("BLOCK.ENDER_CHEST.OPEN") ||
                                    n.equalsIgnoreCase("BLOCK.CHEST.OPEN") ||
                                    n.equalsIgnoreCase("BLOCK.CHEST.CLOSE") ||
                                    n.equalsIgnoreCase("BLOCK.ENDER_CHEST.CLOSE")) {
                                World w = e.getPlayer().getWorld();
                                Location l = new Location(w,
                                        (double) p.getIntegers().read(0) / 8,
                                        (double) p.getIntegers().read(1) / 8,
                                        (double) p.getIntegers().read(2) / 8);
                                if (everyday_chest.getWorld().getName().equals(l.getWorld().getName()))
                                    if (everyday_chest.distance(l) < 2) e.setCancelled(true);
                            }
                        } catch (Exception ignored) {}
                    }
                }
        );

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

                    if (pos.getX() == everyday_chest.getBlockX() &&
                            pos.getY() == everyday_chest.getBlockY() &&
                            pos.getZ() == everyday_chest.getBlockZ() &&
                            player.getWorld().getName().equals("hub")) {
                        if (MainPlugin.me.resourcepack.hasResourcePack(player)) {
                            packet.getBlockData().write(0,
                                    WrappedBlockData.createData(Material.BARRIER));
                            e.setPacket(packet);
                        }
                    }
                }
            }
        });

        MainPlugin.manager.addPacketListener(new PacketAdapter(plugin,
                ListenerPriority.NORMAL, PacketType.Play.Server.ENTITY_METADATA) {
            @Override
            public void onPacketSending(PacketEvent e) {
                PacketContainer packet = e.getPacket();
                Player player = e.getPlayer();

                if (e.getPacketType() == PacketType.Play.Server.ENTITY_METADATA) {
                    Entity entity = packet.getEntityModifier(e).readSafely(0);
                    if (entity != null &&
                            mega_box_top != null &&
                            entity.getEntityId() == mega_box_top.getEntityId() &&
                            arms.containsKey(player.getName())) {

                        PacketContainer packet2 = new PacketContainer(PacketType.Play.Server.ENTITY_METADATA);
                        packet2.getIntegers().write(0, mega_box_top.getEntityId());

                        WrappedDataWatcher watcher = WrappedDataWatcher.getEntityWatcher(mega_box_top).deepClone();
                        watcher.setObject(new WrappedDataWatcher.WrappedDataWatcherObject(18,
                                WrappedDataWatcher.Registry.getVectorSerializer()),new Vector3F(arms.get(player.getName()), 180, 0));

                        List<WrappedDataValue> data = new ArrayList<>();
                        for (WrappedWatchableObject w:watcher.getWatchableObjects()) {
                            if (w == null) continue;

                            WrappedDataWatcher.WrappedDataWatcherObject watcherObject = w.getWatcherObject();

                            data.add(new WrappedDataValue(
                                    watcherObject.getIndex(),
                                    watcherObject.getSerializer(),
                                    w.getRawValue()));
                        }

                        packet2.getDataValueCollectionModifier().write(0, data);

                        e.setPacket(packet2);
                    }
                }
            }
        });

        new BukkitRunnable() {
            public void run() {
                for (Player p:hub.getPlayers()) {
                    Material mainhand = p.getInventory().getItemInMainHand().getType();
                    Material offhand = p.getInventory().getItemInOffHand().getType();
                    if (mainhand.equals(Material.FEATHER) || offhand.equals(Material.FEATHER)) {
                        p.addPotionEffect(new PotionEffect(PotionEffectType.SLOW_FALLING,
                                30, 0, false, false, false));
                    } else if (mainhand.equals(Material.BEDROCK) || offhand.equals(Material.BEDROCK)) {
                        p.addPotionEffect(new PotionEffect(PotionEffectType.GLOWING,
                                30, 0, false, false, false));
                    }
                }
            }
        }.runTaskTimer(plugin,20,20);

        Bukkit.getServer().getPluginManager()
                .registerEvents(this,plugin);
    }

    public Color randomColor() {
        List<Color> colors = new ArrayList<>();
        colors.add(Color.BLUE);
        colors.add(Color.LIME);
        colors.add(Color.OLIVE);
        colors.add(Color.ORANGE);
        colors.add(Color.PURPLE);
        colors.add(Color.WHITE);
        colors.add(Color.AQUA);
        colors.add(Color.BLACK);
        colors.add(Color.FUCHSIA);
        colors.add(Color.GRAY);
        colors.add(Color.GREEN);
        colors.add(Color.MAROON);
        colors.add(Color.NAVY);
        colors.add(Color.RED);
        colors.add(Color.SILVER);
        colors.add(Color.TEAL);
        colors.add(Color.YELLOW);
        return colors.get(SomeUtil.randint(0,colors.size()-1));
    }

    public void sortItems(List<WheelItem> items) {
        Collections.sort(items, (WheelItem a, WheelItem b) -> Double.compare(b.percent,a.percent));
    }

    public void sendSpawnMegaBox(Player p) {
        new BukkitRunnable() {
            public void run() {
                p.sendBlockChange(everyday_chest,Material.BARRIER.createBlockData());
            }
        }.runTaskLater(plugin,5);
    }

    public void sendRemoveMegaBox(Player p) {
        ServerPlayerConnection playerConnection = ((CraftPlayer)p).getHandle().connection;
        if (mega_box_bottom != null) playerConnection.send(new ClientboundRemoveEntitiesPacket(mega_box_bottom.getEntityId()));
        if (mega_box_top != null) playerConnection.send(new ClientboundRemoveEntitiesPacket(mega_box_top.getEntityId()));
    }

    public void sendMegaBox(Player p) {
        if (loaded.contains(p.getName())) return;
        if (MainPlugin.me.resourcepack.hasResourcePack(p)) {
            sendSpawnMegaBox(p);
        } else {
            sendRemoveMegaBox(p);
        }
        loaded.add(p.getName());
    }

    public void sendArmMegaBox(Player p,int x) {
        arms.put(p.getName(),x);
        if (mega_box_top != null) {
            PacketContainer packet2 = new PacketContainer(PacketType.Play.Server.ENTITY_METADATA);
            packet2.getIntegers().write(0, mega_box_top.getEntityId());

            WrappedDataWatcher watcher = WrappedDataWatcher.getEntityWatcher(mega_box_top).deepClone();
            watcher.setObject(new WrappedDataWatcher.WrappedDataWatcherObject(18,
                WrappedDataWatcher.Registry.getVectorSerializer()),new Vector3F(x, 180, 0));

            List<WrappedDataValue> data = new ArrayList<>();
            for (WrappedWatchableObject w:watcher.getWatchableObjects()) {
                if (w == null) continue;

                WrappedDataWatcher.WrappedDataWatcherObject watcherObject = w.getWatcherObject();

                data.add(new WrappedDataValue(
                        watcherObject.getIndex(),
                        watcherObject.getSerializer(),
                        w.getRawValue()));
            }

            packet2.getDataValueCollectionModifier().write(0, data);

            MainPlugin.manager.sendServerPacket(p, packet2);
        }
    }

    public void sendCloseMegaBox(Player p) {
        if (box_state.containsKey(p.getName()))
            box_state.get(p.getName()).cancel();
        box_state.put(p.getName(),
                new BukkitRunnable() {
                    public int arm = (arms.containsKey(p.getName())?arms.get(p.getName()):180);

                    @Override
                    public void run() {
                        arm += 4;
                        if (arm > 270) {
                            sendArmMegaBox(p,270);
                            cancel();
                            return;
                        }
                        sendArmMegaBox(p,arm);
                    }
                }.runTaskTimer(plugin,1,1));
    }

    public void sendOpenMegaBox(Player p) {
        if (box_state.containsKey(p.getName()))
            box_state.get(p.getName()).cancel();
        box_state.put(p.getName(),
                new BukkitRunnable() {
                    public int arm = (arms.containsKey(p.getName())?arms.get(p.getName()):270);

                    @Override
                    public void run() {
                        arm -= 4;
                        if (arm < 180) {
                            sendArmMegaBox(p,180);
                            cancel();
                            return;
                        }
                        sendArmMegaBox(p,arm);
                    }
                }.runTaskTimer(plugin,1,1));
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent e) {
        if (e.getAction().equals(Action.RIGHT_CLICK_BLOCK)) {
            if (e.getClickedBlock().getType().equals(Material.ENDER_CHEST)) {
                Block b = e.getClickedBlock();
                if (b.getWorld().equals(everyday_chest.getWorld())) {
                    Location l = b.getLocation();
                    Player p = e.getPlayer();
                    if (l.getBlockX() == everyday_chest.getBlockX() &&
                            l.getBlockY() == everyday_chest.getBlockY() &&
                            l.getBlockZ() == everyday_chest.getBlockZ()) {
                        if (MainPlugin.me.resourcepack.hasResourcePack(p)) {
                            p.swingMainHand();
                            if (canOpenChest(p) || p.isOp()) {
                                new BukkitRunnable() {
                                    public void run() {
                                        createInventory(p);
                                        p.updateInventory();
                                        sendOpenMegaBox(p);
                                    }
                                }.runTaskLater(plugin, 1);
                            } else {
                                new BukkitRunnable() {
                                    public void run() {
                                        genErrorMenu(p);
                                        p.updateInventory();
                                    }
                                }.runTaskLater(plugin, 1);
                            }
                        }

                        e.getPlayer().updateInventory();
                    }
                }
            }
        }
    }

    @EventHandler
    public void onOpenInventory(InventoryOpenEvent e) {
        Location l = e.getInventory().getLocation();
        if (l == null) return;
        Block b = l.getBlock();
        if (b != null && b.getType() == Material.ENDER_CHEST) {
            if (b.getWorld().equals(everyday_chest.getWorld())) {
                if (l.getBlockX() == everyday_chest.getBlockX() &&
                        l.getBlockY() == everyday_chest.getBlockY() &&
                        l.getBlockZ() == everyday_chest.getBlockZ()) {
                    e.setCancelled(true);
                    e.getView().close();
                    e.getInventory().close();

                    Player p = ((Player) e.getPlayer());
                    p.updateInventory();
                    p.swingMainHand();

                    if (!MainPlugin.me.resourcepack.hasResourcePack((Player) e.getPlayer())) {
                        if (canOpenChest(p) || p.isOp()) {
                            new BukkitRunnable() {
                                public void run() {
                                    createInventory(p);
                                    p.updateInventory();
                                }
                            }.runTaskLater(plugin, 1);
                        } else {
                            new BukkitRunnable() {
                                public void run() {
                                    genErrorMenu(p);
                                    p.getOpenInventory().close();
                                }
                            }.runTaskLater(plugin, 1);
                        }
                    }
                }
            }
        }
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent e) {
        for (WheelInventory i:views) {
            if (i.player.getName().equals(e.getWhoClicked().getName())) {
                e.setCancelled(true);
                break;
            }
        }
    }

    @EventHandler
    public void onInventoryDrag(InventoryDragEvent e) {
        for (WheelInventory i:views) {
            if (i.player.getName().equals(e.getWhoClicked().getName())) {
                e.setCancelled(true);
                break;
            }
        }
    }

    @EventHandler
    public void onInventoryPickupItem(InventoryPickupItemEvent e) {
        for (WheelInventory i:views) {
            if (i.inventory.equals(e.getInventory())) {
                e.setCancelled(true);
                break;
            }
        }
    }

    @EventHandler
    public void onInventoryMoveItem(InventoryMoveItemEvent e) {
        for (WheelInventory i:views) {
            if (i.inventory.equals(e.getSource()) ||
                    i.inventory.equals(e.getDestination()) ||
                    i.inventory.equals(e.getInitiator())) {
                e.setCancelled(true);
                break;
            }
        }
    }

    @EventHandler
    public void onCloseInventory(InventoryCloseEvent e) {
        for (WheelInventory i:views) {
            if (i.view.equals(e.getView())) {
                i.stopWheel();
                i.failClose();
                break;
            }
        }
    }

    @EventHandler
    public void onWorldTP(WorldTeleportEvent e) {
        if (e.getFrom() != null && e.getFrom().getWorldName().equals("hub"))
            loaded.remove(e.getPlayer().getName());
    }

    @EventHandler
    public void onLeave(PlayerQuitEvent e) {
        loaded.remove(e.getPlayer().getName());
        for (WheelInventory i:views) {
            if (i.player.getName().equals(e.getPlayer().getName())) {
                i.stopWheel();
                i.failClose();
                break;
            }
        }
    }

    public boolean firstOpenChest(Player p) {
        String lec = MainPlugin.me.player.getPlayer(p).getLastEverydayChest();
        return lec == null || lec.equals("") || lec.equals(" ");
    }

    public boolean canOpenChest(Player p) {
        try {
            Date date = Calendar.getInstance().getTime();
            Date date1 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse(
                    MainPlugin.me.player.getPlayer(p).getLastEverydayChest());
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(date1);
            calendar.add(Calendar.HOUR_OF_DAY,24);
            date1 = calendar.getTime();
            return date.after(date1);
        } catch (ParseException e) {
            return true;
        }
    }

    public String timeBeforeChest(Player p) {
        if (canOpenChest(p)) return "Сундук наполнен!";
        LocalDateTime date = LocalDateTime.now();
        LocalDateTime date1 = LocalDateTime.parse(
                MainPlugin.me.player.getPlayer(p).getLastEverydayChest(),
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")).plusHours(24);
        return Duration.between(date, date1).toHours()+" часов";
    }

    public String longTimeBeforeChest(Player p) {
        if (canOpenChest(p)) return "Сундук наполнен!";
        LocalDateTime date = LocalDateTime.now();
        LocalDateTime date1 = LocalDateTime.parse(
                MainPlugin.me.player.getPlayer(p).getLastEverydayChest(),
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")).plusHours(24);
        long s = Duration.between(date, date1).toSeconds();
        return String.format("%d:%02d:%02d", s / 3600, (s % 3600) / 60, (s % 60));
    }

    public void skipChest(Player p) {
        Date date1 = Calendar.getInstance().getTime();
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date1);
        calendar.add(Calendar.HOUR_OF_DAY,-24);
        MainPlugin.me.player.getPlayer(p).setLastEverydayChest(
                new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(calendar.getTime()));
    }

    @EventHandler
    public void onChunkLoad(PlayerChunkLoadEvent e) {
        if (MainPlugin.me.resourcepack.has_rp.containsKey(e.getPlayer().getUniqueId()))
            if (e.getWorld().getName().equals("hub"))
                if (chunks.contains(e.getChunk()))
                    sendMegaBox(e.getPlayer());
    }

    @EventHandler
    public void onMove(PlayerChunkUnloadEvent e) {
        if (chunks.contains(e.getChunk()))
            loaded.remove(e.getPlayer().getName());
    }

    @EventHandler
    public void onLoaded(ResourcePackLoadedEvent e) {
        if (MainPlugin.me.auth.isLogged(e.getPlayer().getName()))
            sendMegaBox(e.getPlayer());
    }

    @EventHandler
    public void onPreWorldTP(WorldPreTeleportEvent e) {
        if (e.getFrom() != null && e.getFrom().getWorldName().equals("hub")) {
            for (WheelInventory i : views) {
                if (i.player.getName().equals(e.getPlayer().getName())) {
                    i.stopWheel();
                    i.failClose();
                    break;
                }
            }
        } else if (e.getTo() != null && e.getTo().getWorldName().equals("hub")) {
            time_holo.setTextFor(e.getPlayer(), LegacyColor.GRAY + LegacyColor.BOLD +timeBeforeChest(e.getPlayer()));
        }
    }

    public void genErrorMenu(Player player) {
        ButtonMenu menu = new ButtonMenu(
                MainPlugin.me.resourcepack.hasResourcePack(player)?(CustomTextures.me.getCustomMenu("wheel_error")):
                        LegacyColor.RED + LegacyColor.STRIKETHROUGH +"Ежедневный сундук",3,plugin);

        menu.add((p) -> {
                    PlayerManager.PlayerField f = MainPlugin.me.player.getPlayer(p);
                    if (!canOpenChest(p) && f.getBlins() >= 20) {
                        sendActionBar(player, LegacyColor.GREEN + "Вы пропустили время ящика!");
                        f.minusBlins(20);
                        skipChest(p);
                    } else {
                        MainPlugin.sendBlinsAD(p);
                    }
                    return true;
                }, CustomTextures.me.setCustomModel(new ItemStack(Material.ORANGE_DYE), "blins_2"), 1, 1,
                LegacyColor.GOLD + "Пропустить время",
                LegacyColor.GOLD + LegacyColor.BOLD + "20"+blins(player));

        if ((MainPlugin.isNewYear() && !MainPlugin.me.player.getPlayer(player).getChristmasChestOpened()) || player.getName().equals("TheMixRay")) {
            menu.add((p) -> {
                        createChristmasInventory(p);
                        return true;
                    }, CustomTextures.me.setCustomModel(new ItemStack(Material.GLOW_BERRIES), "christmas_candy"), 4, 1,
                    LegacyColor.WHITE + "Открыть новогодний подарок");
        } else {
            menu.add((p) -> {
                        genErrorMenu(p);
                        return true;
                    }, new ItemStack(Material.PAPER), 4, 1,
                    LegacyColor.WHITE + "Сундук не наполнен!",
                    LegacyColor.GRAY + "Осталось:",
                    LegacyColor.GRAY + longTimeBeforeChest(player));
        }

        menu.add((p) -> {
                    MainPlugin.me.menu.genDonateMenu(p,()->{genErrorMenu(p);});
                    return true;
                },enchantedItem(new ItemStack(Material.GOLD_BLOCK)),7,1,
                LegacyColor.YELLOW +"Экономика и донат", LegacyColor.GOLD +"Монеты, блины и привилегии");

        menu.open(player, false);
    }

    public ChristmasWheelInventory createChristmasInventory(Player p) {
        everyday_chest.getWorld().playSound(everyday_chest,Sound.BLOCK_CHEST_OPEN,1,1);

        List<WheelItem> wit = new ArrayList<>();
        SomeUtil.rand = new Random();
        int[] st;
        while (wit.size() < 30) {
            st = SomeUtil.rand.ints(christmas_items.size(),
                    0,1000).toArray();
            int n = 0;
            for (WheelItem i : christmas_items) {
                int in = st[n];
                if (in > i.percent*10) {
                    wit.add(i);
                    if (wit.size() == 30) break;
                }
                n++;
            }
        }
        if (wit.size() > 30) wit = wit.subList(0,30);

        Inventory inv;
        if (MainPlugin.me.resourcepack.hasResourcePack(p))
            inv = Bukkit.getServer().createInventory(null, 9 * 3, CustomTextures.me.getCustomMenu("wheel"));
        else inv = Bukkit.getServer().createInventory(null, 9 * 3, "Новогодний ящик");

        if (!MainPlugin.me.resourcepack.hasResourcePack(p)) {
            ItemStack none_item = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
            ItemMeta none_meta = none_item.getItemMeta();
            none_meta.setDisplayName(LegacyColor.GRAY +"Пусто");
            none_item.setItemMeta(none_meta);

            ItemStack arrow_item = new ItemStack(Material.ARMOR_STAND);
            ItemMeta arrow_meta = arrow_item.getItemMeta();
            arrow_meta.setDisplayName(LegacyColor.YELLOW +"Стрелка");
            arrow_item.setItemMeta(arrow_meta);

            for (int i = 0; i < 4; i++)
                inv.setItem(index(List.of(i, 0)), none_item);
            for (int i = 0; i < 4; i++)
                inv.setItem(index(List.of(5 + i, 0)), none_item);
            for (int i = 0; i < 4; i++)
                inv.setItem(index(List.of(i, 2)), none_item);
            for (int i = 0; i < 4; i++)
                inv.setItem(index(List.of(5 + i, 2)), none_item);

            inv.setItem(index(List.of(4, 0)), arrow_item);
            inv.setItem(index(List.of(4, 2)), arrow_item);
        }

        ChristmasWheelInventory wi = new ChristmasWheelInventory(inv,p.openInventory(inv),wit,p);
        wi.startWheel();
        return wi;
    }

    public WheelInventory createInventory(Player p) {
        everyday_chest.getWorld().playSound(everyday_chest,Sound.BLOCK_CHEST_OPEN,1,1);

        List<WheelItem> wit = new ArrayList<>();
        SomeUtil.rand = new Random();
        int[] st;
        if (!firstOpenChest(p)) {
            while (wit.size() < 30) {
                st = SomeUtil.rand.ints(items.size(),
                        0,1000).toArray();
                int n = 0;
                for (WheelItem i : items) {
                    int in = st[n];
                    if (in <= i.percent*10) {
                        wit.add(i);
                        if (wit.size() == 30) break;
                    }
                    n++;
                }
            }
        } else {
            while (wit.size() < 30) {
                while (wit.size() < 30) {
                    st = SomeUtil.rand.ints(items.size(),
                            0,1000).toArray();
                    int n = 0;
                    for (WheelItem i : items) {
                        int in = st[n];
                        if (in > i.percent*10) {
                            wit.add(i);
                            if (wit.size() == 30) break;
                        }
                        n++;
                    }
                }
            }
        }
        if (wit.size() > 30) wit = wit.subList(0,30);

        int hats = 0; for (WheelItem i:wit) if (i.type.equals("hat")) hats++;
        if (hats < 3) {
            while (hats < 3) {
                for (WheelItem i:items) {
                    if (i.type.equals("hat")) {
                        if (SomeUtil.randint(0,2) == 1) {
                            while (true) {
                                int r = SomeUtil.randint(0, wit.size() - 1);
                                if (!wit.get(r).type.equals("hat")) {
                                    wit.set(r, i);
                                    break;
                                }
                            }
                            hats++;
                            if (hats >= 3) break;
                        }
                    }
                }
            }
        }

        int pets = 0; for (WheelItem i:wit) if (i.type.equals("pet")) pets++;
        if (pets < 5) {
            while (pets < 5) {
                for (WheelItem i:items) {
                    if (i.type.equals("pet")) {
                        if (SomeUtil.randint(0,2) == 1) {
                            while (true) {
                                int r = SomeUtil.randint(0, wit.size() - 1);
                                if (!wit.get(r).type.equals("pet")) {
                                    wit.set(r, i);
                                    break;
                                }
                            }
                            pets++;
                            if (pets >= 5) break;
                        }
                    }
                }
            }
        }

        Inventory inv;
        if (MainPlugin.me.resourcepack.hasResourcePack(p))
            inv = Bukkit.getServer().createInventory(null, 9 * 3, CustomTextures.me.getCustomMenu("wheel"));
        else inv = Bukkit.getServer().createInventory(null, 9 * 3, "Ежедневный сундук");

        if (!MainPlugin.me.resourcepack.hasResourcePack(p)) {
            ItemStack none_item = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
            ItemMeta none_meta = none_item.getItemMeta();
            none_meta.setDisplayName(LegacyColor.GRAY +"Пусто");
            none_item.setItemMeta(none_meta);

            ItemStack arrow_item = new ItemStack(Material.ARMOR_STAND);
            ItemMeta arrow_meta = arrow_item.getItemMeta();
            arrow_meta.setDisplayName(LegacyColor.YELLOW +"Стрелка");
            arrow_item.setItemMeta(arrow_meta);

            for (int i = 0; i < 4; i++)
                inv.setItem(index(List.of(i, 0)), none_item);
            for (int i = 0; i < 4; i++)
                inv.setItem(index(List.of(5 + i, 0)), none_item);
            for (int i = 0; i < 4; i++)
                inv.setItem(index(List.of(i, 2)), none_item);
            for (int i = 0; i < 4; i++)
                inv.setItem(index(List.of(5 + i, 2)), none_item);

            inv.setItem(index(List.of(4, 0)), arrow_item);
            inv.setItem(index(List.of(4, 2)), arrow_item);
        }

        WheelInventory wi = new WheelInventory(inv,p.openInventory(inv),wit,p);
        wi.startWheel();
        return wi;
    }

    public int index(List<Integer> l) {
        return l.get(1)*9+l.get(0);
    }

    public class WheelBlinsCallback implements WheelCallback {
        public int blins;
        public WheelBlinsCallback(int blins) {
            this.blins = blins;
        }
        public ItemStack run(Player p) {
            MainPlugin.me.player.getPlayer(p).plusBlins(blins);
            return null;
        }
    }

    public class WheelHatCallback implements WheelCallback {
        public String hat;
        public WheelHatCallback(String hat) {
            this.hat = hat;
        }
        public ItemStack run(Player p) {
            MainPlugin.me.sgplus.addHatForce(p,hat);
            sendSuccess(p,"Вы получили шляпу "+ LegacyColor.GREEN + LegacyColor.BOLD +MainPlugin.me.sgplus.hat_options.get(hat).get(0));
            sendAlert(p,"Наденьте её в магазине шляп в хабе");
            return null;
        }
    }

    public interface WheelCallback {
        ItemStack run(Player p);
    }

    public class WheelItem {
        public ItemStack item;
        public WheelCallback callback;
        public double percent;
        public String type;

        public WheelItem(ItemStack item,
                         WheelCallback callback,
                         double percent,
                         String type) {
            this.item = item;
            this.callback = callback;
            this.percent = percent;
            this.type = type;
        }

        public WheelItem(ItemStack item,
                         WheelCallback callback,
                         double percent) {
            this.item = item;
            this.callback = callback;
            this.percent = percent;
            this.type = "default";
        }

        public WheelItem(ItemStack item,double percent,String type) {
            this.item = item;
            this.callback = p -> item;
            this.percent = percent;
            this.type = type;
        }

        public WheelItem(ItemStack item,double percent) {
            this.item = item;
            this.callback = p -> item;
            this.percent = percent;
            this.type = "default";
        }

        public String toString() {
            return "{WheelItem:{item:"+item+",callback:"+callback+",percent:"+percent+"}}";
        }
    }

    public class WheelInventory {
        public Inventory inventory;
        public InventoryView view;
        public List<WheelItem> items;
        public Player player;

        public List<WheelItem> now_items;
        public int pos;

        public WheelInventory(Inventory inventory,
                              InventoryView view,
                              List<WheelItem> items,
                              Player player) {
            this.inventory = inventory;
            this.view = view;
            this.items = items;
            this.player = player;

            this.now_items = new ArrayList<>();
            this.pos = 0;
            this.tickInventory();

            views.add(this);
        }

        public void tickInventory() {
            List<WheelItem> i = new ArrayList<>();
            for (int j = 0; j < items.size(); j++) {
                int n = j+pos;
                n = n-(Math.round(n/items.size())*items.size());
                i.add(items.get(n));
            }
            for (int j = 0; j < 9; j++)
                inventory.setItem(9+j,i.get(j).item);
            player.updateInventory();
            now_items = i;
        }

        public void completeClose(WheelItem i) {
            ItemStack item = i.callback.run(player);
            if (item != null) SomeUtil.giveItem(player, item);
            player.playSound(player.getLocation(),Sound.BLOCK_NOTE_BLOCK_PLING,2F,1F);
            MainPlugin.me.player.getPlayer(player)
                    .setLastEverydayChest(
                            new SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
                                    .format(Calendar.getInstance().getTime()));
            time_holo.setTextFor(player, LegacyColor.GRAY + LegacyColor.BOLD +timeBeforeChest(player));
            views.remove(this);
            view.close();
            if (MainPlugin.me.resourcepack.hasResourcePack(player))
                sendCloseMegaBox(player);
        }

        public void failClose() {
            if (views.contains(this)) {
                views.remove(this);
                view.close();
                if (MainPlugin.me.resourcepack.hasResourcePack(player))
                    sendCloseMegaBox(player);
            }
        }

        public void stopWheel() {
            pos = -1;
        }

        public void startWheel() {
            BukkitScheduler scheduler = Bukkit.getScheduler();

            final Runnable[] runnable = {null};

            int total = SomeUtil.randint(20,40);
            final double[] interval = {total/4};
            pos = 0;

            runnable[0] = () -> {
                if (pos == -1) return;
                if (pos >= total) {
                    stopWheel();
                    completeClose(now_items.get(4));
                    return;
                }
                interval[0] = interval[0] * 1.05;
                pos += 1;
                tickInventory();
                player.playSound(player.getLocation(),Sound.BLOCK_NOTE_BLOCK_XYLOPHONE,2F,0.75F);
                scheduler.runTaskLater(plugin, runnable[0], (int)interval[0]);
            };

            scheduler.runTaskLater(plugin,runnable[0],(int)interval[0]);
        }
    }

    public class ChristmasWheelInventory extends WheelInventory {
        public ChristmasWheelInventory(Inventory inventory,
                                       InventoryView view,
                                       List<WheelItem> items,
                                       Player player) {
            super(inventory, view, items, player);
        }

        public void completeClose(WheelItem i) {
            ItemStack item = i.callback.run(player);
            if (item != null) SomeUtil.giveItem(player, item);
            player.playSound(player.getLocation(),Sound.BLOCK_NOTE_BLOCK_PLING,2F,1F);
            MainPlugin.me.player.getPlayer(player).setChristmasChestOpened(true);
            views.remove(this);
            view.close();
        }

        public void failClose() {
            if (views.contains(this)) {
                views.remove(this);
                view.close();
            }
        }
    }
}
