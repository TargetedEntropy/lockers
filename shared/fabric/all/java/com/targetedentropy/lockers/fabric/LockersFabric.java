package com.targetedentropy.lockers.fabric;

import com.targetedentropy.lockers.mc.Lockers;
import net.fabricmc.api.ModInitializer;

/** Fabric entry point: hands {@link Lockers} the {@link FabricPlatform} and registers payloads. */
public final class LockersFabric implements ModInitializer {

    @Override
    public void onInitialize() {
        Lockers.init(new FabricPlatform());
        FabricNetwork.register();
    }
}
