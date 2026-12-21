package ru.themixray.mainplugin.util;

import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Item;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.util.io.BukkitObjectInputStream;
import org.bukkit.util.io.BukkitObjectOutputStream;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.yaml.snakeyaml.external.biz.base64Coder.Base64Coder;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.lang.reflect.Method;
import java.sql.PreparedStatement;
import java.util.*;

public class SerializerItemStack {
    public static String serialize(ItemStack[] items) {
        return "23"+newSerialize(items);
    }

    public static ItemStack[] deserialize(String data) {
        if (data.startsWith("23")) {
            try {
                return newDeserialize(data.substring(2));
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return oldDeserialize(data);
    }


    private static String newSerialize(ItemStack[] items) throws IllegalStateException {
        try {
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            BukkitObjectOutputStream dataOutput = new BukkitObjectOutputStream(outputStream);

            dataOutput.writeInt(items.length);

            for (int i = 0; i < items.length; i++)
                dataOutput.writeObject(items[i]);

            dataOutput.close();
            return Base64Coder.encodeLines(outputStream.toByteArray());
        } catch (Exception e) {
            throw new IllegalStateException("Unable to save item stacks.", e);
        }
    }

    private static ItemStack[] newDeserialize(String data) throws IOException {
        try {
            ByteArrayInputStream inputStream = new ByteArrayInputStream(Base64Coder.decodeLines(data));
            BukkitObjectInputStream dataInput = new BukkitObjectInputStream(inputStream);
            ItemStack[] items = new ItemStack[dataInput.readInt()];

            for (int i = 0; i < items.length; i++)
                items[i] = (ItemStack) dataInput.readObject();

            dataInput.close();
            return items;
        } catch (ClassNotFoundException e) {
            throw new IOException("Unable to decode class type.", e);
        }
    }

    private static String oldSerialize(ItemStack[] items) {
        List<Map<String,Object>> j = new ArrayList<>();

        for (ItemStack i:items) {
            if (i != null) {
                Map<String,Object> s = i.serialize();
                s.put("meta",i.getItemMeta().serialize());
                j.add(s);
            } else {
                j.add(null);
            }
        }

        return new JSONArray(j).toString();
    }

    private static ItemStack[] oldDeserialize(String data) {
        List<ItemStack> its = new ArrayList<>();
        JSONArray raw = new JSONArray(data);
        for (int i = 0; i < raw.length(); i++) {
            Object r = raw.get(i);
            if (r != null && !JSONObject.NULL.equals(r)) {
                JSONObject o = (JSONObject) raw.get(i);
                Map<String, Object> m = oldToMap(o);
                ItemStack ii = ItemStack.deserialize(m);
                ii.setItemMeta(oldDeserializeItemMeta((Map<String, Object>) m.get("meta")));
                its.add(ii);
            } else {
                its.add(null);
            }
        }
        return its.toArray(new ItemStack[]{});
    }

    private static List<Object> oldToList(JSONArray array) throws JSONException {
        List<Object> list = new ArrayList<Object>();
        for(int i = 0; i < array.length(); i++) {
            Object value = array.get(i);
            if (value instanceof JSONArray) {
                value = oldToList((JSONArray) value);
            }
            else if (value instanceof JSONObject) {
                value = oldToMap((JSONObject) value);
            }
            list.add(value);
        }   return list;
    }

    private static Map<String, Object> oldToMap(JSONObject jsonobj)  throws JSONException {
        Map<String, Object> map = new HashMap<String, Object>();
        Iterator<String> keys = jsonobj.keys();
        while(keys.hasNext()) {
            String key = keys.next();
            Object value = jsonobj.get(key);
            if (value instanceof JSONArray) {
                value = oldToList((JSONArray) value);
            } else if (value instanceof JSONObject) {
                value = oldToMap((JSONObject) value);
            }
            map.put(key, value);
        }   return map;
    }

    private static ItemMeta oldDeserializeItemMeta(Map<String, Object> map) {
        ItemMeta meta = null;
        try {
            Class[] craftMetaItemClasses = Class.forName("org.bukkit.craftbukkit.v1_21_R5.inventory.CraftMetaItem").getDeclaredClasses();
            for (Class craftMetaItemClass : craftMetaItemClasses) {
                if (!craftMetaItemClass.getSimpleName().equals("SerializableMeta"))
                    continue;

                Method deserialize = craftMetaItemClass.getMethod("deserialize", Map.class);
                meta = (ItemMeta) deserialize.invoke(null, map);

                if (map.containsKey("enchants")) {
                    String string = map.get("enchants").toString().replace("{", "").replace("}", "").replace("\"", "");
                    for (String s : string.split(",")) {
                        String[] split = s.split(":");
                        Enchantment enchantment = Enchantment.getByName(split[0]);
                        int level = Integer.parseInt(split[1]);
                        meta.addEnchant(enchantment, level, true);
                    }
                }
            }
        } catch (Exception e) {}
        return meta;
    }
}
