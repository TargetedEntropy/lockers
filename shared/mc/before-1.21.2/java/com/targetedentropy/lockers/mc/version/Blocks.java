package com.targetedentropy.lockers.mc.version;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

/**
 * Constructing blocks and items.
 */
public final class Blocks {

    private Blocks() {}

    public static BlockBehaviour.Properties properties(String name) {
        return BlockBehaviour.Properties.of();
    }

    public static BlockItem blockItem(Block block, String name) {
        return new BlockItem(block, new Item.Properties());
    }
}
