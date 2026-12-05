package com.targetedentropy.lockers.common.compat;

import com.targetedentropy.lockers.common.loadout.SlotStore;
import com.targetedentropy.lockers.common.model.SlotId;

/**
 * The accessory slots of one accessory mod (Curios, Accessories) as a
 * {@link SlotStore} keyed by {@link SlotId}. Parameterized on the platform
 * player type so {@code common} never imports {@code net.minecraft.*};
 * {@link NoopAccessoryBridge} is the fallback when neither mod is in use.
 * <p>
 * A bridge holds only the slots in its own namespace: {@link #put} hands back
 * a stack whose slot id it does not own, so a loadout saved under one mod is
 * returned to the inventory rather than lost when the server switches mods.
 *
 * @param <P> the platform player type
 */
public interface AccessoryBridge<P> extends SlotStore<P, SlotId> {

    /** A short identifier ({@code "curios"}, {@code "accessories"}, {@code "noop"}) for logging. */
    String id();
}
