package com.targetedentropy.lockers.neoforge.nbt;

import com.targetedentropy.lockers.common.model.ItemBlob;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Optional;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.item.ItemStack;

/**
 * {@link ItemStack} ↔ {@link ItemBlob}: how the Locker stores items inside
 * {@code common}'s {@code Loadout} without leaking Minecraft types into it.
 * <p>
 * Goes through {@code ItemStack.CODEC} with registry-scoped {@code RegistryOps},
 * which every MC line we ship supports (26.1 removed the older
 * {@code ItemStack.save}/{@code parseOptional} pair, which wrapped this same
 * codec).
 */
public final class ItemStackSerializer {

    private ItemStackSerializer() {}

    /** The stack as a blob, or empty for an empty stack. */
    public static Optional<ItemBlob> encode(ItemStack stack, HolderLookup.Provider registries) {
        if (stack.isEmpty()) return Optional.empty();
        RegistryOps<Tag> ops = registries.createSerializationContext(NbtOps.INSTANCE);
        Tag raw = ItemStack.CODEC.encodeStart(ops, stack)
                .getOrThrow(s -> new IllegalStateException("ItemStack encode failed: " + s));
        if (!(raw instanceof CompoundTag tag)) {
            throw new IllegalStateException(
                    "ItemStack.CODEC produced non-compound: " + raw.getClass().getSimpleName());
        }
        ByteArrayOutputStream buf = new ByteArrayOutputStream(64);
        try (DataOutputStream out = new DataOutputStream(buf)) {
            NbtIo.write(tag, out);
        } catch (IOException e) {
            throw new UncheckedIOException("failed to serialize ItemStack", e);
        }
        return Optional.of(new ItemBlob(buf.toByteArray()));
    }

    /**
     * The stack a blob holds, or empty if it no longer parses: typically an
     * item from a mod that has since been removed. Callers decide what to do
     * with such a stack; it is never turned into air here.
     */
    public static Optional<ItemStack> decode(ItemBlob blob, HolderLookup.Provider registries) {
        try (DataInputStream in = new DataInputStream(new ByteArrayInputStream(blob.bytes()))) {
            CompoundTag tag = NbtIo.read(in, NbtAccounter.unlimitedHeap());
            RegistryOps<Tag> ops = registries.createSerializationContext(NbtOps.INSTANCE);
            return ItemStack.CODEC.parse(ops, tag).result();
        } catch (IOException e) {
            return Optional.empty();
        }
    }
}
