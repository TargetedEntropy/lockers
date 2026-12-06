package com.targetedentropy.lockers.mc.compat;

import com.targetedentropy.lockers.common.compat.AccessoryBridge;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.server.level.ServerPlayer;

/**
 * Built for a module without Curios (Fabric: Curios is NeoForge-only), so the
 * bridge selector never offers it. The build picks this tree or
 * {@code with-curios} from the module's features.
 */
public final class CuriosSupport {

    private CuriosSupport() {}

    public static Optional<Supplier<AccessoryBridge<ServerPlayer>>> bridge() {
        return Optional.empty();
    }
}
