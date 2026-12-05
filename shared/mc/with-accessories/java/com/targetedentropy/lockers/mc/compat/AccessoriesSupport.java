package com.targetedentropy.lockers.mc.compat;

import com.targetedentropy.lockers.common.compat.AccessoryBridge;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.server.level.ServerPlayer;

/**
 * Built for a loader and MC version with an Accessories release. The
 * supplier keeps {@link AccessoriesBridge} (and the Accessories API it links
 * against) unloaded until the selector picks it.
 */
public final class AccessoriesSupport {

    private AccessoriesSupport() {}

    public static Optional<Supplier<AccessoryBridge<ServerPlayer>>> bridge() {
        return Optional.of(AccessoriesBridge::new);
    }
}
