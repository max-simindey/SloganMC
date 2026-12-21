package ru.themixray.mainplugin.util;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;

import static ru.themixray.mainplugin.util.SendLog.*;

public class errorUsage {
    public static boolean send(Command command,CommandSender sender) {
        sendError(sender,"При выполнении команды возникла ошибка!");
        sendList(sender,"Использование команды: "+focus(
                command.getUsage().replaceAll("<command>",
                    command.getLabel()).replace("\n",
                    "\n"+" ".repeat(33))));
        return true;
    }
}
