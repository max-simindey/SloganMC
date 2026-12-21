package ru.themixray.mainplugin.util;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.wrappers.WrappedChatComponent;
import com.comphenix.protocol.wrappers.WrappedDataValue;
import com.comphenix.protocol.wrappers.WrappedDataWatcher;
import com.comphenix.protocol.wrappers.WrappedWatchableObject;
import eu.endercentral.crazy_advancements.advancement.AdvancementDisplay;
import eu.endercentral.crazy_advancements.advancement.ToastNotification;
import io.papermc.paper.command.brigadier.MessageComponentSerializer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.ComponentIteratorType;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.serializer.json.JSONComponentSerializer;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.map.MapFont;
import org.bukkit.util.BoundingBox;
import org.bukkit.util.Vector;
import org.bukkit.util.VoxelShape;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.util.menu.ButtonMenu;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;

public class SomeUtil {
    public static Random rand = new Random();
    public static Map<Integer,String> protocol_version_names =
            new MapBuilder<Integer,String>().put(765,"1.20.4")
                    .put(764,"1.20.2").put(763,"1.20.1")
                    .put(762,"1.19.4").put(761,"1.19.3")
                    .put(760,"1.19.2").put(759,"1.19")
                    .put(758,"1.18.2").put(757,"1.18.1")
                    .put(756,"1.17.1").put(755,"1.17")
                    .put(754,"1.16.5").put(753,"1.16.3")
                    .put(752,"1.16.3-rc1").put(751,"1.16.2")
                    .put(750,"1.16.2-rc2").put(749,"1.16.2-rc1")
                    .put(748,"1.16.2-pre3").put(746,"1.16.2-pre2")
                    .put(744,"1.16.2-pre1").put(743,"20w30a")
                    .put(741,"20w29a").put(740,"20w28a")
                    .put(738,"20w27a").put(736,"1.16.1")
                    .put(735,"1.16").build();
    public static MapFont map_font = new MapFont();

    public interface Editor<A,B> {
        B edit(A a);
    }

    public static boolean reduceItemStack(ItemStack item, int amount, Player player) {
        PlayerInventory inv = player.getInventory();

        int total_amount = 0;

        for (int i = 0; i < inv.getSize(); i++) {
            ItemStack slot_item = inv.getItem(i);
            if (slot_item != null && slot_item.isSimilar(item)) {
                total_amount += slot_item.getAmount();
            }
        }

        if (total_amount < amount) return false;

        AtomicInteger left = new AtomicInteger(amount);

        Function<ItemStack, ItemStack> reduce_slot = (ItemStack slot_item) -> {
            int left_amount = Math.min(left.get(), slot_item.getAmount());

            if (left.get() <= 0) return slot_item;
            if (!slot_item.isSimilar(item)) return slot_item;

            left.addAndGet(-left_amount);

            if (slot_item.getAmount() > left_amount) {
                slot_item.setAmount(slot_item.getAmount() - left_amount);
                return slot_item;
            }
            return null;
        };

        inv.setItemInMainHand(reduce_slot.apply(inv.getItemInMainHand()));

        for (int i = 0; i < inv.getSize(); i++) {
            if (inv.getHeldItemSlot() != i) {
                inv.setItem(i, reduce_slot.apply(Optional.ofNullable(inv.getItem(i)).orElse(new ItemStack(Material.AIR)).clone()));
            }
        }

        return true;
    }

    public static <A,B> List<B> foreach(List<A> list_a, Editor<A,B> editor) {
        List<B> list_b = new ArrayList<>();

        for (A a : list_a)
            list_b.add(editor.edit(a));

        return list_b;
    }

    public static <A,B> B[] foreach(A[] list_a, Editor<A,B> editor) {
        return (B[]) foreach(Arrays.asList(list_a), editor).toArray();
    }

//    public String dumpJson(Object o) {
//        return Json.create.serialize(o);
//    }
//
//    public Object loadJson(String o) {
//        return JSONObject(o);
//    }

