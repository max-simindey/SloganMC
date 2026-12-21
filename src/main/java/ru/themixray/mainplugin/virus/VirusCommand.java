package ru.themixray.mainplugin.virus;

import org.bukkit.Bukkit;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import ru.themixray.mainplugin.util.SomeUtil;
import ru.themixray.mainplugin.util.errorUsage;

import java.util.ArrayList;
import java.util.List;

import static ru.themixray.mainplugin.util.SendLog.focus;
import static ru.themixray.mainplugin.util.SendLog.sendAlert;

public class VirusCommand implements CommandExecutor, TabCompleter {
    public static String NAME = "virus";
    public JavaPlugin plugin;
    public VirusListener main;

    public VirusCommand(JavaPlugin plugin,VirusListener main) {
        this.plugin = plugin;
        this.main = main;
        PluginCommand cmd = plugin.getCommand(NAME);
        cmd.setTabCompleter(this); cmd.setExecutor(this);
    }

    public List<String> onTabComplete(CommandSender sender,
                                      Command command,
                                      String alias,
                                      String[] args) {
        try {
            List<String> completers = new ArrayList<>();

            if (args.length == 1) {
                completers.add("chance");
                if (sender.isOp()) {
                    completers.add("give");
                    completers.add("remove");
                }
            } else if (args.length == 2) {
                if (sender.isOp()) {
                    if (List.of("give","remove").contains(args[0])) {
                        for (Player p : Bukkit.getOnlinePlayers())
                            completers.add(p.getName());
                    }
                }
            } else if (args.length == 3) {
                if (sender.isOp()) {
                    if (args[0].equals("give")) {
                        completers.add("0");
                        completers.add("1");
                        completers.add("2");
                        completers.add("3");
                    }
                }
            }

            return completers;
        } catch (Exception e) {}
        return new ArrayList<>();
    }

    public boolean onCommand(CommandSender sender,
                             Command command,
                             String alias,
                             String[] args) {
        try {
            if (sender instanceof Player) {
                Player player = (Player) sender;
                if (args[0].equals("chance")) {
                    sendAlert(player,"Ваш шанс заразиться: "+focus(
                            List.of("100%","75%","50%","25%").get(SomeUtil.randint(0,3))));
                    return true;
                } else if (player.isOp()) {
//                    if (args[0].equals("give")) {
//                        main.giveVirus(Bukkit.getPlayer(args[1]),Integer.parseInt(args[2]));
//                        player.sendMessage(c.gray+"["+c.green+"✔"+c.gray+"] "+c.dark_green+"Вы заразили "+c.green+args[1]+c.dark_green+" вирусом Бебрус");
//                        return true;
//                    } else if (args[0].equals("remove")) {
//                        main.removeVirus(Bukkit.getPlayer(args[1]));
//                        player.sendMessage(c.gray+"["+c.green+"✔"+c.gray+"] "+c.dark_green+"Вы вылечили "+c.green+args[1]+c.dark_green+" от вируса Бебрус");
//                        return true;
//                    }
                }
            }
        } catch (Exception e) {}
        return errorUsage.send(command,sender);
    }
}
