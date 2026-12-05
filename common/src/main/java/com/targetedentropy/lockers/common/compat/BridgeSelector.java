package com.targetedentropy.lockers.common.compat;

import com.targetedentropy.lockers.common.config.CommonConfig.AccessoryImplPreference;
import java.util.Objects;
import java.util.Optional;

/**
 * Pure selection logic that picks one accessory API (or none) given the
 * installed mods and the configured preference. NeoForge calls
 * {@link #choose} at mod construction with {@code ModList.isLoaded(...)}.
 */
public final class BridgeSelector {

    private BridgeSelector() {}

    public enum Kind { CURIOS, ACCESSORIES, NOOP }

    /**
     * The chosen bridge, and the preference that could not be honoured (so
     * the caller can warn), if any.
     */
    public record Selection(Kind kind, Optional<Kind> unmetPreference) {
        public Selection {
            Objects.requireNonNull(kind, "kind");
            Objects.requireNonNull(unmetPreference, "unmetPreference");
        }
    }

    public static Selection choose(boolean curiosAvailable, boolean accessoriesAvailable,
                                   AccessoryImplPreference preference) {
        Objects.requireNonNull(preference, "preference");
        Kind auto = curiosAvailable ? Kind.CURIOS      // Curios wins on AUTO (larger ecosystem)
                : accessoriesAvailable ? Kind.ACCESSORIES
                : Kind.NOOP;
        return switch (preference) {
            case AUTO -> new Selection(auto, Optional.empty());
            case NONE -> new Selection(Kind.NOOP, Optional.empty());
            case CURIOS -> honour(Kind.CURIOS, curiosAvailable, auto);
            case ACCESSORIES -> honour(Kind.ACCESSORIES, accessoriesAvailable, auto);
        };
    }

    private static Selection honour(Kind wanted, boolean available, Kind auto) {
        return available
                ? new Selection(wanted, Optional.empty())
                : new Selection(auto, Optional.of(wanted));
    }
}
