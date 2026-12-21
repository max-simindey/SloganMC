package ru.themixray.mainplugin.util;

import net.md_5.bungee.api.chat.TranslatableComponent;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.EntityType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

public class Translating {

    public static TranslatableComponent translateEntity(EntityType e) {
        return new TranslatableComponent(queryEntityType(e));
    }

    public static String queryEntityType(final EntityType entityType) {
        return "entity.minecraft." + entityType.toString().toLowerCase();
    }
}
