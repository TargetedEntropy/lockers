package com.targetedentropy.lockers.mc.version;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

/**
 * Constructing blocks and items, and world height.
 */
public final class Blocks {

    private Blocks() {}

    public static BlockBehaviour.Properties properties(String name) {
        return BlockBehaviour.Properties.of();
    }

    public static BlockItem blockItem(Block block, String name) {
        return new BlockItem(block, new Item.Properties());
    }

    /** Highest buildable Y coordinate (inclusive). */
    public static int maxY(LevelHeightAccessor level) {
        return level.getMaxBuildHeight() - 1;
    }
}
