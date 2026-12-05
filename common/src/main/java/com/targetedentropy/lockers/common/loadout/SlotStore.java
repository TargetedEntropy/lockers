package com.targetedentropy.lockers.common.loadout;

import com.targetedentropy.lockers.common.model.ItemBlob;
import java.util.Map;
import java.util.Optional;

/**
 * A set of a player's equipment slots, addressed by {@code K}: the vanilla
 * armor + offhand slots ({@code EquipmentSlot}) or an accessory mod's slots
 * ({@code SlotId}). Implementations only move stacks; every rule about where
 * displaced items go lives in {@link LoadoutService}.
 *
 * @param <P> the platform player type
 * @param <K> the slot key type
 */
public interface SlotStore<P, K> {

    /** The occupied slots and their stacks. Empty slots are omitted. */
    Map<K, ItemBlob> read(P player);

    /**
     * Put {@code stack} into {@code slot} and return what it displaced. If
     * this player has no such slot, the slot is left alone and {@code stack}
     * itself is returned: either way the caller holds whatever did not end up
     * equipped.
     */
    Optional<ItemBlob> put(P player, K slot, ItemBlob stack);

    /** Empty {@code slot}, discarding its stack. Unknown slots are ignored. */
    void clear(P player, K slot);
}
