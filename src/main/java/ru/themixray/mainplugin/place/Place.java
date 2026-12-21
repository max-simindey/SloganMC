package ru.themixray.mainplugin.place;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import ru.themixray.mainplugin.util.TableRow;

public class Place extends TableRow {
    public Place(long id) {
        super(id);
    }

    public boolean isPrivate() {
        return _getBool("private");
    }

    public String getPlayer() {
        return _getString("player");
    }

    public String getName() {
        return _getString("name");
    }

    public void setLoc(Location loc) {
        _setInt("x", loc.getBlockX());
        _setInt("y", loc.getBlockZ());
        _setInt("z", loc.getBlockZ());
        _setString("world", loc.getWorld().getName());
    }

    public Location getLoc() {
        return new Location(Bukkit.getWorld(_getString("world")), _getInt("x"), _getInt("y"), _getInt("z"));
    }

    public String getTableName() {
        return "place";
    }

    public long getID() {
        return id;
    }
}
