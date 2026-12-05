package com.targetedentropy.lockers.common.model;

import java.util.Arrays;
import java.util.Objects;

/**
 * One item stack, serialized by the platform layer into opaque bytes so that
 * {@code common} never sees a Minecraft type. Immutable, with value equality
 * over the bytes (a bare {@code byte[]} compares by identity).
 */
public record ItemBlob(byte[] bytes) {

    public ItemBlob {
        Objects.requireNonNull(bytes, "bytes");
        bytes = bytes.clone();
    }

    /** A copy of the serialized stack. */
    @Override
    public byte[] bytes() {
        return bytes.clone();
    }

    public int length() {
        return bytes.length;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof ItemBlob b && Arrays.equals(bytes, b.bytes);
    }

    @Override
    public int hashCode() {
        return Arrays.hashCode(bytes);
    }

    @Override
    public String toString() {
        return "ItemBlob[length=" + bytes.length + "]";
    }
}
