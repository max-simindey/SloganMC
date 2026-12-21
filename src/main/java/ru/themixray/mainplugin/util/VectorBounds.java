package ru.themixray.mainplugin.util;

import org.bukkit.util.Vector;

public class VectorBounds {
    private Vector v1;
    private Vector v2;
    private Vector min;
    private Vector max;

    public VectorBounds(Vector v1, Vector v2) {
        this.v1 = v1;
        this.v2 = v2;
        this.min = Vector.getMinimum(v1,v2);
        this.max = Vector.getMaximum(v1,v2);
    }

    public static VectorBounds fromString(String s) {
        String[] ss = s.split(";");
        String[] ss1 = ss[0].split(",");
        String[] ss2 = ss[1].split(",");
        Vector v1 = new Vector(
                Integer.parseInt(ss1[0]),
                Integer.parseInt(ss1[1]),
                Integer.parseInt(ss1[2]));
        Vector v2 = new Vector(
                Integer.parseInt(ss2[0]),
                Integer.parseInt(ss2[1]),
                Integer.parseInt(ss2[2]));
        return new VectorBounds(v1,v2);
    }

    public boolean contains(Vector v) {
        return min.getX() <= v.getX() &&
                min.getY() <= v.getY() &&
                min.getZ() <= v.getZ() &&
                max.getX() >= v.getX() &&
                max.getY() >= v.getY() &&
                max.getZ() >= v.getZ();
    }

    public Vector getRand() {
        return new Vector(
            SomeUtil.randint(min.getBlockX(),max.getBlockX()),
            SomeUtil.randint(min.getBlockY(),max.getBlockY()),
            SomeUtil.randint(min.getBlockZ(),max.getBlockZ()));
    }

    public Vector getMin() {
        return min;
    }

    public Vector getMax() {
        return max;
    }

    public Vector getVec1() {
        return v1;
    }

    public Vector getVec2() {
        return v2;
    }
}
