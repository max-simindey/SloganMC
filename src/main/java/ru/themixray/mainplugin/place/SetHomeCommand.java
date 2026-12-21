

package ru.themixray.mainplugin.place;

import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.util.errorUsage;

import java.util.ArrayList;
import java.util.List;

import static ru.themixray.mainplugin.util.SendLog.*;

public class SetHomeCommand implements CommandExecutor, TabCompleter {
    private JavaPlugin plugin;
    private PlacesManager mngr;

    public SetHomeCommand(JavaPlugin plugin, PlacesManager mngr) {
        this.plugin = plugin;
        this.mngr = mngr;

        PluginCommand cmd = plugin.getCommand("sethome");
        cmd.setTabCompleter(this); cmd.setExecutor(this);
    }

    public boolean onCommand(CommandSender sender,
                             Command command,
                             String label,
                             String[] args) {
        try {
            if (sender instanceof Player) {
                Player player = (Player) sender;

                int number = 1;
                String title = null;

                if (args.length == 0) {
                    boolean contains = true;

                    while (contains) {
                        title = "home_" + player.getName() + "_" + number;
                        contains = false;
                        for (Place p : mngr.places) {
                            if (p.getName().equals(title)) {
                                contains = true;
                                break;
                            }
                        }
                        if (contains) number++;
                    }

                    if (number > 3 && !player.hasPermission("mainplugin.unlimited_home")) {
                        sendError(player, "Вы не можете устанавливать больше 3 домов!");
                        MainPlugin.sendSgplusAD(player, "Бесконечность домов можно создавать с ");
                        return true;
                    }
                } else {
                    number = Integer.parseInt(args[0]);

                    if ((number > 3 || number < 1) && !player.hasPermission("mainplugin.unlimited_home")) {
                        sendError(player, "Вы не можете устанавливать больше 3 домов!");
                        MainPlugin.sendSgplusAD(player, "Бесконечность домов можно создавать с ");
                        return true;
                    }

                    title = "home_" + player.getName() + "_" + number;

                    for (Place p : new ArrayList<>(mngr.places)) {
                        if (p.getName().equals(title)) {
                            mngr.removePlace(p);
                            break;
                        }
                    }
                }

                mngr.createPlace(player, title, player.getLocation(), true);

                sendSuccess(player, "Дом " + focus("№" + number) + " установлен");
                return true;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        errorUsage.send(command,sender);
        return true;
    }
    public List<String> onTabComplete(CommandSender sender,
                                      Command command,
                                      String alias,
                                      String[] args) {
        return new ArrayList<>();
    }
}
