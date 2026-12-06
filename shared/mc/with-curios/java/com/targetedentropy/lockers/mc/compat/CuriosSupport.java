package com.targetedentropy.lockers.mc.compat;

import com.targetedentropy.lockers.common.compat.AccessoryBridge;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.server.level.ServerPlayer;

/**
 * Built for a module with Curios (NeoForge). The supplier keeps
 * {@link CuriosBridge} (and the Curios API it links against) unloaded until
 * the selector picks it.
 */
public final class CuriosSupport {

    private CuriosSupport() {}

    public static Optional<Supplier<AccessoryBridge<ServerPlayer>>> bridge() {
        return Optional.of(CuriosBridge::new);
    }
}
