package com.targetedentropy.lockers.neoforge.block;

import net.minecraft.util.StringRepresentable;

/**
 * Which cell of the 3-tall Locker structure a block position is. Each part
 * renders its own slice of the model and is solid. Only {@code BOTTOM} has
 * the {@link LockerBlockEntity}; right-click on any part forwards to it.
 */
public enum LockerPart implements StringRepresentable {
    BOTTOM("bottom", 0),
    MIDDLE("middle", 1),
    TOP("top", 2);

    private final String name;
    private final int heightAboveBottom;

    LockerPart(String name, int heightAboveBottom) {
        this.name = name;
        this.heightAboveBottom = heightAboveBottom;
    }

    @Override public String getSerializedName() { return name; }

    /** How many blocks above the BOTTOM cell this part sits. */
    public int heightAboveBottom() { return heightAboveBottom; }
}
