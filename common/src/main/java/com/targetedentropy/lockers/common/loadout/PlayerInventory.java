package com.targetedentropy.lockers.common.loadout;

import com.targetedentropy.lockers.common.model.ItemBlob;

/**
 * Port onto a player's main inventory.
 *
 * @param <P> the platform player type
 */
@FunctionalInterface
public interface PlayerInventory<P> {

    /** Give {@code stack} to the player, dropping it at their feet if the inventory is full. */
    void give(P player, ItemBlob stack);
}
