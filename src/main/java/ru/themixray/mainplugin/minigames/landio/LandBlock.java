package ru.themixray.mainplugin.minigames.landio;

import org.bukkit.Material;
import org.bukkit.block.Block;

public class LandBlock {
    public final int x;
    public final int z;
    private Material m;
    private Block b;

    public LandBlock(int x, int z) {
        this.b = null;
        this.m = null;
        this.x = x;
        this.z = z;
    }

    public LandBlock(Block b) {
        this(b.getX(), b.getZ());
        this.b = b;
    }

    public LandBlock add(int x, int z) {
        return new LandBlock(this.x + x, this.z + z);
    }

    public void setType(Material m) {
        if (b == null) b = LandioMinigame.world.getBlockAt(x, LandioMinigame.default_y, z);
        b.setType(m);
        this.m = m;
    }

    public Material getType() {
        if (b == null) b = LandioMinigame.world.getBlockAt(x, LandioMinigame.default_y, z);
        if (m == null) m = b.getType();
        return m;
    }

    public Block getBlock() {
        if (b == null) b = LandioMinigame.world.getBlockAt(x, LandioMinigame.default_y, z);
        return b;
    }

    public boolean equals(Object o) {
        if (o instanceof LandBlock b) {
            return b.x == x && b.z == z;
        }
        return false;
    }

    public String toString() {
        return "[" + x + "," + z + "," + m + "]";
    }
}
