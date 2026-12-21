package ru.themixray.mainplugin.auth;

import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.util.errorUsage;

import java.util.ArrayList;
import java.util.List;

import static ru.themixray.mainplugin.auth.AuthSession.sha512;
import static ru.themixray.mainplugin.util.SendLog.sendError;
import static ru.themixray.mainplugin.util.SendLog.sendSuccess;

public class ChangePasswordCommand implements CommandExecutor, TabCompleter {
    public static String NAME = "changepassword";
    public JavaPlugin plugin;

    public ChangePasswordCommand(JavaPlugin plugin) {
        this.plugin = plugin;
        PluginCommand cmd = plugin.getCommand(NAME);
        cmd.setTabCompleter(this); cmd.setExecutor(this);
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

    public boolean onCommand(CommandSender sender,
                             Command command,
                             String alias,
                             String[] args) {
        try {
            if (sender instanceof Player) {
                Player player = (Player) sender;
                String password = args[0];

                if (password.length() >= 6) {
                    MainPlugin.me.player.getPlayer(player).setPass(sha512(password));
                    sendSuccess(player,"Вы успешно поменяли пароль");
                } else {
                    sendError(player,"В пароле должно быть минимум 6 символов!");
                }

                return true;
            }
        } catch (Exception e) {}
        return errorUsage.send(command,sender);
    }
}
