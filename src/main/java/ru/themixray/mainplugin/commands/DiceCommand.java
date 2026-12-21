package ru.themixray.mainplugin.commands;

import org.bukkit.Bukkit;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import ru.themixray.mainplugin.util.LegacyColor;
import ru.themixray.mainplugin.util.errorUsage;

import java.util.ArrayList;
import java.util.List;

import static ru.themixray.mainplugin.util.SomeUtil.randint;

public class DiceCommand implements CommandExecutor, TabCompleter {
    private JavaPlugin plugin;
    private List<String> nums;

    public boolean onCommand(CommandSender sender,
                             Command command,
                             String alias,
                             String[] args) {
        try {
            if (sender instanceof Player) {
                Player player = ((Player)sender);
                String m = LegacyColor.GOLD + player.getName() + LegacyColor.YELLOW + " выпало " + LegacyColor.WHITE + nums.get(randint(0,5));
                for (Player p:Bukkit.getOnlinePlayers()) {
                    if (p.getWorld().getUID().equals(player.getWorld().getUID())
                        && p.getLocation().distance(player.getLocation()) < 25) {
                        p.sendMessage(m);
                    }
                }
                return true;
            }
        } catch (Exception e) {}
        errorUsage.send(command,sender);
        return true;
    }

    public DiceCommand(JavaPlugin plugin) {
        this.plugin = plugin;
        PluginCommand cmd = plugin.getCommand("dice");
        cmd.setTabCompleter(this); cmd.setExecutor(this);
        nums = List.of(new String[]{"⚀","⚁","⚂","⚃","⚄","⚅"});
    }
    public List<String> onTabComplete(CommandSender sender,
                                      Command command,
                                      String alias,
                                      String[] args) {
        try {
            return new ArrayList<>();
        } catch (Exception e) {}
        return new ArrayList<>();
    }
}
