package ru.themixray.mainplugin.util;

import de.tr7zw.nbtapi.NBT;
import de.tr7zw.nbtapi.NBTItem;
import io.papermc.paper.datacomponent.item.CustomModelData;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.components.CustomModelDataComponent;
import ru.themixray.mainplugin.MainPlugin;

import java.util.*;

public class CustomTextures {
    public static CustomTextures me;

    private UnrealConfig conf;
    private Map<String, Character> custom_chars;
    private Map<String, Map<String, Integer>> custom_models;
    private Map<Integer, Character> spaces;

    public CustomTextures() {
        me = this;

        conf = new UnrealConfig(MainPlugin.me, "custom_textures.yml");

        loadConf();
    }

    public void reload() {
        conf.reload();
        loadConf();
    }

    public UnrealConfig getConf() {
        return conf;
    }

    public void loadConf() {
        custom_chars = new HashMap<>();
        for (Map.Entry<Object, Object> en : ((Map<Object, Object>) conf.get("chars")).entrySet()) {
            custom_chars.put((String) en.getKey(), ((String) en.getValue()).charAt(0));
        }
        spaces = new HashMap<>();
        for (Map.Entry<Object, Object> en : ((Map<Object, Object>) conf.get("spaces")).entrySet()) {
            spaces.put(((Number) en.getKey()).intValue(), ((String) en.getValue()).charAt(0));
        }
        custom_models = new HashMap<>();
        for (Map.Entry<Object, Object> en : ((Map<Object, Object>) conf.get("models")).entrySet()) {
            HashMap<String, Integer> models = new HashMap<>();
            for (Map.Entry<Object, Object> en2 : ((Map<Object, Object>)en.getValue()).entrySet()) {
                models.put((String) en2.getKey(), ((Number) en2.getValue()).intValue());
            }
            custom_models.put((String) en.getKey(), models);
        }
    }

    public String getCustomChar(String key) {
        return String.valueOf(custom_chars.get(key));
    }

    public String getCustomMenu(String key) {
        return LegacyColor.RESET + LegacyColor.WHITE + spaces.get(-8) + getCustomChar("ui/menu/"+key);
    }

    public ItemStack getCustomIcon(Player player, Material default_type, String icon_name, String name, String... desc) {
        return MainPlugin.me.resourcepack.hasResourcePack(player) ?
                setCustomModel(SomeUtil.renameItem(new ItemStack(Material.RABBIT_FOOT), name, desc), icon_name) :
                SomeUtil.renameItem(new ItemStack(default_type), name, desc);
    }

    public ItemStack getCustomIcon(Player player, Material default_type, String icon_name) {
        return MainPlugin.me.resourcepack.hasResourcePack(player) ?
                setCustomModel(new ItemStack(Material.RABBIT_FOOT), icon_name) :
                new ItemStack(default_type);
    }

    public ItemStack getCustomIcon(String icon_name) {
        return setCustomModel(new ItemStack(Material.RABBIT_FOOT), icon_name);
    }

    public ItemStack setCustomModel(ItemStack item, String name) {
        ItemMeta meta = item.getItemMeta();
        meta.setItemModel(new NamespacedKey("custom", name));
        item.setItemMeta(meta);
        NBTItem nbt = new NBTItem(item);
        nbt.setInteger("CustomModelData", custom_models.getOrDefault(item.getType().name().toLowerCase(), Map.of()).getOrDefault(name, 0));
        return nbt.getItem();
    }

    public String getCustomModel(ItemStack item) {
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            if (meta.getItemModel() != null && Objects.equals(meta.getItemModel().getNamespace(),"custom")) {
                return meta.getItemModel().getKey();
            }

            String mat = item.getType().name().toLowerCase();
            if (custom_models.containsKey(mat)) {
                NBTItem nbt = new NBTItem(item);
                if (nbt.hasTag("CustomModelData")) {
                    int cmd = nbt.getInteger("CustomModelData");

                    for (Map.Entry<String, Integer> entry : custom_models.get(mat).entrySet()) {
                        if (entry.getValue() == cmd) {
                            return entry.getKey();
                        }
                    }
                }
            }
        }
        return null;
    }

    public List<String> getRanks() {
        Map<Integer,String> ranks = new HashMap<>();
        for (Map.Entry<String, Character> en : custom_chars.entrySet()) {
            if (en.getKey().startsWith("ranks/")) {
                ranks.put(Integer.valueOf(en.getKey().substring(6)), String.valueOf(en.getValue()));
            }
        }
        return new TreeMap<>(ranks).values().stream().toList();
    }

    public Map<String, String> getEmojis() {
        Map<String,String> emojis = new HashMap<>();
        for (Map.Entry<String, Character> en : custom_chars.entrySet()) {
            if (en.getKey().startsWith("emojis/")) {
                emojis.put(en.getKey().substring(7), String.valueOf(en.getValue()));
            }
        }
        return SomeUtil.sortByValue(emojis);
    }
}