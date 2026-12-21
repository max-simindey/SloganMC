package ru.themixray.mainplugin.trade;

import org.bukkit.Bukkit;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import ru.themixray.mainplugin.util.errorUsage;

import java.util.ArrayList;
import java.util.List;

public class TradeCommand implements CommandExecutor, TabCompleter {
    public TradeListener trade;
    public boolean onCommand(CommandSender sender,
                             Command command,
                             String alias,
                             String[] args) {
        try {
            if (sender instanceof Player) {
                Player player = (Player) sender;
                if (args.length >= 1 && !args[0].equals(player.getName())) {
                    Player buyer = Bukkit.getPlayer(args[0]);
                    Player seller = player;
                    if (buyer.getWorld().getName().equals(seller.getWorld().getName())) {
                        trade.startTrade(buyer, seller);
                        return true;
                    }
                }
            }
        } catch (Exception e) {}
        errorUsage.send(command,sender);
        return true;
    }

    private void init(JavaPlugin plugin, TradeListener trade) {
        PluginCommand cmd = plugin.getCommand("trade");
        cmd.setTabCompleter(this); cmd.setExecutor(this);
        this.trade = trade;
    }
    public TradeCommand(JavaPlugin plugin, TradeListener trade) {
        init(plugin,trade);
    }
    public TradeCommand(TradeListener trade) {
        init((JavaPlugin)Bukkit.getPluginManager().getPlugins()[0],trade);
    }
    public List<String> onTabComplete(CommandSender sender,
                                      Command command,
                                      String alias,
                                      String[] args) {
        try {
            List<String> completers = new ArrayList<>();
            if (args.length == 1 && args[0].equals(""))
                for (Player p:Bukkit.getOnlinePlayers())
                    if (!p.getName().equals(sender.getName()))
                       completers.add(p.getName());
            return completers;
        } catch (Exception e) {}
        return new ArrayList<>();
    }
}