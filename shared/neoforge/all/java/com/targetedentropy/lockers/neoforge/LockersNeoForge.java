package com.targetedentropy.lockers.neoforge;

import com.targetedentropy.lockers.mc.Lockers;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;

/** NeoForge entry point: hands {@link Lockers} the NeoForge {@link NeoForgePlatform}. */
@Mod(Lockers.MOD_ID)
public final class LockersNeoForge {

    public LockersNeoForge(IEventBus modBus, ModContainer container) {
        Lockers.init(new NeoForgePlatform(modBus, container));
    }
}
