package ru.themixray.mainplugin.privileges;

import org.bukkit.Bukkit;
import org.bukkit.configuration.MemorySection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;
import ru.themixray.mainplugin.MainPlugin;
import ru.themixray.mainplugin.util.ConfigReader;
import ru.themixray.mainplugin.util.PermsUtil;
import ru.themixray.mainplugin.util.SQLReader;
import ru.themixray.mainplugin.util.LegacyColor;

import java.util.*;

import static org.bukkit.Bukkit.getPluginManager;

public class PrivilegesManager implements Listener {
    private FileConfiguration file;
    private ConfigReader conf;
    private List<privilege> cached = new ArrayList<>();
    public Map<Player,String> temp_prefixes = new HashMap<>();
    private JavaPlugin plugin;
    private SQLReader db;
    public static PermsUtil util = new PermsUtil();

    public PrivilegesManager(JavaPlugin plugin) {
        this.plugin = plugin;
        this.conf = new ConfigReader(plugin,"./","privileges.yml");
        this.conf.saveDefaultConfig();
        this.file = this.conf.getConfig();
        this.db = MainPlugin.me.database;

        Map<String,Object> rawprs = this.file.getValues(false);
        for (String k:rawprs.keySet()) {
            MemorySection s = (MemorySection)rawprs.get(k);
            this.cached.add(new privilege(k,
                s.getString("prefix"),
                s.getString("prefixColor"),
                s.getStringList("perms")
            ));
        }

        for (Player p:Bukkit.getOnlinePlayers())
            setupPrivilege(p);

//        new PrivilegeCommand(plugin,this);
        getPluginManager().registerEvents(this,plugin);
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent e) {
        Player p = e.getPlayer();
        privilege pr = getPrivilegeById("default");
        String prefix = temp_prefixes.getOrDefault(p,"") + LegacyColor.RESET;
        p.setDisplayName(prefix+pr.getPrefix() + " " + LegacyColor.WHITE + p.getName() + LegacyColor.RESET);
        p.setPlayerListName(prefix+pr.getPrefix() + " " + LegacyColor.WHITE + p.getName() + LegacyColor.RESET);
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent e) {
        temp_prefixes.remove(e.getPlayer());
    }

    public void setPrefix(Player p,String prefix) {
        if (prefix == null) {
            prefix = "";
            temp_prefixes.remove(p);
        } else {
            temp_prefixes.put(p,prefix);
        }
        privilege pr = getPlayerPrivilege(p.getName());
        if (pr == null) pr = getPrivilegeById("default");
        prefix += LegacyColor.RESET;
        p.setDisplayName(prefix+pr.getPrefix() + " " + LegacyColor.WHITE + p.getName() + LegacyColor.RESET);
        p.setPlayerListName(prefix+pr.getPrefix() + " " + LegacyColor.WHITE + p.getName() + LegacyColor.RESET);
    }

    public void setupPrivilege(Player p) {
        privilege pr = getPlayerPrivilege(p.getName());
        if (pr == null) pr = getPrivilegeById("default");
        pr.setPerms(p);
        String prefix = temp_prefixes.getOrDefault(p,"") + LegacyColor.RESET;
        p.setDisplayName(prefix+pr.getPrefix() + " " + LegacyColor.WHITE + p.getName() + LegacyColor.RESET);
        p.setPlayerListName(prefix+pr.getPrefix() + " " + LegacyColor.WHITE + p.getName() + LegacyColor.RESET);
    }

    public void setPrivilege(Player player, String id) {
        setPrivilege(player.getName(),id);
    }

    public void setPrivilege(String player, String id) {
        MainPlugin.me.player.getPlayer(player).setPrivilege(id);
        if (Bukkit.getPlayer(player) != null)
            setupPrivilege(Bukkit.getPlayer(player));
    }

    public privilege getPrivilegeById(String id) {
        for (privilege pr:cached)
            if (pr.getId().equals(id))
                return pr;
        return null;
    }

    public privilege getPlayerPrivilege(Player p) {
        String v = MainPlugin.me.player.getPlayer(p).getPrivilege();
        for (privilege pr:cached)
            if (pr.getId().equals(v))
                return pr;
        return null;
    }

    public privilege getPlayerPrivilege(String nick) {
        String v = MainPlugin.me.player.getPlayer(nick).getPrivilege();
        for (privilege pr:cached)
            if (pr.getId().equals(v))
                return pr;
        return null;
    }

    public List<privilege> getCached() {
        return cached;
    }

    public static class privilege {
        private String rawprefix;
        private String rawcolor;
        private List<String> perms;
        private String prefix;
        private String id;

        public privilege(String id,
                         String prefix,
                         String prefixcolor,
                         List<String> perms) {
            this.id = id;
            this.prefix = LegacyColor.colored(LegacyColor.colored(prefix,"bold"),prefixcolor);
            this.rawprefix = prefix;
            this.rawcolor = prefixcolor;
            this.perms = perms;
        }

        public void setPerms(Player p) {
            util.givePerms(p,perms);
        }

        public String getId() {
            return this.id;
        }
        public String getRawPrefix() {
            return this.rawprefix;
        }
        public String getPrefixColor() {
            return this.rawcolor;
        }
        public String getPrefix() {
            return this.prefix;
        }
        public List<String> getPerms() {
            return this.perms;
        }
    }
}