    public static ArmorStand spawnHologram(TextComponent text, Location loc) {
        return loc.getWorld().spawn(loc, ArmorStand.class, (a) -> {
            a.setMarker(true);
            a.setInvisible(true);
            a.setSmall(true);
            a.setCollidable(false);
            a.setGravity(false);
            a.setCustomNameVisible(true);
            a.customName(text);
            a.setSilent(true);
            a.setCanPickupItems(false);
            a.setPersistent(true);
            a.setInvulnerable(true);
        });
    }

    public static ArmorStand spawnHologram(String text, Location loc) {
        return spawnHologram(Component.text(text), loc);
    }

    public static <V> Collection<V> repeat(Collection<V> list, int times) {
        Collection<V> res = new ArrayList<>();
        for (int i = 0; i < times; i++)
            res.addAll(list);
        return res;
    }

    public static Vector parseVector(String s) {
        String[] ss = s.split(",");
        return new Vector(
                Integer.parseInt(ss[0]),
                Integer.parseInt(ss[1]),
                Integer.parseInt(ss[2]));
    }

    public static String serializeVector(Vector s) {
        return s.getBlockX()+","+s.getBlockY()+","+s.getBlockZ();
    }
    
    public static int randint(int min,int max) {
        return rand.nextInt((max - min) + 1) + min;
    }

    public static int positive(int v) {
        if (v < 0) return v*-1;
        return v;
    }

    public static <T> T randelem(List<T> list) {
        return list.get(rand.nextInt(list.size()));
    }

    public static String randstr(int size,char[] letters) {
        StringBuilder builder = new StringBuilder();
        int[] ints = rand.ints(size,0,
                letters.length-1).toArray();
        for (int i = 0; i < size; i++) builder.append(letters[ints[i]]);
        return builder.toString();
    }

    public static String randstr(int size,String letters) {
        return randstr(size,letters.toCharArray());
    }

    public static String randstr(int size) {
        return randstr(size,"qwertyuiopasdfghjklzxcvbnmQWERTYUIOPASDFGHJKLZXCVBNM1234567890");
    }

    public static void sendActionBar(Player p, String text) {
        p.spigot().sendMessage(
            net.md_5.bungee.api.ChatMessageType.ACTION_BAR,
            new net.md_5.bungee.api.chat.TextComponent(text));
    }

    public static boolean isNormStr(String s,String n) {
        for (int i = 0; i < s.length(); i++)
            if (!n.contains(String.valueOf(s.charAt(i)))) return false;
        return true;
    }

    public static boolean isNormStr(String s) {
        return isNormStr(s,"QWERTYUIOPASDFGHJKLZXCVBNMqwertyuiopasdfghjklzxcvbnm1234567890");
    }

    public static int[] randints(int size, int min, int max) {
        return randints(size,min,max,true);
    }

    public static int[] randints(int size, int min, int max, boolean can_repeat) {
        if (can_repeat) {
            return rand.ints(size, min, max+1).toArray();
        } else {
            ArrayList<Integer> numbers = new ArrayList<>();
            PrimitiveIterator.OfInt intds = rand.ints(min, max+1).iterator();
            while (numbers.size() < size) {
                int random = intds.next();
                if (!numbers.contains(random)) {
                    numbers.add(random);
                }
            }
            int[] ints = new int[size];
            for (int i = 0; i < size; i++)
                ints[i] = numbers.get(i);
            return ints;
        }
    }

    public static void sendToast(Player player,
                                 ItemStack item,
                                 TextComponent description) {
        new ToastNotification(item, JSONComponentSerializer.json().serialize(description),
                AdvancementDisplay.AdvancementFrame.GOAL).send(player);
    }

    public static void sendChallengeToast(Player player,
                                          ItemStack item,
                                          TextComponent description) {
        new ToastNotification(item, JSONComponentSerializer.json().serialize(description),
                AdvancementDisplay.AdvancementFrame.CHALLENGE).send(player);
    }

