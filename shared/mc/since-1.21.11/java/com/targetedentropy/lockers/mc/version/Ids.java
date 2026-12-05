package com.targetedentropy.lockers.mc.version;

import com.targetedentropy.lockers.mc.Lockers;
import net.minecraft.resources.Identifier;

/**
 * Namespaced ids. 1.21.11 renamed {@code ResourceLocation} to {@code Identifier}.
 */
public final class Ids {

    private Ids() {}

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(Lockers.MOD_ID, path);
    }
}
