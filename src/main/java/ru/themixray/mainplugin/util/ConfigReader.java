

package ru.themixray.mainplugin.util;

import java.io.InputStream;
import org.bukkit.configuration.Configuration;
import java.io.Reader;
import java.io.InputStreamReader;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.java.JavaPlugin;
import java.io.File;

public class ConfigReader
{
    private File file;
    private File filepath;
    private final JavaPlugin plugin;
    private final String name;
    private final String path;
    private FileConfiguration config;
    
    public void saveDefaultConfig() {
        if (!this.filepath.exists()) {
            final boolean success = this.filepath.mkdirs();
            if (!success) {
                Bukkit.getLogger().info("Error creating the config. Please try again.");
            }
        }
        if (!this.file.exists()) {
            this.plugin.saveResource(this.path + this.name, false);
        }
    }
    
    public FileConfiguration getConfig() {
        if (!this.filepath.exists()) {
            this.saveDefaultConfig();
        }
        if (this.config == null) {
            this.reloadConfig();
        }
        return this.config;
    }
    
    public void reloadConfig() {
        if (this.filepath == null) {
            this.filepath = new File(this.plugin.getDataFolder(), this.path);
        }
        if (this.file == null) {
            this.file = new File(this.filepath, this.name);
        }
        this.config = (FileConfiguration)YamlConfiguration.loadConfiguration(this.file);
        final InputStream stream = this.plugin.getResource(this.name);
        if (stream != null) {
            final YamlConfiguration YmlFile = YamlConfiguration.loadConfiguration((Reader)new InputStreamReader(stream));
            this.config.setDefaults((Configuration)YmlFile);
        }
    }
    
    public void saveConfig() {
        try {
            this.config.save(this.file);
        }
        catch (Throwable t) {
            Bukkit.getLogger().info("Error saving the config. Please try again.");
        }
    }
    
    public ConfigReader(final JavaPlugin plugin, final String pathname, final String filename) {
        this.plugin = plugin;
        this.path = pathname;
        this.name = filename;
        this.filepath = new File(plugin.getDataFolder(), this.path);
        this.file = new File(this.filepath, this.name);
    }
}
