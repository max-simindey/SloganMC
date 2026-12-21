package ru.themixray.mainplugin.regions;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Rules {
    public static final List<String> KEYS = List.of(
            "drop_items",
            "damage_entities",
            "damage_players",
            "place_block",
            "break_block",
            "interact");

    public Map<String,Boolean> rules;

    public Rules(boolean drop_items,
                 boolean damage_entities,
                 boolean damage_players,
                 boolean place_block,
                 boolean break_block,
                 boolean interact) {
        this(Map.ofEntries(
                Map.entry("drop_items",drop_items),
                Map.entry("damage_entities",damage_entities),
                Map.entry("damage_players",damage_players),
                Map.entry("place_block",place_block),
                Map.entry("break_block",break_block),
                Map.entry("interact",interact)));
    }

    public Rules(Map<String,Boolean> rules) {
        this.rules = rules;
    }

    public boolean get(String name) {
        return rules.get(name);
    }

    public void set(String name, boolean value) {
        rules.put(name, value);
    }

    public static Rules deserialize(String data) {
        char[] chars = data.toCharArray();

        Map<String,Boolean> rules = new HashMap<>();
        int i = 0;
        for (String k : KEYS) {
            rules.put(k, chars[i] == '1');
            i++;
        }

        return new Rules(rules);
    }

    public static String serialize(Rules rules) {
        StringBuilder builder = new StringBuilder();
        for (String k : KEYS)
            builder.append(rules.rules.get(k) ? "1" : "0");
        return builder.toString();
    }
}
