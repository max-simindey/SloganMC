package ru.themixray.mainplugin.commands;

import org.bukkit.Bukkit;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import ru.themixray.mainplugin.util.errorUsage;

import java.util.ArrayList;
import java.util.List;

import static org.bukkit.Bukkit.getServer;
import static ru.themixray.mainplugin.util.SendLog.focus;
import static ru.themixray.mainplugin.util.SendLog.sendSuccess;

public class InvisibleCommand implements CommandExecutor, TabCompleter {
    public static String NAME = "invisible";
    public JavaPlugin plugin;

    public InvisibleCommand(JavaPlugin plugin) {
        this.plugin = plugin;
        PluginCommand cmd = plugin.getCommand(NAME);
        cmd.setTabCompleter(this); cmd.setExecutor(this);
    }

    public List<String> onTabComplete(CommandSender sender,
                                      Command command,
                                      String alias,
                                      String[] args) {
        try {
            List<String> completers = new ArrayList<>();

            if (args.length == 1)
                for (Player p:Bukkit.getOnlinePlayers())
                    completers.add(p.getName());

            return completers;
        } catch (Exception e) {}
        return new ArrayList<>();
    }

    public boolean onCommand(CommandSender sender,
                             Command command,
                             String label,
                             String[] args) {
        try {
            if (sender instanceof Player) {
                Player player = (Player) sender;
                if (args.length == 1) player = getServer().getPlayer(args[0]);
                if (player.hasPotionEffect(PotionEffectType.INVISIBILITY)) {
                    player.removePotionEffect(PotionEffectType.INVISIBILITY);
                    sendSuccess(sender,focus("Ты") +" теперь не невидимка");
                    return true;
                }
                PotionEffect effect = new PotionEffect(PotionEffectType.INVISIBILITY,
                        1000000, 0, false, false, false);
                player.addPotionEffect(effect);
                PlayerInventory i = player.getInventory();
                ItemStack[] armor = i.getArmorContents();
                try {
                    i.setItem(player.getInventory().firstEmpty(), armor[0]);
                    i.setItem(player.getInventory().firstEmpty(), armor[1]);
                    i.setItem(player.getInventory().firstEmpty(), armor[2]);
                    i.setItem(player.getInventory().firstEmpty(), armor[3]);
                    i.setHelmet(null);
                    i.setChestplate(null);
                    i.setLeggings(null);
                    i.setBoots(null);
                    i.setItem(player.getInventory().firstEmpty(),
                            player.getInventory().getItemInMainHand());
                    i.setItem(player.getInventory().firstEmpty(),
                            player.getInventory().getItemInOffHand());
                    player.getInventory().setItemInMainHand(null);
                    player.getInventory().setItemInOffHand(null);
                } catch (Exception e) {}
                if (args.length == 1)
                    sendSuccess(sender,focus(player.getName()) +" теперь не невидимка");
                else sendSuccess(sender,focus("Ты") +" теперь невидимка");

                return true;
            }
        } catch (Exception e) {}
        errorUsage.send(command,sender);
        return true;
    }
}