package com.targetedentropy.lockers.common.loadout;

/** The loadout operations a player can request on one Locker slot. */
public enum LoadoutAction {
    /** Move the player's gear into the slot. */
    SAVE,
    /** Move the slot's gear onto the player. */
    LOAD,
    /** Rename the slot's loadout. */
    RENAME,
    /** Throw away the slot's loadout. */
    DELETE
}
