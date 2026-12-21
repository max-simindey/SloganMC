package ru.themixray.mainplugin.commands;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;
import ru.themixray.mainplugin.util.errorUsage;

import java.util.ArrayList;
import java.util.List;

import static ru.themixray.mainplugin.util.SendLog.focus;
import static ru.themixray.mainplugin.util.SendLog.sendSuccess;

public class AdminStickCommand implements CommandExecutor,TabCompleter {
    public boolean onCommand(CommandSender sender,
                             Command command,
                             String label,
                             String[] args) {
        try {
            if (sender instanceof Player) {
                Player player = (Player) sender;
                ItemStack stick = new ItemStack(Material.STICK);
                ItemMeta stickmeta = stick.getItemMeta();
                stickmeta.setDisplayName("палка-убивалка");
                stick.setItemMeta(stickmeta);
                PlayerInventory inv = player.getInventory();
                ItemStack imhw = inv.getItemInMainHand();
                inv.setItemInMainHand(stick);
                inv.setItem(inv.firstEmpty(),imhw);
                sendSuccess(player,"Вы получили "+focus("палку-убивалку."));
                return true;
            }
        } catch (Exception e) {}
        errorUsage.send(command,sender);
        return true;
    }
    private void init(JavaPlugin plugin) {
        PluginCommand cmd = plugin.getCommand("adminstick");
        cmd.setTabCompleter(this); cmd.setExecutor(this);
    }
    public AdminStickCommand(JavaPlugin plugin) {
        init(plugin);
    }
    public AdminStickCommand() {
        init((JavaPlugin) Bukkit.getPluginManager().getPlugins()[0]);
    }
    public List<String> onTabComplete(CommandSender sender,
                                      Command command,
                                      String alias,
                                      String[] args) {
        return new ArrayList<>();
    }
}
