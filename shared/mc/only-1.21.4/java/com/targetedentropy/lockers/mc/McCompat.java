package com.targetedentropy.lockers.mc;

import java.util.Optional;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.state.BlockBehaviour;
import java.util.Set;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.LongTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.block.Block;

/**
 * Minecraft 1.21.4 side of the version seam. See the 1.21.1 module's
 * {@code McCompat} for the contract; signatures match across modules.
 */
public final class McCompat {

    private McCompat() {}

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(Lockers.MOD_ID, path);
    }

    /** Show {@code message} on the player's action bar. */
    public static void overlay(ServerPlayer player, Component message) {
        player.displayClientMessage(message, true);
    }

    public static String profileName(ServerPlayer player) {
        return player.getGameProfile().getName();
    }

    /** Vanilla permission level 2 (gamemaster commands). */
    public static boolean isOp(ServerPlayer player) {
        return player.hasPermissions(2);
    }

    public static Optional<CompoundTag> compound(CompoundTag tag, String key) {
        return tag.contains(key, Tag.TAG_COMPOUND) ? Optional.of(tag.getCompound(key)) : Optional.empty();
    }

    /** The keys of {@code tag}. */
    public static Set<String> keys(CompoundTag tag) {
        return tag.getAllKeys();
    }

    public static String value(StringTag tag) {
        return tag.getAsString();
    }

    public static int value(IntTag tag) {
        return tag.getAsInt();
    }

    public static long value(LongTag tag) {
        return tag.getAsLong();
    }

    /** Highest buildable Y coordinate (inclusive). 1.21.4 replaced getMaxBuildHeight() with getMaxY(). */
    public static int maxY(LevelHeightAccessor level) {
        return level.getMaxY();
    }


    /** 1.21.2+: a block's registry id must be on its Properties before it is constructed. */
    public static BlockBehaviour.Properties blockProperties(String name) {
        return BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, id(name)));
    }

    public static BlockItem blockItem(Block block, String name) {
        return new BlockItem(block, new Item.Properties()
                .setId(ResourceKey.create(Registries.ITEM, id(name)))
                .useBlockDescriptionPrefix());
    }
}
