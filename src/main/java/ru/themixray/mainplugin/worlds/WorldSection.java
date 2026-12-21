package ru.themixray.mainplugin.worlds;

import org.bukkit.configuration.MemorySection;

import java.util.List;

public class WorldSection {
    private final List<String> perms;
    private final List<WorldInfo> worlds;
    private final boolean forcetp;
    private final String name;
    private final boolean isprivate;
    private final boolean isclear;
    private final int void_height;
    private final String permission;
    private final String permission_text;
    private final boolean builder_world;
    private final boolean advancements;
    private final LinkSection link;

    public WorldSection(String name,
                        List<WorldInfo> worlds,
                        List<String> perms,
                        boolean forcetp,
                        boolean isprivate,
                        boolean isclear,
                        String permission,
                        String permission_text,
                        boolean builder_world,
                        boolean advancements,
                        Object link,
                        int void_height) {
        this.name = name;
        this.worlds = worlds;
        this.perms = perms;
        this.forcetp = forcetp;
        this.isprivate = isprivate;
        this.isclear = isclear;
        this.permission = permission;
        this.permission_text = permission_text;
        this.builder_world = builder_world;
        this.advancements = advancements;
        if (link != null)
            this.link = new LinkSection((MemorySection) link);
        else
            this.link = null;
        this.void_height = void_height;
    }

    public String getName() {
        return name;
    }

    public List<String> getPerms() {
        return perms;
    }

    public List<WorldInfo> getWorlds() {
        return worlds;
    }

    public boolean isPrivate() {
        return isprivate;
    }

    public boolean isForceTeleport() {
        return forcetp;
    }

    public boolean isClear() {
        return isclear;
    }

    public String getPermission() {
        return permission;
    }

    public String getPermissionText() {
        return permission_text;
    }

    public boolean isBuilderWorld() {
        return builder_world;
    }

    public boolean isAdvancements() {
        return advancements;
    }

    public LinkSection getLink() {
        return link;
    }

    public Integer getVoidHeight() {
        return void_height;
    }
}
