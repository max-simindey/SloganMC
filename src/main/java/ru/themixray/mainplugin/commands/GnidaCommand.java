package ru.themixray.mainplugin.commands;

import org.bukkit.BanEntry;
import org.bukkit.BanList;
import org.bukkit.Bukkit;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;
import org.bukkit.plugin.java.JavaPlugin;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.util.CustomTextures;
import ru.themixray.mainplugin.util.errorUsage;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import static ru.themixray.mainplugin.util.SendLog.sendSuccess;

public class GnidaCommand implements CommandExecutor, TabCompleter, Listener {
    private JavaPlugin plugin;

    public boolean onCommand(CommandSender sender,
                             Command command,
                             String alias,
                             String[] args) {
        try {
            if (sender instanceof Player) {
                Player player = (Player) sender;
                if (args.length > 1) {
                    String reason = String.join(" ",List.of(args).subList(1,args.length));

                    Calendar cal = Calendar.getInstance();
                    cal.setTime(new Date());
                    cal.add(Calendar.DATE, 1);

                    MainPlugin.me.loggerCord.send("`"+player.getName()+
                        "` забанил гниду `"+args[0]+"` по причине\n`"+reason+"`");

                    Player gn = Bukkit.getPlayer(args[0]);
                    if (gn != null) {
                        gn.getWorld().strikeLightningEffect(gn.getLocation());
                        if (MainPlugin.me.resourcepack.hasResourcePack(gn)) {
                            gn.sendTitle(CustomTextures.me.getCustomChar("memes/zabanen"), "", 6, 5, 15);
                            gn.playSound(gn.getLocation(), "custom:custom.zabanen", 1, 1);
                        }
                    }

                    Bukkit.getBanList(BanList.Type.NAME)
                        .addBan(args[0],reason,cal.getTime(),null);

                    if (gn != null) {
                        gn.kickPlayer(reason);
                    }

                    sendSuccess(player,"забанен чекай =)");
                    return true;
                }
            }
        } catch (Exception e) {}
        errorUsage.send(command,sender);
        return true;
    }
    private void init(JavaPlugin plugin) {
        this.plugin = plugin;
        plugin.getServer().getPluginManager().registerEvents(this,plugin);
        PluginCommand cmd = plugin.getCommand("gnida");
        cmd.setTabCompleter(this);
        cmd.setExecutor(this);
    }
    public GnidaCommand(JavaPlugin plugin) {
        init(plugin);
    }
    public GnidaCommand() {
        init((JavaPlugin) Bukkit.getPluginManager().getPlugins()[0]);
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
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onLogin(AsyncPlayerPreLoginEvent e) {
        if (Bukkit.getBanList(BanList.Type.NAME).isBanned(e.getName())) {
            BanEntry en = Bukkit.getBanList(BanList.Type.NAME).getBanEntry(e.getName());
            e.disallow(AsyncPlayerPreLoginEvent.Result.KICK_OTHER,en.getReason());
        }
    }
}
