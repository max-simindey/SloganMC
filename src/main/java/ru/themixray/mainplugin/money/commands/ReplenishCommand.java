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

import static ru.themixray.mainplugin.util.SendLog.sendError;

public class ReplenishCommand implements CommandExecutor, TabCompleter {
    private MoneyManager main;
    private JavaPlugin plugin;

    public boolean onCommand(CommandSender sender,
                             Command command,
                             String alias,
                             String[] args) {
        try {
            if (sender instanceof Player) {
                Player player = (Player) sender;

                PlayerInventory inv = player.getInventory();
                ItemStack i = inv.getItemInMainHand();
                MoneyBalance b = MainPlugin.me.money.getBalance(player.getName());
                if (MainPlugin.me.worlds.getSection(player.getWorld().getName()) == null) {
                    sendError(player,"Нельзя положить монеты в этом мире!");
                    return true;
                }
                if (i != null) {
                    if (main.isTagged(i)) {
                        if (i.getType() == Material.GOLD_INGOT) {
                            b.plus(i.getAmount() * 9);
                            inv.setItemInMainHand(null);
                            return true;
                        } else if (i.getType() == Material.GOLD_NUGGET) {
                            b.plus(i.getAmount());
                            inv.setItemInMainHand(null);
                            return true;
                        } else if (i.getType() == Material.GOLD_BLOCK) {
                            b.plus(i.getAmount() * 81);
                            inv.setItemInMainHand(null);
                            return true;
                        }
                    } else {
                        sendError(player,"Возьмите монеты в руку!");
                        return true;
                    }
                } else {
                    sendError(player,"Возьмите предмет в руку!");
                    return true;
                }
            }
        } catch (Exception e) {}
        errorUsage.send(command,sender);
        return true;
    }

    private void init(JavaPlugin plugin) {
        this.plugin = plugin;
        PluginCommand cmd = plugin.getCommand("replenish");
        cmd.setTabCompleter(this); cmd.setExecutor(this);
    }
    public ReplenishCommand(MoneyManager main, JavaPlugin plugin) {
        this.main = main;
        init(plugin);
    }
    public ReplenishCommand(MoneyManager main) {
        this.main = main;
        init((JavaPlugin)Bukkit.getPluginManager().getPlugins()[0]);
    }
    public List<String> onTabComplete(CommandSender sender,
                                      Command command,
                                      String alias,
                                      String[] args) {
        try {
            List<String> completers = new ArrayList<>();
            return completers;
        } catch (Exception e) {}
        return new ArrayList<>();
    }
}
