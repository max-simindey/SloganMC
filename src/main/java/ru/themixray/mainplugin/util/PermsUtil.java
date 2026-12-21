package ru.themixray.mainplugin.util;

import org.bukkit.entity.Player;
import org.bukkit.permissions.PermissionAttachment;
import ru.themixray.mainplugin.MainPlugin;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PermsUtil {
    public HashMap<String,PermissionAttachment> perms = new HashMap<>();

    private void preparePlayer(Player player) {
        if (!perms.containsKey(player.getName())) {
            perms.put(player.getName(),
                    player.addAttachment(MainPlugin.me));
        }
    }
    public void loadPerms(Player p) {
        if (perms.containsKey(p.getName())) {
            perms.get(p.getName()).remove();
            perms.remove(p.getName());
        }
        perms.put(p.getName(),p.addAttachment(MainPlugin.me));
    }

    public Map<String,Boolean> getPerms(Player player) {
        preparePlayer(player);
        return perms.get(player.getName()).getPermissions();
    }
    public void setPerm(Player player, String perm, boolean value) {
        preparePlayer(player);
        perms.get(player.getName()).setPermission(perm,value);
    }
    public void setPerm(Player player, String perm) {
        preparePlayer(player);
        perms.get(player.getName()).setPermission(perm,true);
    }
    public void unsetPerm(Player player, String perm) {
        preparePlayer(player);
        perms.get(player.getName()).unsetPermission(perm);
    }

    public void savePerms(Player p) {
        p.recalculatePermissions();
        p.updateCommands();
    }

    public void givePerms(Player p, List<String> perms) {
        loadPerms(p);
        for (String k0 : getPerms(p).keySet())
            if (!perms.contains(k0))
                unsetPerm(p, k0);
        for (String k1 : perms)
            setPerm(p, k1, true);
        savePerms(p);
    }
}
