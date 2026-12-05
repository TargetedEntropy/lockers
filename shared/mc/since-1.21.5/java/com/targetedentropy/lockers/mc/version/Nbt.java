package com.targetedentropy.lockers.mc.version;

import java.util.Optional;
import java.util.Set;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.LongTag;
import net.minecraft.nbt.StringTag;

/**
 * NBT access. 1.21.5 made the getters return {@code Optional}, renamed
 * {@code getAllKeys} to {@code keySet} and turned the primitive tags into records.
 */
public final class Nbt {

    private Nbt() {}

    public static Optional<CompoundTag> compound(CompoundTag tag, String key) {
        return tag.getCompound(key);
    }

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
}
