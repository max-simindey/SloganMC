package ru.themixray.mainplugin.pose;

import org.bukkit.command.*;
import org.bukkit.entity.Player;
import ru.themixray.mainplugin.util.errorUsage;

import static ru.themixray.mainplugin.util.SendLog.sendError;

public class LayCommand implements CommandExecutor {
    private PoseListener main;
    public LayCommand(PoseListener main) {
        this.main = main;
    }
    public boolean onCommand(CommandSender sender,
                             Command command,
                             String alias,
                             String[] args) {
        try {
            if (sender instanceof Player) {
                Player player = (Player) sender;
                sendError(player,"Команда в разработке :(");
                return true;
            }
        } catch (Exception e) {}
        errorUsage.send(command,sender);
        return true;
    }

}
