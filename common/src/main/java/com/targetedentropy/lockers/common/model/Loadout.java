package com.targetedentropy.lockers.common.model;

import java.time.Instant;
import java.util.Map;
import java.util.Objects;

/**
 * A single saved loadout inside a Locker.
 * <p>
 * {@code equipment} maps the five {@link EquipmentSlot} entries to the stack
 * stored there; absent entries = empty slot. {@code accessories} is the same
 * concept for Curios/Accessories slots keyed by {@link SlotId}. Both maps are
 * copied on construction and reject {@code null} keys and values.
 */
public record Loadout(
        String name,
        Instant savedAt,
        Map<EquipmentSlot, ItemBlob> equipment,
        Map<SlotId, ItemBlob> accessories
) {

    public static final int MAX_NAME_LENGTH = 32;

    public Loadout {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(savedAt, "savedAt");
        if (name.length() > MAX_NAME_LENGTH) {
            throw new IllegalArgumentException("loadout name exceeds " + MAX_NAME_LENGTH + " chars");
        }
        equipment = Map.copyOf(equipment);
        accessories = Map.copyOf(accessories);
    }

    /** Empty loadout with the given display name. */
    public static Loadout empty(String name, Instant now) {
        return new Loadout(name, now, Map.of(), Map.of());
    }

    /**
     * Normalise a player-supplied loadout name: strip whitespace, fall back to
     * {@code fallback} when blank or {@code null}, and truncate to
     * {@link #MAX_NAME_LENGTH}. Client input is untrusted, so every name that
     * reaches a {@code Loadout} goes through here.
     */
    public static String sanitizeName(String raw, String fallback) {
        if (raw == null) return fallback;
        String trimmed = raw.strip();
        if (trimmed.isEmpty()) return fallback;
        return trimmed.length() > MAX_NAME_LENGTH ? trimmed.substring(0, MAX_NAME_LENGTH) : trimmed;
    }

    public Loadout withName(String newName) {
        return new Loadout(newName, savedAt, equipment, accessories);
    }
}
