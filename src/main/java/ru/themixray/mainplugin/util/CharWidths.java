package ru.themixray.mainplugin.util;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.ComponentIteratorType;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.ChatColor;
import org.yaml.snakeyaml.Yaml;
import ru.themixray.mainplugin.MainPlugin;

import java.util.HashMap;
import java.util.Map;

public class CharWidths {
    private static final Yaml yaml = new Yaml();
    public static final Map<String,Integer> widths = getWidths();

    private static Map<String,Integer> getWidths() {
        Map<String,Integer> m = new HashMap<>();
        Map<String,Object> data = yaml.load(MainPlugin.me.getResource("char_widths.yml"));
        for (Map.Entry<String,Object> e:data.entrySet())
            m.put(e.getKey(),(Integer) e.getValue());
        return m;
    }

    public static float getWidth(String text) {
        return getWidth(Component.text(text));
    }

    public static float getWidth(TextComponent text) {
        int t = 0;
        for (Component c:text.iterable(ComponentIteratorType.DEPTH_FIRST))
            if (c instanceof TextComponent)
                t += getWidth(
                    ((TextComponent) c).content(),
                    c.hasDecoration(TextDecoration.BOLD));
        return t;
    }

    public static float getWidth(String text, boolean bold) {
        String tt = ChatColor.stripColor(text);
        int t = 0;
        for (int i = 0; i < tt.length(); i++) {
            String c = String.valueOf(tt.charAt(i));
            int n = widths.getOrDefault(c,6);
            if (bold) n++;
            t += n;
        }
        return t;
    }

    public static String centerString(String text, String symbol, float total_width, float max_width) {
        float text_size = getWidth(text);
        float symbol_size = getWidth(symbol);

        int r = (int) Math.ceil((total_width-text_size)/2/symbol_size) + 1;
        while ((r + r) * symbol_size + text_size > max_width) r--;

        if (r < 1) r = 0;

        return symbol.repeat(r) + text + symbol.repeat(r);
    }

    public static TextComponent centerComponentOnlyLeft(TextComponent text, String symbol, float total_width, float max_width) {
        float text_size = getWidth(text);
        float symbol_size = getWidth(symbol);

        int r = (int) ((total_width - text_size) / 2 / symbol_size);

        if (r > 0) {
            return Component.text(symbol.repeat(r)).append(text);
        } else {
            return text;
        }
    }

    public static TextComponent centerComponent(TextComponent text, String symbol, float total_width, float max_width) {
        float text_size = getWidth(text);
        float symbol_size = getWidth(symbol);

        int r = (int) Math.ceil((total_width-text_size)/2/symbol_size) + 1;
        while ((r + r) * symbol_size + text_size > max_width) r--;

        if (r < 1) r = 0;

        return Component.text(symbol.repeat(r))
                .append(text).append(
                Component.text(symbol.repeat(r)));
    }

    public static String centerStringRemoveRight(String text, String symbol, float total_width, float max_width, int remove_spaces) {
        float text_size = getWidth(text);
        float symbol_size = getWidth(symbol);

        int r = (int) Math.ceil((total_width-text_size)/2/symbol_size) + 1;
        while ((r + (r-remove_spaces)) * symbol_size > max_width) r--;

        if (r < 1) r = 0;

        int right = r-remove_spaces;
        if (right < 0)
            right = 0;

        return symbol.repeat(r)+text+symbol.repeat(right);
    }

//    public static float getCenter(float text_width, float symbol_width, float total_width) {
//        return (total_width - text_width) / symbol_width;
//    }
//
//    public static float getCenter(String text, float symbol_width, float total_width) {
//        return getCenter(getWidth(text), symbol_width, total_width);
//    }
}
