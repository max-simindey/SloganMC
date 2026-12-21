package ru.themixray.mainplugin.money;

import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockDropItemEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.inventory.*;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.inventory.*;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;
import ru.themixray.mainplugin.event.ClearCacheEvent;
import ru.themixray.mainplugin.money.commands.*;
import ru.themixray.mainplugin.util.ConfigReader;
import ru.themixray.mainplugin.util.CustomTextures;
import ru.themixray.mainplugin.util.LegacyColor;
import ru.themixray.mainplugin.util.SQLReader;
import ru.themixray.mainplugin.money.commands.*;
import ru.themixray.mainplugin.util.*;
import ru.themixray.mainplugin.MainPlugin;

import java.util.*;

import static org.bukkit.Bukkit.getPlayer;
import static ru.themixray.mainplugin.util.Icons.money;
import static ru.themixray.mainplugin.util.SendLog.sendAlert;
import static ru.themixray.mainplugin.util.SomeUtil.randint;

public class MoneyManager implements Listener {
    private JavaPlugin plugin;
    private FileConfiguration file;
    private ConfigReader conf;
    public List<MoneyBalance> balances = new ArrayList<>();
    public int bank;
    public SQLReader db;
    public WithdrawCommand withdraw;

    public MoneyManager(JavaPlugin plugin) {
        this.plugin = plugin;
        this.conf = new ConfigReader(plugin,"./","money.yml");
        this.conf.saveDefaultConfig(); this.file = this.conf.getConfig();

        this.db = MainPlugin.me.database;

        new PayCommand(this,plugin);
        new TaxCommand(this,plugin);
        new BalanceCommand(this,plugin);

        withdraw = new WithdrawCommand(this,plugin);
        new ReplenishCommand(this,plugin);
        this.bank = this.file.getInt("bank");
        Bukkit.getPluginManager().registerEvents(this,plugin);
    }

    public ItemStack tagGold(ItemStack item) {
        String date = "sloganmc.ru";
        if (item.getType().equals(Material.GOLD_BLOCK)) {
            item.addUnsafeEnchantment(Enchantment.BINDING_CURSE,0);
            ItemMeta meta = item.getItemMeta();
            meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
            meta.setLore(List.of(LegacyColor.GOLD + LegacyColor.BOLD +"х81"+money()));
            item.setItemMeta(meta);
            item = CustomTextures.me.setCustomModel(item,"money_3");
        } else if (item.getType().equals(Material.GOLD_INGOT)) {
            item.addUnsafeEnchantment(Enchantment.BINDING_CURSE,0);
            ItemMeta meta = item.getItemMeta();
            meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
            meta.setLore(List.of(LegacyColor.GOLD + LegacyColor.BOLD +"х9"+money()));
            item.setItemMeta(meta);
            item = CustomTextures.me.setCustomModel(item,"money_2");
        } else if (item.getType().equals(Material.GOLD_NUGGET)) {
            item.addUnsafeEnchantment(Enchantment.BINDING_CURSE,0);
            ItemMeta meta = item.getItemMeta();
            meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
            meta.setLore(List.of(LegacyColor.GOLD + LegacyColor.BOLD +"х1"+money()));
            item.setItemMeta(meta);
            item = CustomTextures.me.setCustomModel(item,"money_1");
        }
        return item;
    }
    public boolean isTagged(ItemStack item) {
        try {
            if (item.getType().equals(Material.GOLD_BLOCK)) {
                return item.getEnchantments().containsKey(Enchantment.BINDING_CURSE) &&
                        item.getEnchantments().get(Enchantment.BINDING_CURSE) == 0 &&
                        item.getItemMeta().getItemFlags().contains(ItemFlag.HIDE_ENCHANTS) &&
                        (item.getItemMeta().getLore().get(0).equals(LegacyColor.GOLD + "х81М") ||
                        item.getItemMeta().getLore().get(0).equals(LegacyColor.GOLD + LegacyColor.BOLD +"х81"+money()));
            } else if (item.getType().equals(Material.GOLD_INGOT)) {
                return item.getEnchantments().containsKey(Enchantment.BINDING_CURSE) &&
                        item.getEnchantments().get(Enchantment.BINDING_CURSE) == 0 &&
                        item.getItemMeta().getItemFlags().contains(ItemFlag.HIDE_ENCHANTS) &&
                        (item.getItemMeta().getLore().get(0).equals(LegacyColor.GOLD + "х9М") ||
                                item.getItemMeta().getLore().get(0).equals(LegacyColor.GOLD + LegacyColor.BOLD +"х9"+money()));
            } else if (item.getType().equals(Material.GOLD_NUGGET)) {
                return item.getEnchantments().containsKey(Enchantment.BINDING_CURSE) &&
                        item.getEnchantments().get(Enchantment.BINDING_CURSE) == 0 &&
                        item.getItemMeta().getItemFlags().contains(ItemFlag.HIDE_ENCHANTS) &&
                        (item.getItemMeta().getLore().get(0).equals(LegacyColor.GOLD + "х1М") ||
                                item.getItemMeta().getLore().get(0).equals(LegacyColor.GOLD + LegacyColor.BOLD +"х1"+money()));
            }
        } catch (Exception e) {}
        return false;
    }

