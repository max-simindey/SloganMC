package ru.themixray.mainplugin.worlds;

import org.bukkit.configuration.MemorySection;

public class LinkSection {
    private final String overworld;
    private final String nether;
    private final String the_end;

    public LinkSection(MemorySection section) {
        this.overworld = section.getString("overworld");
        this.nether = section.getString("nether");
        this.the_end = section.getString("the_end");
    }

    public String getOverworld() {
        return overworld;
    }

    public String getNether() {
        return nether;
    }

    public String getTheEnd() {
        return the_end;
    }
}
