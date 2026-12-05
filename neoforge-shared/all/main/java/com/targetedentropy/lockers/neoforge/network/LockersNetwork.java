package com.targetedentropy.lockers.neoforge.network;

import com.targetedentropy.lockers.neoforge.LockersMod;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/**
 * Registers all Lockers payload types on both sides. C2S packets run on the
 * main server thread (via the default handler thread) so the handlers can
 * freely mutate block-entity state.
 */
@EventBusSubscriber(modid = LockersMod.MOD_ID)
public final class LockersNetwork {

    private static final String PROTOCOL_VERSION = "2";

    private LockersNetwork() {}

    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar r = event.registrar(LockersMod.MOD_ID).versioned(PROTOCOL_VERSION);

        r.playToServer(LoadoutActionPacket.TYPE, LoadoutActionPacket.STREAM_CODEC, LockerPayloadHandler::handleLoadoutAction);
        r.playToServer(ChangeAccessPacket.TYPE,  ChangeAccessPacket.STREAM_CODEC,  LockerPayloadHandler::handleChangeAccess);

        r.playToClient(SyncLockerPacket.TYPE,    SyncLockerPacket.STREAM_CODEC,    LockerPayloadHandler::handleSync);
    }
}
