package ru.themixray.mainplugin.minigames.colorbattle;

import com.sk89q.worldedit.EditSession;
import com.sk89q.worldedit.WorldEdit;
import com.sk89q.worldedit.WorldEditException;
import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldedit.extent.clipboard.Clipboard;
import com.sk89q.worldedit.extent.clipboard.io.ClipboardFormat;
import com.sk89q.worldedit.extent.clipboard.io.ClipboardFormats;
import com.sk89q.worldedit.function.operation.Operation;
import com.sk89q.worldedit.function.operation.Operations;
import com.sk89q.worldedit.math.BlockVector3;
import com.sk89q.worldedit.session.ClipboardHolder;
import org.bukkit.Location;
import org.bukkit.Material;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class Picture {
    public int[] size;
    public Clipboard clipboard;
    public List<PicturePalette> palletes;
    public File file;

    public Picture(File f) {
        this.file = f;
        try {
            ClipboardFormat format = ClipboardFormats.findByFile(f);
            clipboard = format.getReader(new FileInputStream(f)).read();
            BlockVector3 v = clipboard.getDimensions();
            size = new int[]{v.getBlockX(), v.getBlockZ()};

            palletes = new ArrayList<>();

            BlockVector3 min = clipboard.getMinimumPoint();
            BlockVector3 max = clipboard.getMaximumPoint();

            for (int x = min.getBlockX(); x <= max.getBlockX(); x++) {
                for (int y = min.getBlockY(); y <= max.getBlockY(); y++) {
                    for (int z = min.getBlockZ(); z <= max.getBlockZ(); z++) {
                        Material m = Material.valueOf(clipboard.getBlock(BlockVector3.at(x, y, z))
                                .getBlockType().getId().substring("minecraft:".length()).toUpperCase());
                        boolean found = false;
                        for (PicturePalette p : palletes) {
                            if (p.material.equals(m)) {
                                found = true;
                                p.count += 1;
                            }
                        }
                        if (!found) palletes.add(new PicturePalette(m, 1));
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void paste(Location l) {
        com.sk89q.worldedit.world.World w = BukkitAdapter.adapt(l.getWorld());
        try (EditSession editSession = WorldEdit.getInstance().newEditSession(w)) {
            Operation operation = new ClipboardHolder(clipboard).createPaste(editSession)
                    .to(BlockVector3.at(l.getBlockX(), l.getBlockY(), l.getBlockZ())).build();
            Operations.complete(operation);
        } catch (WorldEditException e) {
            e.printStackTrace();
        }
    }

    public boolean equals(Object o) {
        if (o instanceof Picture s)
            return s.file.equals(file);
        return false;
    }
}
