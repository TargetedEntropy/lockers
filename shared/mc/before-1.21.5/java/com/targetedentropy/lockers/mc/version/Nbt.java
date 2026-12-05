package com.targetedentropy.lockers.mc.version;

import java.util.Optional;
import java.util.Set;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.LongTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;

/**
 * NBT access.
 */
public final class Nbt {

    private Nbt() {}

    public static Optional<CompoundTag> compound(CompoundTag tag, String key) {
        return tag.contains(key, Tag.TAG_COMPOUND) ? Optional.of(tag.getCompound(key)) : Optional.empty();
    }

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
}
