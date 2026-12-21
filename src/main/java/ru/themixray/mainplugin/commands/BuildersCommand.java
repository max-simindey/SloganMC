package ru.themixray.mainplugin.commands;

import org.bukkit.Bukkit;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import ru.themixray.mainplugin.util.ConfigReader;
import ru.themixray.mainplugin.util.errorUsage;

import java.util.ArrayList;
import java.util.List;

import static ru.themixray.mainplugin.util.SendLog.sendSuccess;

public class BuildersCommand implements CommandExecutor, TabCompleter {
    public static String NAME = "builders";
    public static List<String> builders = new ArrayList<>();
    public static List<String> main_builders = new ArrayList<>();
    public ConfigReader conf;
    public JavaPlugin plugin;

    public BuildersCommand(JavaPlugin plugin) {
        this.plugin = plugin;
        conf = new ConfigReader(plugin,"./","builders.yml");
        load();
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
                completers.add("add");
                completers.add("remove");
                completers.add("add_main");
                completers.add("remove_main");
            } else if (args.length == 2) {
                if (args[0].equals("add")) {
                    for (Player p : Bukkit.getOnlinePlayers())
                        completers.add(p.getName());
                    completers.removeAll(builders);
                } else if (args[0].equals("remove")) {
                    completers.addAll(builders);
                } else if (args[0].equals("add_main")) {
                    for (Player p : Bukkit.getOnlinePlayers())
                        completers.add(p.getName());
                    completers.removeAll(main_builders);
                } else if (args[0].equals("remove_main")) {
                    completers.addAll(main_builders);
                }
            }

            return completers;
        } catch (Exception e) {}
        return new ArrayList<>();
    }

    public void save() {
        conf.getConfig().set("builders",builders);
        conf.getConfig().set("main",main_builders);
        conf.saveConfig();
    }

    public void load() {
        conf.reloadConfig();
        builders = conf.getConfig().getStringList("builders");
        main_builders = conf.getConfig().getStringList("main");
    }

    public boolean onCommand(CommandSender sender,
                             Command command,
                             String alias,
                             String[] args) {
        try {
            if (sender instanceof Player)
                if (!sender.isOp()) return errorUsage.send(command,sender);

            if (args.length > 0) {
                if (args.length == 2) {
                    String who = args[1];
                    if (args[0].equals("add")) {
                        builders.add(who);
                        save();
                        sendSuccess(sender,"Добавлен "+who+" в билдеры");
                        return true;
                    } else if (args[0].equals("remove")) {
                        if (builders.contains(who)) {
                            builders.remove(who);
                            save();
                            sendSuccess(sender,"Удален "+who+" из билдеров");
                            return true;
                        }
                    } else if (args[0].equals("add_main")) {
                        main_builders.add(who);
                        save();
                        sendSuccess(sender,"Добавлен "+who+" в главные билдеры");
                        return true;
                    } else if (args[0].equals("remove_main")) {
                        if (main_builders.contains(who)) {
                            main_builders.remove(who);
                            save();
                            sendSuccess(sender,"Удален "+who+" из главных билдеров");
                            return true;
                        }
                    }
                }
            } else {
                sendSuccess(sender,"Билдеры:\n - "+String.join("\n - ",builders));
                sendSuccess(sender,"Главные билдеры:\n - "+String.join("\n - ",main_builders));
                return true;
            }
        } catch (Exception e) {}
        return errorUsage.send(command,sender);
    }
}
