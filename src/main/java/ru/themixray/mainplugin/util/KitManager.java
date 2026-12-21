package ru.themixray.mainplugin.util;

import org.bukkit.Material;
import org.bukkit.configuration.MemorySection;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.*;

public class KitManager {
    public List<Kit> kits;
    public Map<String, ItemStack> custom_items;

    public KitManager(MemorySection m,Map<String, ItemStack> custom_items) {
        this.custom_items = custom_items;
        kits = new ArrayList<>();
        for (Map.Entry<String,Object> e:m.getValues(false).entrySet())
            kits.add(new Kit(e.getKey(),(MemorySection) e.getValue()));
    }

    public Kit getKit(String name) {
        for (Kit k:kits) {
            if (k.name.equals(name)) {
                return k;
            }
        }
        return null;
    }

    public void setKit(Player p,String kit_name) {
        if (kit_name == null) return;
        setKit(p,getKit(kit_name));
    }

    public void setKit(Player p,Kit kit) {
        if (kit == null) return;
        kit.items.setToPlayer(p);
    }

    public ItemStack getItemFromRaw(MemorySection m) {
        if (m == null) return null;
        ItemStack item = null;
        String item_type = m.getString("type");
        if (item_type != null) {
            if (item_type.equals("item")) {
                Material material = Material.getMaterial(m.getString("material").toUpperCase());
                if (material != null) {
                    item = new ItemStack(material, m.getInt("count", 1));
                    if (m.contains("enchants"))
                        for (Map.Entry<String, Object> en : ((MemorySection) m.get("enchants")).getValues(true).entrySet())
                            item.addUnsafeEnchantment(Enchantment.getByName(en.getKey()),(int)en.getValue());
                }
            } else if (item_type.equals("custom")) {
                item = custom_items.get(m.getString("name"));
                item.setAmount(m.getInt("count",1));
            } else if (item_type.equals("potion")) {
                Material material = Material.getMaterial(m.getString("material").toUpperCase());
                if (material != null) {
                    PotionEffectType ptype = PotionEffectType.getByName(
                        m.getString("effect", "INSTANT_HEALTH").toUpperCase());
                    if (ptype != null) {
                        item = new ItemStack(material);
                        PotionMeta meta = (PotionMeta) item.getItemMeta();
                        meta.addCustomEffect(new PotionEffect(ptype,
                                m.getInt("duration",120),
                                m.getInt("amplifier", 0)),true);
                        item.setItemMeta(meta);
                    }
                }
            }
        }
        return item;
    }

    public class KitItems {
        private Map<String, MemorySection> m;
        public KitItems(Map<String,MemorySection> m) {
            this.m = m;
        }

        public ItemStack getHelmet() {
            return getItemFromRaw(m.get("helmet"));
        }
        public ItemStack getChestplate() {
            return getItemFromRaw(m.get("chestplate"));
        }
        public ItemStack getLeggings() {
            return getItemFromRaw(m.get("leggings"));
        }
        public ItemStack getBoots() {
            return getItemFromRaw(m.get("boots"));
        }
        public ItemStack getOffhand() {
            return getItemFromRaw(m.get("offhand"));
        }

        public ItemStack[] getContents() {
            ItemStack[] items = new ItemStack[41];
            for (int i = 0; i < 41; i++) {
                if (i == 40) {
                    items[i] = getItemFromRaw(m.get("offhand"));
                } else if (i == 39) {
                    items[i] = getItemFromRaw(m.get("helmet"));
                } else if (i == 38) {
                    items[i] = getItemFromRaw(m.get("chestplate"));
                } else if (i == 37) {
                    items[i] = getItemFromRaw(m.get("leggings"));
                } else if (i == 36) {
                    items[i] = getItemFromRaw(m.get("boots"));
                } else {
                    items[i] = getItemFromRaw(m.get("slot_"+i));
                }
            }
            return items;
        }

        public ItemStack[] getItems() {
            List<ItemStack> items = new ArrayList<>();
            int i = 0;
            for (String k:m.keySet()) {
                items.add(getItemFromRaw(m.get(k)));
                i++;
            }
            return items.toArray(new ItemStack[]{});
        }

        public void setToPlayer(Player p) {
            PlayerInventory inv = p.getInventory();
            for (Map.Entry<String,MemorySection> e:m.entrySet()) {
                if (e.getValue() == null) continue;
                if (e.getKey().equals("helmet")) {
                    if (inv.getHelmet() == null)
                        inv.setHelmet(getItemFromRaw(e.getValue()));
                    else SomeUtil.giveItem(p, getItemFromRaw(e.getValue()));
                } else if (e.getKey().equals("chestplate")) {
                    if (inv.getChestplate() == null)
                        inv.setChestplate(getItemFromRaw(e.getValue()));
                    else SomeUtil.giveItem(p, getItemFromRaw(e.getValue()));
                } else if (e.getKey().equals("leggings")) {
                    if (inv.getLeggings() == null)
                        inv.setLeggings(getItemFromRaw(e.getValue()));
                    else SomeUtil.giveItem(p, getItemFromRaw(e.getValue()));
                } else if (e.getKey().equals("boots")) {
                    if (inv.getBoots() == null)
                        inv.setBoots(getItemFromRaw(e.getValue()));
                    else SomeUtil.giveItem(p, getItemFromRaw(e.getValue()));
                } else if (e.getKey().equals("offhand")) {
                    if (inv.getItemInOffHand() == null ||
                            inv.getItemInOffHand().getType().isAir())
                        inv.setItemInOffHand(getItemFromRaw(e.getValue()));
                    else SomeUtil.giveItem(p, getItemFromRaw(e.getValue()));
                } else if (e.getKey().startsWith("slot_")) {
                    int s = Integer.parseInt(e.getKey().substring(5));
                    if (inv.getItem(s) == null)
                        inv.setItem(s, getItemFromRaw(e.getValue()));
                    else SomeUtil.giveItem(p, getItemFromRaw(e.getValue()));
                }
            }
        }
    }

    public class Kit {
        public String name;
        public String display_name;
        public int cost;
        public int timer;
        public KitItems items;

        public Kit(String n, MemorySection m) {
            name = n;
            display_name = m.getString("display_name");
            cost = m.getInt("cost",0);
            timer = m.getInt("timer",120);
            Map<String,MemorySection> mem = new HashMap<>();
            for (Map.Entry<String,Object> e:((MemorySection)
                    m.get("items")).getValues(false).entrySet())
                mem.put(e.getKey(),(MemorySection) e.getValue());
            items = new KitItems(mem);
        }
    }
}
