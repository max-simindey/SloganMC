package ru.themixray.mainplugin.minigames.capybara;

import com.sk89q.worldedit.EditSession;
import com.sk89q.worldedit.WorldEdit;
import com.sk89q.worldedit.WorldEditException;
import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldedit.extent.clipboard.Clipboard;
import com.sk89q.worldedit.extent.clipboard.io.ClipboardFormat;
import com.sk89q.worldedit.extent.clipboard.io.ClipboardFormats;
import com.sk89q.worldedit.function.mask.BlockTypeMask;
import com.sk89q.worldedit.function.mask.Masks;
import com.sk89q.worldedit.function.operation.Operation;
import com.sk89q.worldedit.function.operation.Operations;
import com.sk89q.worldedit.math.BlockVector3;
import com.sk89q.worldedit.session.ClipboardHolder;
import com.sk89q.worldedit.world.block.BlockTypes;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;

public class CapybaraTheme {
    private final CapybaraMinigame capybaraMinigame;
    private Clipboard clipboard;
    private String name;
    private int price;

    public CapybaraTheme(CapybaraMinigame capybaraMinigame, String name, File f, int price) {
        this.capybaraMinigame = capybaraMinigame;
        this.name = name;
        try {
            ClipboardFormat format = ClipboardFormats.findByFile(f);
            this.clipboard = format.getReader(new FileInputStream(f)).read();
        } catch (IOException e) {
            e.printStackTrace();
        }
        this.price = price;
    }

    public void pasteClipboard(int[] plot_pos) {
        com.sk89q.worldedit.world.World w = BukkitAdapter.adapt(capybaraMinigame.world);
        try (EditSession editSession = WorldEdit.getInstance().newEditSession(w)) {
            Operation operation = new ClipboardHolder(getClipboard())
                    .createPaste(editSession)
                    .maskSource(Masks.negate(new BlockTypeMask(getClipboard(), BlockTypes.BLACK_SHULKER_BOX)))
                    .to(BlockVector3.at(plot_pos[0] * 32, 2, plot_pos[1] * 32))
                    .build();
            Operations.complete(operation);
        } catch (WorldEditException e) {
            e.printStackTrace();
        }
    }

    public int getPrice() {
        return price;
    }

    public Clipboard getClipboard() {
        return clipboard;
    }

    public String getName() {
        return name;
    }
}
