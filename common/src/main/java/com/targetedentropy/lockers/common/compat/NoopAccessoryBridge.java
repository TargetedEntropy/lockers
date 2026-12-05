package com.targetedentropy.lockers.common.compat;

import com.targetedentropy.lockers.common.model.ItemBlob;
import com.targetedentropy.lockers.common.model.SlotId;
import java.util.Map;
import java.util.Optional;

/**
 * The bridge used when neither Curios nor Accessories is in use. It has no
 * slots: nothing is captured, and every stack offered to it is handed back.
 * Armor and offhand are still saved by the Locker.
 */
public final class NoopAccessoryBridge<P> implements AccessoryBridge<P> {

    public static final String ID = "noop";

    @Override public String id() { return ID; }

    @Override public Map<SlotId, ItemBlob> read(P player) { return Map.of(); }

    @Override public Optional<ItemBlob> put(P player, SlotId slot, ItemBlob stack) { return Optional.of(stack); }

    @Override public void clear(P player, SlotId slot) { /* no slots */ }
}