    public static PacketContainer changeNamePacket(String text, Entity entity) {
        PacketContainer packet2 = new PacketContainer(PacketType.Play.Server.ENTITY_METADATA);
        packet2.getIntegers().write(0, entity.getEntityId());

        Optional<?> opt = Optional.of(WrappedChatComponent.fromChatMessage(text)[0].getHandle());

        WrappedDataWatcher watcher = WrappedDataWatcher.getEntityWatcher(entity).deepClone();
        watcher.setObject(new WrappedDataWatcher.WrappedDataWatcherObject(2, WrappedDataWatcher.Registry.getChatComponentSerializer(true)),opt);
        watcher.setObject(new WrappedDataWatcher.WrappedDataWatcherObject(3, WrappedDataWatcher.Registry.get(Boolean.class)),true);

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
        return packet2;
    }

    public static PacketContainer changeTeleportPacket(Location loc, Entity entity) {
        PacketContainer packet2 = new PacketContainer(PacketType.Play.Server.ENTITY_TELEPORT);
        packet2.getIntegers().write(0, entity.getEntityId());

        packet2.getDoubles().write(0, loc.getX());
        packet2.getDoubles().write(1, loc.getY());
        packet2.getDoubles().write(2, loc.getZ());

        packet2.getBytes().write(0, (byte) ((int) (loc.getYaw() * 256.0F / 360.0F)));
        packet2.getBytes().write(1, (byte) ((int) (loc.getPitch() * 256.0F / 360.0F)));
        return packet2;
    }


    public static Location lookAt(Location loc, Location lookat) {
        //Clone the loc to prevent applied changes to the input loc
        loc = loc.clone();

        // Values of change in distance (make it relative)
        double dx = lookat.getX() - loc.getX();
        double dy = lookat.getY() - loc.getY();
        double dz = lookat.getZ() - loc.getZ();

        // Set yaw
        if (dx != 0) {
            // Set yaw start value based on dx
            if (dx < 0) {
                loc.setYaw((float) (1.5 * Math.PI));
            } else {
                loc.setYaw((float) (0.5 * Math.PI));
            }
            loc.setYaw((float) loc.getYaw() - (float) Math.atan(dz / dx));
        } else if (dz < 0) {
            loc.setYaw((float) Math.PI);
        }

        // Get the distance from dx/dz
        double dxz = Math.sqrt(Math.pow(dx, 2) + Math.pow(dz, 2));

        // Set pitch
        loc.setPitch((float) -Math.atan(dy / dxz));

        // Set values, convert to degrees (invert the yaw since Bukkit uses a different yaw dimension format)
        loc.setYaw(-loc.getYaw() * 180f / (float) Math.PI);
        loc.setPitch(loc.getPitch() * 180f / (float) Math.PI);

        return loc;
    }

    public static <K, V extends Comparable<? super V>> Map<K, V> sortByValue(Map<K, V> map) {
        List<Map.Entry<K, V>> list = new ArrayList<>(map.entrySet());
        list.sort(Map.Entry.comparingByValue());

        Map<K, V> result = new LinkedHashMap<>();
        for (Map.Entry<K, V> entry : list) {
            result.put(entry.getKey(), entry.getValue());
        }

        return result;
    }

    public static String hostnameToSubdomain(String hostname) {
        if (hostname == null) return null;
        if (hostname.contains("FML2"))
            hostname = hostname.replace("FML2","");
        if (hostname.endsWith(":25565"))
            hostname = hostname.replace(":25565","");
        if (hostname.endsWith(":30066"))
            hostname = hostname.replace(":30066","");
        if (hostname.endsWith(MainPlugin.ip)) {
            hostname = hostname.replace(MainPlugin.ip, "");
            if (!hostname.equals("")) {
                hostname = hostname.replace(".", "");
                if (isNormStr(hostname)) return hostname;
            }
        }
        return null;
    }

    public static boolean isCube(Block block) {
        VoxelShape voxelShape = block.getCollisionShape();
        BoundingBox boundingBox = block.getBoundingBox();
        return voxelShape.getBoundingBoxes().size() == 1
                && boundingBox.getWidthX() == 1.0
                && boundingBox.getHeight() == 1.0
                && boundingBox.getWidthZ() == 1.0;
    }

    public static ItemStack renameItem(ItemStack item, String name, String... lore) {
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(name);
        meta.setLore(List.of(lore));
        item.setItemMeta(meta);
        return item;
    }

