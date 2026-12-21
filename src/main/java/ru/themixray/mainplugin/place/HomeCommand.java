

package ru.themixray.mainplugin.place;

import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import ru.themixray.mainplugin.util.errorUsage;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static ru.themixray.mainplugin.util.SendLog.*;

public class HomeCommand implements CommandExecutor, TabCompleter {
    private JavaPlugin plugin;
    private PlacesManager mngr;

    public HomeCommand(JavaPlugin plugin, PlacesManager mngr) {
        this.plugin = plugin;
        this.mngr = mngr;

        PluginCommand cmd = plugin.getCommand("home");
        cmd.setTabCompleter(this); cmd.setExecutor(this);
    }

    public boolean onCommand(CommandSender sender,
                             Command command,
                             String label,
                             String[] args) {
        try {
            if (sender instanceof Player) {
                Player player = (Player) sender;

                int number = -1;
                if (args.length > 0)
                    number = Integer.parseInt(args[0]);

                Place info = null;

                if (number == -1) {
                    List<Place> reversed = new ArrayList<>(mngr.places);
                    Collections.reverse(reversed);

                    for (Place p : reversed) {
                        if (p.getPlayer().equals(player.getName()) &&
                                p.isPrivate() &&
                                p.getName().startsWith("home_"+player.getName()+"_")) {
                            try {
                                String[] ss = p.getName().split("_");
                                int n = Integer.parseInt(ss[ss.length-1]);
                                if (n > number) {
                                    number = n;
                                    info = p;
                                }
                            } catch (NumberFormatException ignored) {
                            }
                        }
                    }
                } else {
                    for (Place p : mngr.places) {
                        if (p.getPlayer().equals(player.getName()) &&
                                p.isPrivate() &&
                                p.getName().equals("home_"+player.getName()+"_"+number)) {
                            info = p;
                            break;
                        }
                    }
                }

                if (info == null) {
                    sendError(sender,"Вы еще не ставили дом или указали неверный номер.");
                    return true;
                }

                mngr.beautyTeleport(player,info.getLoc());

                sendSuccess(player,"Вы были телепортированы в дом "+focus("№"+number));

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
