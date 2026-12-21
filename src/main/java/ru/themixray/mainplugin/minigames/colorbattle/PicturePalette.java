package ru.themixray.mainplugin.minigames.colorbattle;

import org.bukkit.Material;

public class PicturePalette {
    public Material material;
    public int count;

    public PicturePalette(Material m, int c) {
        material = m;
        count = c;
    }

    public String toString() {
        return "pallete{material=" + material + ",count=" + count + "}";
    }
}
