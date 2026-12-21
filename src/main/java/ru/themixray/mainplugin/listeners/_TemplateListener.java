package ru.themixray.mainplugin.listeners;

import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;

public class _TemplateListener implements Listener {
    private JavaPlugin plugin;

    public _TemplateListener(JavaPlugin plugin) {
        this.plugin = plugin;
        plugin.getServer().getPluginManager().registerEvents(this,plugin);
    }
}
