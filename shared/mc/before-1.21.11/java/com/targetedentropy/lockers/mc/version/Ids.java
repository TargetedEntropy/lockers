package com.targetedentropy.lockers.mc.version;

import com.targetedentropy.lockers.mc.Lockers;
import net.minecraft.resources.ResourceLocation;

/**
 * Namespaced ids. Before 1.21.11 the class is {@code ResourceLocation}.
 */
public final class Ids {

    private Ids() {}

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(Lockers.MOD_ID, path);
    }
}
