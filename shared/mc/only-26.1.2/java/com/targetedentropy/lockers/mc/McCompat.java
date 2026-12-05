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
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.block.Block;

/**
 * Minecraft 26.1.2 side of the version seam. See the 1.21.1 module's
 * {@code McCompat} for the contract; signatures match across modules.
 */
public final class McCompat {

    private McCompat() {}

    /** 26.1: {@code ResourceLocation} was renamed {@code Identifier}. */
    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(Lockers.MOD_ID, path);
    }

    /** 26.1: {@code displayClientMessage(msg, true)} became {@code sendOverlayMessage}. */
    public static void overlay(ServerPlayer player, Component message) {
        player.sendOverlayMessage(message);
    }

    /** 26.1: authlib 7 made {@code GameProfile} a record. */
    public static String profileName(ServerPlayer player) {
        return player.getGameProfile().name();
    }

    /** 26.1: numeric permission levels became named permission sets. */
    public static boolean isOp(ServerPlayer player) {
        return player.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER);
    }

    /** 26.1: {@code CompoundTag.getCompound} already returns {@code Optional}. */
    public static Optional<CompoundTag> compound(CompoundTag tag, String key) {
        return tag.getCompound(key);
    }

    /** The keys of {@code tag}. 26.1: {@code getAllKeys} became {@code keySet}, and the primitive tags became records. */
    public static Set<String> keys(CompoundTag tag) {
        return tag.keySet();
    }

    public static String value(StringTag tag) {
        return tag.value();
    }

    public static int value(IntTag tag) {
        return tag.value();
    }

    public static long value(LongTag tag) {
        return tag.value();
    }

    /** Highest buildable Y coordinate (inclusive). */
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
