package ru.themixray.mainplugin.minigames.landio;

import org.bukkit.Material;

import java.util.ArrayList;
import java.util.List;

public enum LandColor {
    RED (Material.RED_CONCRETE,Material.RED_CONCRETE_POWDER),
    ORANGE (Material.ORANGE_CONCRETE,Material.ORANGE_CONCRETE_POWDER),
    YELLOW (Material.YELLOW_CONCRETE,Material.YELLOW_CONCRETE_POWDER),
    LIME (Material.LIME_CONCRETE,Material.LIME_CONCRETE_POWDER),
    GREEN (Material.GREEN_CONCRETE,Material.GREEN_CONCRETE_POWDER),
    CYAN (Material.CYAN_CONCRETE,Material.CYAN_CONCRETE_POWDER),
    LIGHT_BLUE (Material.LIGHT_BLUE_CONCRETE,Material.LIGHT_BLUE_CONCRETE_POWDER),
    BLUE (Material.BLUE_CONCRETE,Material.BLUE_CONCRETE_POWDER),
    PURPLE (Material.PURPLE_CONCRETE,Material.PURPLE_CONCRETE_POWDER),
    MAGENTA (Material.MAGENTA_CONCRETE,Material.MAGENTA_CONCRETE_POWDER),
    WHITE (Material.WHITE_CONCRETE,Material.WHITE_CONCRETE_POWDER),
    LIGHT_GRAY (Material.LIGHT_GRAY_CONCRETE,Material.LIGHT_GRAY_CONCRETE_POWDER),
    GRAY (Material.GRAY_CONCRETE,Material.GRAY_CONCRETE_POWDER),
    BLACK (Material.BLACK_CONCRETE,Material.BLACK_CONCRETE_POWDER),

    QUARTZ (Material.SMOOTH_QUARTZ,Material.CHISELED_QUARTZ_BLOCK),
    PURPUR (Material.PURPUR_BLOCK,Material.PURPUR_PILLAR),
    COPPER (Material.COPPER_BLOCK,Material.CUT_COPPER),
    END (Material.END_STONE_BRICKS,Material.END_STONE),
    NETHERITE (Material.NETHERITE_BLOCK,Material.BLACKSTONE),
    PRISMARINE (Material.PRISMARINE_BRICKS,Material.PRISMARINE),
    SPRUCE (Material.STRIPPED_SPRUCE_WOOD,Material.SPRUCE_PLANKS),
    OAK (Material.STRIPPED_OAK_WOOD,Material.OAK_PLANKS),
    BIRCH (Material.STRIPPED_BIRCH_WOOD,Material.BIRCH_PLANKS),
    JUNGLE (Material.STRIPPED_JUNGLE_WOOD,Material.JUNGLE_PLANKS),
    ACACIA (Material.STRIPPED_ACACIA_WOOD,Material.ACACIA_PLANKS),
    CRIMSON (Material.STRIPPED_CRIMSON_HYPHAE,Material.CRIMSON_PLANKS),
    WARPED (Material.STRIPPED_WARPED_HYPHAE,Material.WARPED_PLANKS),
    STONE (Material.STONE,Material.COBBLESTONE),
    STONE_BRICKS (Material.STONE_BRICKS,Material.CHISELED_STONE_BRICKS),
    ANDESITE (Material.POLISHED_ANDESITE,Material.ANDESITE),
    GRANITE (Material.POLISHED_GRANITE,Material.GRANITE),
    DIORITE (Material.POLISHED_DIORITE,Material.DIORITE),
    MOSSY_STONE_BRICKS (Material.MOSSY_STONE_BRICKS,Material.MOSSY_COBBLESTONE),
    BASALT (Material.SMOOTH_BASALT,Material.BASALT),
    SAND (Material.SANDSTONE,Material.SAND),
    RED_SAND (Material.RED_SANDSTONE,Material.RED_SAND),
    NETHER (Material.RED_NETHER_BRICKS,Material.NETHERRACK);

    public final Material filling;
    public final Material drawing;
    LandColor(Material filling, Material drawing) {
        this.drawing = drawing;
        this.filling = filling;
    }
}
