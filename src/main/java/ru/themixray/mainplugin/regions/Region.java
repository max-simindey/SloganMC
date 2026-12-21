package ru.themixray.mainplugin.regions;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.util.Vector;
import ru.themixray.mainplugin.util.SomeUtil;
import ru.themixray.mainplugin.util.TableRow;

import java.util.List;

public class Region extends TableRow {
    private final RegionManager regionManager;

    public Region(long id, RegionManager regionManager) {
        super(id);
        this.regionManager = regionManager;
    }

    public static int getBlocks(List<Integer> axis) {
        return axis.get(3) * axis.get(4) * axis.get(5);
    }

    public static boolean collides(List<Integer> a, List<Integer> b)  {
        Vector a_pos_min = new Vector(a.get(0), a.get(1), a.get(2));
        Vector b_pos_min = new Vector(b.get(0), b.get(1), b.get(2));

        Vector a_pos_max = new Vector(a.get(0) + a.get(3), a.get(1) + a.get(4), a.get(2) + a.get(5));
        Vector b_pos_max = new Vector(b.get(0) + b.get(3), b.get(1) + b.get(4), b.get(2) + b.get(5));

        return a_pos_min.getBlockX() <= b_pos_max.getBlockX() &&
                a_pos_max.getBlockX() >= b_pos_min.getBlockX() &&
                a_pos_min.getBlockY() <= b_pos_max.getBlockY() &&
                a_pos_max.getBlockY() >= b_pos_min.getBlockY() &&
                a_pos_min.getBlockZ() <= b_pos_max.getBlockZ() &&
                a_pos_max.getBlockZ() >= b_pos_min.getBlockZ();
    }

    public boolean contains(Location pos_one, Location pos_two, Location pos) {
        return pos.getBlockX() >= Math.min(pos_one.getBlockX(), pos_two.getBlockX()) &&
                pos.getBlockX() <= Math.max(pos_one.getBlockX(), pos_two.getBlockX()) &&
                pos.getBlockY() >= Math.min(pos_one.getBlockY(), pos_two.getBlockY()) &&
                pos.getBlockY() <= Math.max(pos_one.getBlockY(), pos_two.getBlockY()) &&
                pos.getBlockZ() >= Math.min(pos_one.getBlockZ(), pos_two.getBlockZ()) &&
                pos.getBlockZ() <= Math.max(pos_one.getBlockZ(), pos_two.getBlockZ());
    }

    public static List<Integer> getAxis(Location pos_one, Location pos_two) {
        return List.of(
                Math.min(pos_one.getBlockX(), pos_two.getBlockX()),
                Math.min(pos_one.getBlockY(), pos_two.getBlockY()),
                Math.min(pos_one.getBlockZ(), pos_two.getBlockZ()),

                Math.max(pos_one.getBlockX(), pos_two.getBlockX()) - Math.min(pos_one.getBlockX(), pos_two.getBlockX()),
                Math.max(pos_one.getBlockY(), pos_two.getBlockY()) - Math.min(pos_one.getBlockY(), pos_two.getBlockY()),
                Math.max(pos_one.getBlockZ(), pos_two.getBlockZ()) - Math.min(pos_one.getBlockZ(), pos_two.getBlockZ())
        );
    }

    public List<Integer> getAxis() {
        return getAxis(getPosOne(),getPosTwo());
    }

    public int getBlocks() {
        return getBlocks(getAxis());
    }

    public boolean contains(Location pos) {
        return contains(getPosOne(), getPosTwo(), pos);
    }

    public boolean collides(Region region)  {
        return collides(getAxis(), region.getAxis());
    }

    public String getName() {
        return _getString("name");
    }

    public Location getPosOne() {
        Location loc = _getCache("loc_one");

        if (loc == null)
            loc = _setCache("loc_one",
                SomeUtil.parseVector(_getString("pos_one"))
                    .toLocation(Bukkit.getWorld(_getString("world"))));

        return loc;
    }

    public void setPosOne(Location pos_one) {
        _setCache("loc_one", pos_one);
        _setString("pos_one", SomeUtil.serializeVector(pos_one.toVector()));
        _setString("world", pos_one.getWorld().getName());
    }

    public Location getPosTwo() {
        Location loc = _getCache("loc_two");

        if (loc == null)
            loc = _setCache("loc_two",
                    SomeUtil.parseVector(_getString("pos_two"))
                            .toLocation(Bukkit.getWorld(_getString("world"))));

        return loc;
    }

    public void setPosTwo(Location pos_two) {
        _setCache("loc_two", pos_two);
        _setString("pos_two", SomeUtil.serializeVector(pos_two.toVector()));
        _setString("world", pos_two.getWorld().getName());
    }

    public Rules getRules() {
        Rules rules = _getCache("rules_obj");

        if (rules == null)
            rules = _setCache("rules_obj", Rules.deserialize(_getString("rules")));

        return rules;
    }

    public void setRules(Rules rules) {
        _setCache("rules_obj", rules);
        _setString("rules", Rules.serialize(rules));
    }

    public List<String> getOwners() {
        List<String> owners = _getCache("owners_list");

        if (owners == null)
            owners = _setCache("owners_list", RegionManager.deserializePlayers(_getString("owners")));

        return owners;
    }

    public void setOwners(List<String> owners) {
        _setCache("owners_list", owners);
        _setString("owners", RegionManager.serializePlayers(owners));
    }

    public void remove() {
        TableRow.removeRow("regions",id);
        regionManager.regions.remove(this);
    }

    public String getTableName() {
        return "regions";
    }

    public long getID() {
        return id;
    }
}