    @EventHandler
    public void onGoldDrop(BlockDropItemEvent e) {
        if (e.getBlock().getType().equals(Material.GOLD_ORE) ||
                e.getBlock().getType().equals(Material.DEEPSLATE_GOLD_ORE)) {
            if (randint(1,3) != 2) {
                e.setCancelled(true);
                return;
            }
            for (Item i:e.getItems()) {
                ItemStack item = i.getItemStack();
                if (item.getType().equals(Material.RAW_GOLD)) {
                    item.setAmount(1);
                    i.setItemStack(item);
                }
            }
        }
    }

    @EventHandler
    public void onDrop(PlayerDropItemEvent e) {
        if (e.getPlayer().getGameMode().equals(GameMode.CREATIVE)) {
            if (isTagged(e.getItemDrop().getItemStack()) || e.getItemDrop().getItemStack().getType().equals(Material.RAW_GOLD)
                    || e.getItemDrop().getItemStack().getType().equals(Material.RAW_GOLD_BLOCK)) {
                e.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onPickup(InventoryPickupItemEvent e) {
        if (e.getInventory() instanceof PlayerInventory) {
            Player p = (Player) e.getInventory().getHolder();
            if (p.getGameMode().equals(GameMode.CREATIVE)) {
                if (isTagged(e.getItem().getItemStack()) || e.getItem().getItemStack().getType().equals(Material.RAW_GOLD)
                        || e.getItem().getItemStack().getType().equals(Material.RAW_GOLD_BLOCK)) {
                    e.setCancelled(true);
                }
            }
        }
    }

    @EventHandler
    public void onCreative(InventoryCreativeEvent e) {
        if (isTagged(e.getCursor()) || e.getCursor().getType().equals(Material.RAW_GOLD)
                || e.getCursor().getType().equals(Material.RAW_GOLD_BLOCK)) {
            e.setCancelled(true);
            e.setCursor(null);
        }
    }

    public int moneyToRuble(int count) {
        return (int) Math.round(count*getCoin());
    }
    public int rubleToMoney(int count) {
        return (int) Math.round(count/getCoin());
    }
    public double getCoin() {
        return 0.2d+(1-bank/5000000d)*1.8d;
    }

    public int getBank() {
        return this.bank;
    }

    public void bankPlus(int num) {
        this.bank += num;
        this.file.set("bank",this.bank);
        this.conf.saveConfig();
    }
    public void bankMinus(int num) {
        this.bank -= num;
        this.file.set("bank",this.bank);
        this.conf.saveConfig();
    }

    @EventHandler
    public void onClear(ClearCacheEvent e) {
        balances.removeIf((n) -> !e.getPlayersName().contains(n.player.getName()));
        MainPlugin.me.getLogger().info("Cleared money cache!");
    }

    public MoneyBalance getBalance(String player) {
        for (MoneyBalance b:balances)
            if (b.player.getName().equals(player))
                return b;
        MoneyBalance a = new MoneyBalance(this, MainPlugin.me.player.getPlayer(player));
        balances.add(a);
        return a;
    }

    @EventHandler
    public void onDeath(EntityDeathEvent e) {
        if (e.getEntity().getType().equals(EntityType.ZOMBIE)) {
            if (randint(0,75) == randint(0,75)) {
                int c = 1;
                if (randint(0,125) == randint(0,125)) c = 2;
                e.getDrops().add(tagGold(
                    new ItemStack(Material.GOLD_NUGGET,c)));
            }
        }
    }

    @EventHandler
    public void onSmelt(FurnaceSmeltEvent e) {
        if (e.getSource().getType().equals(Material.RAW_GOLD)) {
            e.setResult(tagGold(e.getResult()));
        }
    }
}
