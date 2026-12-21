

package ru.themixray.mainplugin.place;

import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import ru.themixray.mainplugin.util.errorUsage;

import java.util.ArrayList;
import java.util.List;

import static ru.themixray.mainplugin.util.SendLog.*;

public class DelHomeCommand implements CommandExecutor, TabCompleter {
    private JavaPlugin plugin;
    private PlacesManager mngr;

    public DelHomeCommand(JavaPlugin plugin, PlacesManager mngr) {
        this.plugin = plugin;
        this.mngr = mngr;

        PluginCommand cmd = plugin.getCommand("delhome");
        cmd.setTabCompleter(this); cmd.setExecutor(this);
    }

    public boolean onCommand(CommandSender sender,
                             Command command,
                             String label,
                             String[] args) {
        try {
            if (sender instanceof Player) {
                Player player = (Player) sender;

                if (args.length != 0) {
                    int number = Integer.parseInt(args[0]);

                    String title = "home_" + player.getName() + "_" + number;

                    boolean found = false;
                    for (Place p : new ArrayList<>(mngr.places)) {
                        if (p.getName().equals(title)) {
                            mngr.removePlace(p);
                            found = true;
                            break;
                        }
                    }

                    if (!found) {
                        sendError(player, "Вы еще не ставили дом или указали неверный номер.");
                    } else {
                        sendSuccess(player, "Дом " + focus("№" + number) + " удален");
                    }
                }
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
