package ru.themixray.mainplugin.minigames.bedwars;

import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class BedwarsTeam {
    public boolean have_bed;
    public boolean dead;
    public List<BedwarsPlayer> players;
    public BedwarsIsland island;

    public BedwarsTeam(BedwarsIsland s) {
        have_bed = true;
        dead = false;
        players = new ArrayList<>();
        island = s;
    }

    public void leavePlayer(UUID p) {
        for (BedwarsPlayer pl : players)
            if (pl.uuid.equals(p))
                pl.left = true;
    }

    public void killPlayer(UUID p) {
        for (BedwarsPlayer pl : players)
            if (pl.uuid.equals(p))
                pl.dead = true;
    }

    public void removePlayer(UUID p) {
        for (int i = 0; i < players.size(); i++)
            if (players.get(i).uuid.equals(p))
                players.remove(i);
    }

    public void addPlayer(Player p) {
        players.add(new BedwarsPlayer(p));
    }

    public void removePlayer(Player p) {
        removePlayer(p.getUniqueId());
    }

    public void leavePlayer(Player p) {
        leavePlayer(p.getUniqueId());
    }
}
