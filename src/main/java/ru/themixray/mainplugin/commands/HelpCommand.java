package ru.themixray.mainplugin.commands;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.event.ClickEvent;
import org.bukkit.Bukkit;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import ru.themixray.mainplugin.util.SendLog;
import ru.themixray.mainplugin.util.LegacyColor;
import ru.themixray.mainplugin.util.errorUsage;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static ru.themixray.mainplugin.util.SendLog.*;

public class HelpCommand implements CommandExecutor, TabCompleter {
    public JavaPlugin plugin;
    public List<Map.Entry<String,Map<String,Object>>> getCommands(Player player,int page) {
        List<Map.Entry<String,Map<String,Object>>> s = new ArrayList<>(plugin.getDescription().getCommands().entrySet());
        for (Map.Entry<String,Map<String,Object>> e:new ArrayList<>(s))
            if (e.getValue().get("permission") != null && !player.hasPermission((String)e.getValue().get("permission"))) s.remove(e);
        s = (s.size() >= page*10) ? s.subList((page-1)*10,page*10) : s.subList((page-1)*10,s.size());
        return s;
    }
    public List<Map.Entry<String,Map<String,Object>>> getCommands(Player player) {
        List<Map.Entry<String,Map<String,Object>>> s = new ArrayList<>(plugin.getDescription().getCommands().entrySet());
        for (Map.Entry<String,Map<String,Object>> e:new ArrayList<>(s))
            if (e.getValue().get("permission") != null && !player.hasPermission((String)e.getValue().get("permission"))) s.remove(e);
        return s;
    }

    public void allCommands(Player player,int page) {
        TextComponent base = Component.text("Все команды: "+ LegacyColor.DARK_GREEN + LegacyColor.BOLD +"("+page+")"+ LegacyColor.GREEN +" ");

        TextComponent last = Component.text(LegacyColor.BOLD + LegacyColor.DARK_GREEN + "[<]")
                .clickEvent(ClickEvent.runCommand("/help " + (page - 1)));

        TextComponent next = Component.text(LegacyColor.BOLD + LegacyColor.DARK_GREEN + "[>]")
                .clickEvent(ClickEvent.runCommand("/help " + (page + 1)));

        if (page > 1) base = base.append(last);
        else base = base.append(Component.text(LegacyColor.GRAY +"[<]"));

        base = base.append(Component.space());

        if (page <= ((int)getCommands(player).size())/10) base = base.append(next);
        else base = base.append(Component.text(LegacyColor.GRAY +"[>]"));

        SendLog.sendSuccess(player, base);

        List<Map.Entry<String,Map<String,Object>>> l = getCommands(player,page);
        for (Map.Entry<String,Map<String,Object>> e: l) {
            TextComponent base0 = Component.empty();

            TextComponent cmd = Component.text(LegacyColor.UNDERLINE + LegacyColor.fromHex("#174dff") + "/" + e.getKey());
            cmd = cmd.clickEvent(ClickEvent.runCommand("/help "+e.getKey()));

            base0 = base0.append(cmd);
            base0 = (TextComponent) base0.appendSpace();
            base0 = base0.append(Component.text(LegacyColor.AQUA + e.getValue().get("description")));

            SendLog.sendDotElem(player, base0);
        }

        for (int i = 0; i < 10-l.size(); i++) {
            if (i%2==0) player.sendMessage(LegacyColor.GRAY +"- - - - - - - - - - - -");
            else player.sendMessage(LegacyColor.GRAY +" - - - - - - - - - - - ");
        }
    }

    public boolean onCommand(CommandSender sender,
                             Command command,
                             String alias,
                             String[] args) {
        try {
            if (sender instanceof Player) {
                Player player = (Player) sender;
                if (args.length == 0) {
                    allCommands(player,1);
                    return true;
                } else if (args.length == 1) {
                    try {
                        allCommands(player,Integer.parseInt(args[0]));
                        return true;
                    } catch (NumberFormatException e1) {
                        Map<String,Object> e = plugin.getDescription().getCommands().get(args[0]);
                        if (e.get("permission") != null && !player.hasPermission((String)e.get("permission"))) {
                            sendError(player,"У вас нет доступа к просмотру этой команды!");
                            return true;
                        }
                        sendSuccess(player,"Команда "+focus("/"+args[0]));
                        sendList(player,e.get("description").toString());
                        sendList(player,"Использование:");
                        for (String s:((String)e.get("usage")).split("\n"))
                            sendList(player,s.replace("<command>",args[0]));
                        sendList(player,"Варианты:");
                        if (e.containsKey("aliases") && e.get("aliases") != null)
                            for (String s:(List<String>)e.get("aliases"))
                                sendDotElem(player,"/"+s);
                        return true;
                    }
                }
            }
        } catch (Exception e) {}

        errorUsage.send(command,sender);
        return true;
    }

    public HelpCommand(JavaPlugin plugin) {
        this.plugin = plugin;
        PluginCommand cmd = plugin.getCommand("help");
        cmd.setTabCompleter(this); cmd.setExecutor(this);
    }
    public HelpCommand() {
        this((JavaPlugin) Bukkit.getPluginManager().getPlugins()[0]);
    }

    public List<String> onTabComplete(CommandSender sender,
                                      Command command,
                                      String alias,
                                      String[] args) {
        try {
            List<String> completers = new ArrayList<>();
            if (args.length == 1 && args[0].equals("")) {
                for (Map.Entry<String,Map<String,Object>> e:
                        plugin.getDescription().getCommands().entrySet()) {
                    if (e.getValue().get("permission") != null &&
                            !sender.hasPermission((String)e.getValue().get("permission"))) {
                        completers.add(e.getKey());
                    }
                }
            }
            return completers;
        } catch (Exception e) {}
        return new ArrayList<>();
    }
}