package ru.themixray.mainplugin.util;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.serializer.json.JSONComponentSerializer;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import ru.themixray.mainplugin.MainPlugin;

public class SendLog {
    private static final String focus_color_format = "<{FOCC}>";
    private static final String def_color_format = "<{DEFC}>";



    public static void sendSuccess(CommandSender sender, String msg) {
        sender.sendMessage(getFormatted(sender, "success", LegacyColor.DARK_GREEN, LegacyColor.GREEN, "✔", msg));
    }

    public static void sendAlert(CommandSender sender, String msg) {
        sender.sendMessage(getFormatted(sender, "alert", LegacyColor.GOLD, LegacyColor.YELLOW, "⚠", msg));
    }

    public static void sendError(CommandSender sender, String msg) {
        sender.sendMessage(getFormatted(sender, "error", LegacyColor.DARK_RED, LegacyColor.RED, "✖", msg));
    }

    public static void sendList(CommandSender sender, String msg) {
        sender.sendMessage(getFormatted(sender, "list", LegacyColor.GRAY, LegacyColor.WHITE, "-", msg));
    }

    public static void sendNumElem(CommandSender sender, int num, String msg) {
        sender.sendMessage(getFormatted(sender, num >= 1 && num <= 9 ? "element_"+num : "element", LegacyColor.DARK_AQUA, LegacyColor.AQUA, String.valueOf(num), msg));
    }

    public static void sendDotElem(CommandSender sender, String msg) {
        sender.sendMessage(getFormatted(sender, "element", LegacyColor.DARK_AQUA, LegacyColor.AQUA, "⚫", msg));
    }



    public static void sendSuccess(CommandSender sender, String... msg) {
        sender.sendMessage(getFormatted(sender, "success", LegacyColor.DARK_GREEN, LegacyColor.GREEN, "✔", msg));
    }

    public static void sendAlert(CommandSender sender, String... msg) {
        sender.sendMessage(getFormatted(sender, "alert", LegacyColor.GOLD, LegacyColor.YELLOW, "⚠", msg));
    }

    public static void sendError(CommandSender sender, String... msg) {
        sender.sendMessage(getFormatted(sender, "error", LegacyColor.DARK_RED, LegacyColor.RED, "✖", msg));
    }

    public static void sendList(CommandSender sender, String... msg) {
        sender.sendMessage(getFormatted(sender, "list", LegacyColor.GRAY, LegacyColor.WHITE, "-", msg));
    }

    public static void sendNumElem(CommandSender sender, int num, String... msg) {
        sender.sendMessage(getFormatted(sender, num >= 1 && num <= 9 ? "element_"+num : "element", LegacyColor.DARK_AQUA, LegacyColor.AQUA, String.valueOf(num), msg));
    }

    public static void sendDotElem(CommandSender sender, String... msg) {
        sender.sendMessage(getFormatted(sender, "element", LegacyColor.DARK_AQUA, LegacyColor.AQUA, "⚫", msg));
    }



    public static void sendSuccess(CommandSender sender, TextComponent msg) {
        sender.sendMessage(getFormatted(sender, "success", LegacyColor.DARK_GREEN, LegacyColor.GREEN, "✔", msg));
    }

    public static void sendAlert(CommandSender sender, TextComponent msg) {
        sender.sendMessage(getFormatted(sender, "alert", LegacyColor.GOLD, LegacyColor.YELLOW, "⚠", msg));
    }

    public static void sendError(CommandSender sender, TextComponent msg) {
        sender.sendMessage(getFormatted(sender, "error", LegacyColor.DARK_RED, LegacyColor.RED, "✖", msg));
    }

    public static void sendList(CommandSender sender, TextComponent msg) {
        sender.sendMessage(getFormatted(sender, "list", LegacyColor.GRAY, LegacyColor.WHITE, "-", msg));
    }

    public static void sendNumElem(CommandSender sender, int num, TextComponent msg) {
        sender.sendMessage(getFormatted(sender, num >= 1 && num <= 9 ? "element_"+num : "element", LegacyColor.DARK_AQUA, LegacyColor.AQUA, String.valueOf(num), msg));
    }

    public static void sendDotElem(CommandSender sender, TextComponent msg) {
        sender.sendMessage(getFormatted(sender, "element", LegacyColor.DARK_AQUA, LegacyColor.AQUA, "⚫", msg));
    }



