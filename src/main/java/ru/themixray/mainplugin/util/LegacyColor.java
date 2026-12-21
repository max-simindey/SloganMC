

package ru.themixray.mainplugin.util;

import net.md_5.bungee.api.ChatColor;
//import net.minecraft.network.chat.IChatBaseComponent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class LegacyColor {
    public static final String STRIKETHROUGH = "§m";
    public static final String LIGHT_PURPLE = "§d";
    public static final String DARK_PURPLE = "§5";
    public static final String DARK_GREEN = "§2";
    public static final String OBFUSCATED = "§k";
    public static final String DARK_BLUE = "§1";
    public static final String DARK_AQUA = "§3";
    public static final String DARK_GRAY = "§8";
    public static final String UNDERLINE = "§n";
    public static final String DARK_RED = "§4";
    public static final String YELLOW = "§e";
    public static final String ITALIC = "§o";
    public static final String BLACK = "§0";
    public static final String GREEN = "§a";
    public static final String WHITE = "§f";
    public static final String RESET = "§r";
    public static final String GOLD = "§6";
    public static final String GRAY = "§7";
    public static final String BLUE = "§9";
    public static final String AQUA = "§b";
    public static final String BOLD = "§l";
    public static final String RED = "§c";
    
    public static Map<String,String> dict() {
        Map<String, String> colors = new HashMap<>();
        colors.put("strikethrough", "§m");
        colors.put("light_purple", "§d");
        colors.put("dark_purple", "§5");
        colors.put("dark_green", "§2");
        colors.put("obfuscated", "§k");
        colors.put("dark_blue", "§1");
        colors.put("dark_aqua", "§3");
        colors.put("dark_gray", "§8");
        colors.put("underline", "§n");
        colors.put("dark_red", "§4");
        colors.put("yellow", "§e");
        colors.put("italic", "§o");
        colors.put("black", "§0");
        colors.put("green", "§a");
        colors.put("white", "§f");
        colors.put("reset", "§r");
        colors.put("gold", "§6");
        colors.put("gray", "§7");
        colors.put("blue", "§9");
        colors.put("aqua", "§b");
        colors.put("bold", "§l");
        colors.put("red", "§c");
        return colors;
    }
    
    public static String colored(String text, String color) {
        if (color.startsWith("#")) {
            return fromHex(color) + text + RESET;
        } else {
            return dict().get(color) + text + RESET;
        }
    }

    public static ChatColor fromHex(String hex) {
        return ChatColor.of(hex);
    }

    public static java.util.List<java.awt.Color> gradient(String color1, String color2, int count) {
        java.awt.Color f = java.awt.Color.decode(color1);
        java.awt.Color s = java.awt.Color.decode(color2);
        java.util.List<java.awt.Color> cs = new ArrayList<>();
        Float[] c = {
                (float)f.getRed(),
                (float)f.getGreen(),
                (float)f.getBlue()};
        Float[] step = {
                ((float)(f.getRed()-s.getRed()))/count,
                ((float)(f.getGreen()-s.getGreen()))/count,
                ((float)(f.getBlue()-s.getBlue()))/count};
        for (int i = 0; i < count; i++) {
            c[0] += step[0];
            c[1] += step[1];
            c[2] += step[2];
            if (c[0] > 255) c[0] = 255f;
            if (c[1] > 255) c[1] = 255f;
            if (c[2] > 255) c[2] = 255f;
            if (c[0] < 0) c[0] = 0f;
            if (c[1] < 0) c[1] = 0f;
            if (c[2] < 0) c[2] = 0f;

            cs.add(new java.awt.Color(
                    c[0].intValue(),
                    c[1].intValue(),
                    c[2].intValue()));
        }
        return cs;
    }
    public static String textGradient(String text,String color1,String color2) {
        StringBuilder total = new StringBuilder();
        List<java.awt.Color> g = gradient(color1,color2,text.length());
        for (int i = 0; i < text.length(); i++)
            total.append(text.charAt(i)).append(ChatColor.of(g.get(i)));
        return total.toString();
    }
}
