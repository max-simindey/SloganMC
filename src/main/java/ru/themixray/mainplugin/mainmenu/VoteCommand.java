package ru.themixray.mainplugin.mainmenu;

import org.bukkit.Bukkit;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import ru.themixray.mainplugin.site.MainSite;
import ru.themixray.mainplugin.util.errorUsage;

import java.util.ArrayList;
import java.util.List;

public class VoteCommand implements CommandExecutor, TabCompleter {
    private MainMenuManager main;

    public boolean onCommand(CommandSender sender,
                             Command command,
                             String alias,
                             String[] args) {
        try {
            if (sender instanceof Player) {
                Player player = (Player) sender;
                this.main.sendLink(player,MainSite.my_url+"/support");
                return true;
            }
        } catch (Exception e) {}
        errorUsage.send(command,sender);
        return true;
    }

    private void init(JavaPlugin plugin) {
        PluginCommand cmd = plugin.getCommand("vote");
        cmd.setTabCompleter(this); cmd.setExecutor(this);
    }
    public VoteCommand(JavaPlugin plugin, MainMenuManager main) {
        this.main = main;
        init(plugin);
    }
    public VoteCommand(MainMenuManager main) {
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
