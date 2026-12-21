package ru.themixray.mainplugin.privileges;

import net.kyori.adventure.text.TextComponent;
import org.bukkit.entity.Player;

import java.util.*;

public class Role {
    private String name;
    private TextComponent default_prefix;
    private TextComponent resourcepack_prefix;
    private List<String> permissions;

    public Role(String name,
                TextComponent default_prefix,
                TextComponent resourcepack_prefix,
                List<String> permissions) {
        this.name = name;
        this.default_prefix = default_prefix;
        this.resourcepack_prefix = resourcepack_prefix;
//        this.resourcepack_prefix = default_prefix;
        this.permissions = permissions;
    }

    public String getName() {
        return name;
    }

    public TextComponent getResourcepackPrefix() {
        return resourcepack_prefix;
    }

    public TextComponent getDefaultPrefix() {
        return default_prefix;
    }

    public List<String> getPermissions() {
        return permissions;
    }

    public void givePerms(Player p) {
        RolesManager.util.givePerms(p, permissions);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Role role = (Role) o;
        return Objects.equals(name, role.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name);
    }
}