    public static void sendSuccess(CommandSender sender, TextComponent... msg) {
        sender.sendMessage(getFormatted(sender, "success", LegacyColor.DARK_GREEN, LegacyColor.GREEN, "✔", msg));
    }

    public static void sendAlert(CommandSender sender, TextComponent... msg) {
        sender.sendMessage(getFormatted(sender, "alert", LegacyColor.GOLD, LegacyColor.YELLOW, "⚠", msg));
    }

    public static void sendError(CommandSender sender, TextComponent... msg) {
        sender.sendMessage(getFormatted(sender, "error", LegacyColor.DARK_RED, LegacyColor.RED, "✖", msg));
    }

    public static void sendList(CommandSender sender, TextComponent... msg) {
        sender.sendMessage(getFormatted(sender, "list", LegacyColor.GRAY, LegacyColor.WHITE, "-", msg));
    }

    public static void sendNumElem(CommandSender sender, int num, TextComponent... msg) {
        sender.sendMessage(getFormatted(sender, num >= 1 && num <= 9 ? "element_"+num : "element", LegacyColor.DARK_AQUA, LegacyColor.AQUA, String.valueOf(num), msg));
    }

    public static void sendDotElem(CommandSender sender, TextComponent... msg) {
        sender.sendMessage(getFormatted(sender, "element", LegacyColor.DARK_AQUA, LegacyColor.AQUA, "⚫", msg));
    }



    public static String focus(String msg) {
        return focus_color_format+msg+def_color_format;
    }

    private static String getFormatted(CommandSender sender, String rp_name, String focus_color, String def_color, String symbol, String[] lines) {
        StringBuilder text = new StringBuilder();
        int index = 0;

        for (String line : lines) {
            text.append(getFormatted(sender, rp_name, focus_color, def_color, symbol, line));
            if (index != lines.length - 1) text.append("\n");
            index++;
        }

        return text.toString();
    }

    private static TextComponent getFormatted(CommandSender sender, String rp_name, String focus_color, String def_color, String symbol, TextComponent[] lines) {
        TextComponent text = Component.empty();
        int index = 0;

        for (TextComponent line : lines) {
            text = text.append(getFormatted(sender, rp_name, focus_color, def_color, symbol, line));
            if (index != lines.length - 1) text = (TextComponent) text.appendNewline();
            index++;
        }

        return text;
    }

    private static String getFormatted(CommandSender sender, String rp_name, String focus_color, String def_color, String symbol, String text) {
        String formatted = text.replace(def_color_format,def_color).replace(focus_color_format,focus_color+ LegacyColor.BOLD);
        if (sender instanceof Player player && MainPlugin.me.resourcepack.hasResourcePack(player)) {
            return LegacyColor.WHITE +CustomTextures.me.getCustomChar("chat/"+rp_name)+" "+def_color+formatted;
        }
        return LegacyColor.GRAY +"["+focus_color+symbol+ LegacyColor.GRAY +"] "+def_color+formatted;
    }

    private static TextComponent getFormatted(CommandSender sender, String rp_name, String focus_color, String def_color, String symbol, TextComponent text) {
        TextComponent formatted = fromJson(toJson(text).replace(def_color_format,def_color).replace(focus_color_format,focus_color+ LegacyColor.BOLD));
        if (sender instanceof Player player && MainPlugin.me.resourcepack.hasResourcePack(player)) {
            return fromLegacy(LegacyColor.WHITE +CustomTextures.me.getCustomChar("chat/"+rp_name)+" ").append(Component.text(def_color).append(formatted));
        }
        return fromLegacy(LegacyColor.GRAY +"["+focus_color+ LegacyColor.BOLD +symbol+ LegacyColor.GRAY +"] ").append(Component.text(def_color).append(formatted));
    }

    private static TextComponent fromLegacy(String legacy) {
        return LegacyComponentSerializer.legacySection().deserialize(legacy);
    }

    private static String toLegacy(TextComponent component) {
        return LegacyComponentSerializer.legacySection().serialize(component);
    }

    private static TextComponent fromJson(String legacy) {
        return (TextComponent) JSONComponentSerializer.json().deserialize(legacy);
    }

    private static String toJson(TextComponent component) {
        return JSONComponentSerializer.json().serialize(component);
    }
}