    public static ItemStack hideFlags(ItemStack item) {
        ItemMeta meta = item.getItemMeta();
        meta.addItemFlags(
            ItemFlag.HIDE_ATTRIBUTES,
            ItemFlag.HIDE_ENCHANTS,
            ItemFlag.HIDE_UNBREAKABLE,
            ItemFlag.HIDE_DESTROYS,
            ItemFlag.HIDE_ARMOR_TRIM,
            ItemFlag.HIDE_DYE);
        item.setItemMeta(meta);
        return item;
    }

    private static boolean isBlockFace(BlockFace face, int x, int y, int z) {
        return face.getModX() == x && face.getModY() == y && face.getModZ() == z;
    }

    public static BlockFace createBlockFace(int x, int y, int z) {
        if (isBlockFace(BlockFace.NORTH,x,y,z)) return BlockFace.NORTH;
        else if (isBlockFace(BlockFace.EAST,x,y,z)) return BlockFace.EAST;
        else if (isBlockFace(BlockFace.SOUTH,x,y,z)) return BlockFace.SOUTH;
        else if (isBlockFace(BlockFace.WEST,x,y,z)) return BlockFace.WEST;
        else if (isBlockFace(BlockFace.UP,x,y,z)) return BlockFace.UP;
        else if (isBlockFace(BlockFace.DOWN,x,y,z)) return BlockFace.DOWN;
        else if (isBlockFace(BlockFace.NORTH_EAST,x,y,z)) return BlockFace.NORTH_EAST;
        else if (isBlockFace(BlockFace.NORTH_WEST,x,y,z)) return BlockFace.NORTH_WEST;
        else if (isBlockFace(BlockFace.SOUTH_EAST,x,y,z)) return BlockFace.SOUTH_EAST;
        else if (isBlockFace(BlockFace.SOUTH_WEST,x,y,z)) return BlockFace.SOUTH_WEST;
        else if (isBlockFace(BlockFace.WEST_NORTH_WEST,x,y,z)) return BlockFace.WEST_NORTH_WEST;
        else if (isBlockFace(BlockFace.NORTH_NORTH_WEST,x,y,z)) return BlockFace.NORTH_NORTH_WEST;
        else if (isBlockFace(BlockFace.NORTH_NORTH_EAST,x,y,z)) return BlockFace.NORTH_NORTH_EAST;
        else if (isBlockFace(BlockFace.EAST_NORTH_EAST,x,y,z)) return BlockFace.EAST_NORTH_EAST;
        else if (isBlockFace(BlockFace.EAST_SOUTH_EAST,x,y,z)) return BlockFace.EAST_SOUTH_EAST;
        else if (isBlockFace(BlockFace.SOUTH_SOUTH_EAST,x,y,z)) return BlockFace.SOUTH_SOUTH_EAST;
        else if (isBlockFace(BlockFace.SOUTH_SOUTH_WEST,x,y,z)) return BlockFace.SOUTH_SOUTH_WEST;
        else if (isBlockFace(BlockFace.WEST_SOUTH_WEST,x,y,z)) return BlockFace.WEST_SOUTH_WEST;
        return BlockFace.SELF;
    }

    public static interface LogicFunc {
        boolean run();
    }

    public static ItemStack enchantIf(ItemStack item, LogicFunc func) {
        return func.run() ? enchantedItem(item) : item;
    }

    public static OfflinePlayer getOfflinePlayer(String n) {
        Player player = Bukkit.getPlayer(n);
        if (player != null) return player;
        for (OfflinePlayer p:Bukkit.getOfflinePlayers())
            if (p != null && p.getName() != null && Objects.equals(p.getName(),n)) return p;
        return null;
    }

    public static ItemStack enchantedItem(ItemStack item) {
        item.addUnsafeEnchantment(Enchantment.BINDING_CURSE,0);
        ItemMeta meta = item.getItemMeta();
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        item.setItemMeta(meta);
        return item;
    }

