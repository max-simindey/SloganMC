package ru.themixray.mainplugin.flyingtext;

import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.command.*;
import org.bukkit.entity.*;
import org.bukkit.plugin.java.JavaPlugin;
import ru.themixray.mainplugin.util.LegacyColor;
import ru.themixray.mainplugin.util.errorUsage;

import java.util.ArrayList;
import java.util.List;

import static ru.themixray.mainplugin.util.SendLog.*;

public class FlyingTextCommand implements CommandExecutor, TabCompleter {
    private HologramManager main;
    private JavaPlugin plugin;

    public boolean onCommand(CommandSender sender,
                             Command command,
                             String label,
                             String[] args) {
        try {
            if (sender instanceof Player) {
                Player player = (Player) sender;
                if (player.hasPermission("mainplugin.holograms")) {
                    if (args[0].equals("create")) {
                        HologramManager.hologram h = main.createHologram(player.getEyeLocation(),
                                String.join(" ",List.of(args).subList(1,args.length)).replace("&","§"));
                        sendSuccess(player,"Летающий текст был создан");
                        TextComponent uuid = new TextComponent(LegacyColor.YELLOW + LegacyColor.BOLD + h.getUniqueID());
                        uuid.setClickEvent(new ClickEvent(ClickEvent.Action.COPY_TO_CLIPBOARD, h.getUniqueID().toString()));
                        player.spigot().sendMessage(uuid);
                        return true;
                    } else if (args[0].equals("remove")) {
                        double dist = 100d;
                        HologramManager.hologram e = null;
                        for (Entity et:player.getNearbyEntities(15,15,15)) {
                            HologramManager.hologram h = main.getHologram(et.getUniqueId());
                            double d = et.getLocation().distance(player.getLocation());
                            if (d < dist) {
                                e = h;
                                dist = d;
                            }
                        }
                        if (e != null) {
                            e.remove();
                            sendSuccess(player,"Летающий текст "+focus(e.getText())+" был удален");
                        } else {
                            sendError(player,"Летающий текст не был найден");
                        }
                        return true;
                    }
                }
            }
        } catch (Exception e) {}
        errorUsage.send(command,sender);
        return true;
    }

    private void init(JavaPlugin plugin) {
        this.plugin = plugin;
        PluginCommand cmd = plugin.getCommand("flytext");
        cmd.setTabCompleter(this);
        cmd.setExecutor(this);
    }

    public FlyingTextCommand(JavaPlugin plugin, HologramManager main) {
        this.main = main;
        init(plugin);
    }

    public FlyingTextCommand(HologramManager main) {
        this.main = main;
        init((JavaPlugin) Bukkit.getPluginManager().getPlugins()[0]);
    }

    public List<String> onTabComplete(CommandSender sender,
                                      Command command,
                                      String alias,
                                      String[] args) {
        List<String> completers = new ArrayList<>();
        if (args.length == 1) {
            completers.add("remove");
            completers.add("create");
        }
        return completers;
    }
}