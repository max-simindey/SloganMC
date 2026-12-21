package ru.themixray.mainplugin.util;

import org.bukkit.entity.Player;
import ru.themixray.mainplugin.MainPlugin;

public class Icons {
    public static String points(Player p) {
        return MainPlugin.me.resourcepack.hasResourcePack(p) ? LegacyColor.WHITE +CustomTextures.me.getCustomChar("ui/points") : "Ж";
    }
    public static String money(Player p) {
        return MainPlugin.me.resourcepack.hasResourcePack(p) ? LegacyColor.WHITE +CustomTextures.me.getCustomChar("ui/money") : "М";
    }
    public static String blins(Player p) {
        return MainPlugin.me.resourcepack.hasResourcePack(p) ? LegacyColor.WHITE +CustomTextures.me.getCustomChar("ui/blins") : "Б";
    }
    public static String points() {
        return LegacyColor.WHITE +CustomTextures.me.getCustomChar("ui/points");
    }
    public static String money() {
        return LegacyColor.WHITE +CustomTextures.me.getCustomChar("ui/money");
    }
    public static String blins() {
        return LegacyColor.WHITE +CustomTextures.me.getCustomChar("ui/blins");
    }
}
