package ru.themixray.mainplugin.money.commands;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.plugin.java.JavaPlugin;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.money.MoneyBalance;
import ru.themixray.mainplugin.money.MoneyManager;
import ru.themixray.mainplugin.util.errorUsage;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static ru.themixray.mainplugin.util.SendLog.sendError;

public class WithdrawCommand implements CommandExecutor, TabCompleter {
    private MoneyManager main;
    private JavaPlugin plugin;

    public boolean onCommand(CommandSender sender,
                             Command command,
                             String alias,
                             String[] args) {
        try {
            if (sender instanceof Player) {
                Player player = (Player) sender;
                if (args.length == 1) {
                    if (withdraw(player,Integer.parseInt(args[0]))) return true;
                } else {
                    MainPlugin.me.menu.genWithdrawMenu(player,()->{MainPlugin.me.menu.genHubMainMenu(player);},1,0,0);
                    return true;
                }
            }
        } catch (Exception e) {e.printStackTrace();}
        errorUsage.send(command,sender);
        return true;
    }

    public boolean withdraw(Player player, int m) {
        if (MainPlugin.me.worlds.getSection(player.getWorld().getName()) == null) {
            sendError(player,"Нельзя снимать монеты в этом мире!");
            return true;
        }

        int count = m;

        MoneyBalance b = MainPlugin.me.money.getBalance(player.getName());
        if (b.count < count) {
            sendError(player,"У вас нет таких денег!");
            return true;
        }

        b.minus(count);

        List<ItemStack> items = new ArrayList<>();

        if (count >= 81) {
            items.addAll(getItems(Material.GOLD_BLOCK, count / 81));
            count = count % 81;
        }

        if (count > 64 || count % 9 == 0) {
            items.addAll(getItems(Material.GOLD_INGOT, count / 9));
            count = count % 9;
        }

        items.addAll(getItems(Material.GOLD_NUGGET, count));

        PlayerInventory inv = player.getInventory();
        for (ItemStack i : items) {
            int f = inv.firstEmpty();
            if (f != -1) inv.setItem(f,main.tagGold(i));
            else player.getWorld().dropItem(player.getLocation(),i);
        }

        return true;
    }

    public List<ItemStack> getItems(Material material, int count) {
        List<ItemStack> list = new ArrayList<>();
        int amount = count;
        while (amount > 0) {
            if (amount > 64) {
                list.add(new ItemStack(material, 64));
                amount -= 64;
            } else {
                list.add(new ItemStack(material, amount));
                break;
            }
        }
        return list;
    }

    private void init(JavaPlugin plugin) {
        this.plugin = plugin;
        PluginCommand cmd = plugin.getCommand("withdraw");
        cmd.setTabCompleter(this); cmd.setExecutor(this);
    }
    public WithdrawCommand(MoneyManager main, JavaPlugin plugin) {
        this.main = main;
        init(plugin);
    }
    public WithdrawCommand(MoneyManager main) {
        this.main = main;
        init((JavaPlugin)Bukkit.getPluginManager().getPlugins()[0]);
    }
    public boolean iee(String[] l,int i,String v) {
        if (l.length >= i+1) {
            return Objects.equals(l[i],v);
        } else {
            return false;
        }
    }
    public List<String> onTabComplete(CommandSender sender,
                                      Command command,
                                      String alias,
                                      String[] args) {
        try {
            List<String> completers = new ArrayList<>();
            if (iee(args,0,"")) {
                completers.add("5");
                completers.add("25");
                completers.add("50");
                completers.add("75");
                completers.add("100");
            }
            return completers;
        } catch (Exception e) {}
        return new ArrayList<>();
    }
}
