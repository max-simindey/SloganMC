package ru.themixray.mainplugin.pose;

import org.bukkit.entity.Player;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.CommandExecutor;
import ru.themixray.mainplugin.util.errorUsage;

public class SitCommand implements CommandExecutor {
    private PoseListener main;

    public SitCommand(PoseListener main) {
        this.main = main;
    }

    public boolean onCommand(CommandSender sender,
                             Command command,
                             String label,
                             String[] args) {
        try {
            if (sender instanceof Player) {
                Player player = (Player) sender;
                if (this.main.isSit(player)) {
                    this.main.unsit(player);
                } else {
                    this.main.sit(player);
                }
                return true;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        errorUsage.send(command, sender);
        return true;
    }
}
