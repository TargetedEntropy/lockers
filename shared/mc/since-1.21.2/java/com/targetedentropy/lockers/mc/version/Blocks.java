package com.targetedentropy.lockers.mc.version;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

/**
 * Constructing blocks and items, and world height. Since 1.21.2 a block's or
 * item's registry id must be on its Properties before it is constructed
 * ("Block id not set" otherwise), and {@code getMaxBuildHeight() - 1} is
 * {@code getMaxY()}.
 */
public final class Blocks {

    private Blocks() {}

    public static BlockBehaviour.Properties properties(String name) {
        return BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, Ids.id(name)));
    }

    public static BlockItem blockItem(Block block, String name) {
        return new BlockItem(block, new Item.Properties()
                .setId(ResourceKey.create(Registries.ITEM, Ids.id(name)))
                .useBlockDescriptionPrefix());
    }

    /** Highest buildable Y coordinate (inclusive). */
    public static int maxY(LevelHeightAccessor level) {
        return level.getMaxY();
    }
}
