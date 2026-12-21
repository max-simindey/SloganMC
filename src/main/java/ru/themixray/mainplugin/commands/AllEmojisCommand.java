package ru.themixray.mainplugin.commands;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import org.bukkit.Bukkit;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.util.LegacyColor;
import ru.themixray.mainplugin.util.errorUsage;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static ru.themixray.mainplugin.util.SendLog.sendSuccess;

public class AllEmojisCommand implements CommandExecutor, TabCompleter {
    public JavaPlugin plugin;

    public boolean onCommand(CommandSender sender,
                             Command command,
                             String alias,
                             String[] args) {
        try {
            if (sender instanceof Player) {
                Player player = (Player) sender;
                if (args.length == 0) {
                    sendSuccess(player,"Все эмодзи:");
                    TextComponent builder = Component.text("    ");
                    int i = 1;
                    for (Map.Entry<String,String> e:MainPlugin.me.emojis.entrySet()) {
                        TextComponent t = Component.text(e.getValue())
                                .hoverEvent(HoverEvent.showText(Component.text(":"+e.getKey()+":"+ LegacyColor.GRAY +"\n(ЛКМ чтобы скопировать)\n(Shift+ЛКМ чтобы написать)")))
                                .clickEvent(ClickEvent.copyToClipboard(":"+e.getKey()+":"))
                                .insertion(":"+e.getKey()+":");
                        builder = builder.append(t);
                        if (i%6==0) builder = builder.append(Component.text("\n    "));
                        i++;
                    }
                    player.sendMessage(builder);
                    return true;
                }
            }
        } catch (Exception e) {}

        errorUsage.send(command,sender);
        return true;
    }

    public AllEmojisCommand(JavaPlugin plugin) {
        this.plugin = plugin;
        PluginCommand cmd = plugin.getCommand("allemojis");
        cmd.setTabCompleter(this); cmd.setExecutor(this);
    }
    public AllEmojisCommand() {
        this((JavaPlugin) Bukkit.getPluginManager().getPlugins()[0]);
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