    public static void giveItem(Player player, ItemStack... items) {
        for (ItemStack item : items) {
            int empty_slot = player.getInventory().firstEmpty();
            if (empty_slot < 0) {
                int slot = player.getInventory().first(item);
                if (slot < 0) {
                    player.getWorld().dropItem(player.getLocation(), item);
                } else {
                    player.getInventory().addItem(item);
                }
            } else {
                player.getInventory().addItem(item);
            }
        }
    }

    public static Location[] prepareLocations(Location loc1, Location loc2) {
        World w = loc1.getWorld();
        int x1 = loc1.getBlockX();
        int y1 = loc1.getBlockY();
        int z1 = loc1.getBlockZ();
        int x2 = loc2.getBlockX();
        int y2 = loc2.getBlockY();
        int z2 = loc2.getBlockZ();
        int xn, yn, zn, xx, yx, zx;
        if (x1 > x2) {xn = x2;xx = x1;
        } else { xn = x1;xx = x2;}
        if (y1 > y2) {yn = y2;yx = y1;
        } else {yn = y1;yx = y2;}
        if (z1 > z2) {zn = z2;zx = z1;
        } else {zn = z1;zx = z2;}
        return new Location[]
                {new Location(w, xn-15, yn, zn-15),
                        new Location(w, xx+15, yx, zx+15)};
    }

    public static void fillMenuVoid(ButtonMenu m) {
        List<String> dont_void = new ArrayList<>();
        for (ButtonMenu.button b:m.btns)
            dont_void.add(b.x + "x" + b.y);
        ItemStack empty = CustomTextures.me.setCustomModel(new ItemStack(Material.LIGHT_GRAY_STAINED_GLASS_PANE),"empty");
        for (int y = 0; y < m.rows; y++)
            for (int x = 0; x < 9; x++)
                if (!dont_void.contains(x + "x" + y))
                    m.add((p) -> false, empty, x, y, LegacyColor.GRAY + " ");
    }

    public static boolean isPosBetween(Location pos, Location[] zone) {
        return pos.getWorld().equals(zone[0].getWorld()) &&
                pos.getX() >= zone[0].getX() &&
                pos.getX() <= zone[1].getX() &&
                pos.getY() >= zone[0].getY() &&
                pos.getY() <= zone[1].getY() &&
                pos.getZ() >= zone[0].getZ() &&
                pos.getZ() <= zone[1].getZ();
    }

    public static boolean getLookingAt(Player player, LivingEntity livingEntity){
        Location eye = player.getEyeLocation();
        Vector toEntity = livingEntity.getEyeLocation().toVector().subtract(eye.toVector());
        return toEntity.normalize().dot(eye.getDirection()) > 0.99D;
    }

    public static List<Entity> getEntitiesLookingAt(Player player){
        List<Entity> entities = new ArrayList<>();
        for (Entity e : player.getNearbyEntities(10, 10, 10)) {
            if (e instanceof LivingEntity && !((LivingEntity)e).isInvisible()) {
                if (getLookingAt(player, (LivingEntity) e)) {
                    entities.add(e);
                }
            }
        }

        return entities;
    }

    public static TextComponent centerComponent(TextComponent text, int max_width) {
        int text_width = 0;
        for (Component c:text.iterable(ComponentIteratorType.DEPTH_FIRST))
            if (c instanceof TextComponent t)
                text_width += map_font.getWidth(t.content());

        String space_symbol = " ";
        int space_width = map_font.getWidth(space_symbol);

        int spaces = (max_width - text_width) / 2 / space_width;

        if (spaces > 0) {
            return Component.text(space_symbol.repeat(spaces)).append(text);
        }
        return text;
    }

    public static String fmt(String text, Object... objs) {
        int start = 0;
        int found = text.indexOf("{}", start);
        int index = 0;

        while (found >= 0) {
            String replacement = objs[index].toString();
            text = text.substring(0, found) + replacement + text.substring(found + 2);

            start = found + replacement.length();
            found = text.indexOf("{}", start);
            index++;
        }

        return text;
    }

    public static net.minecraft.network.chat.Component componentFromJson(String json) {
        return net.minecraft.network.chat.ComponentUtils.fromMessage(MessageComponentSerializer.message().serialize(JSONComponentSerializer.json().deserialize(json)));
    }
}
