package com.targetedentropy.lockers.mc.compat;

import com.targetedentropy.lockers.common.compat.AccessoryBridge;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.server.level.ServerPlayer;

/**
 * Built for a loader and MC version with no Accessories release: the bridge
 * selector never offers it. The build picks this tree or
 * {@code with-accessories} from whether {@code accessories_version_*} is set.
 */
public final class AccessoriesSupport {

    private AccessoriesSupport() {}

    public static Optional<Supplier<AccessoryBridge<ServerPlayer>>> bridge() {
        return Optional.empty();
    }
}
