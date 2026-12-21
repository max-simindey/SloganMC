package ru.themixray.mainplugin.util;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public class TeamManager implements Listener {
    public Map<Player,String> teams;
    public JavaPlugin plugin;

    public TeamManager(JavaPlugin plugin) {
        this.plugin = plugin;
        this.teams = new HashMap<>();
        Bukkit.getPluginManager()
            .registerEvents(this,plugin);
    }

    public Team createTeam(Player p, String name,Consumer<Team> c) {
        removeTeam(p);
        Team t = p.getScoreboard().registerNewTeam(name);
        c.accept(t);
        t.addEntry(p.getName());
        teams.put(p,name);
        return t;
    }

    public Team getTeam(Player p) {
        Scoreboard sb = p.getScoreboard();
        if (teams.containsKey(p)) {
            Team t = sb.getTeam(teams.get(p));
            if (t != null) return t;
            else teams.remove(p);
        }
        return null;
    }

    public void removeTeam(Player p) {
        Scoreboard sb = p.getScoreboard();
        if (teams.containsKey(p)) {
            Team t = sb.getTeam(teams.get(p));
            if (t != null) {
                t.removeEntry(p.getName());
                t.unregister();
            }
            teams.remove(p);
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        removeTeam(e.getPlayer());
    }
}
