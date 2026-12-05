package com.targetedentropy.lockers.neoforge.network;

import com.targetedentropy.lockers.mc.Lockers;
import com.targetedentropy.lockers.mc.client.ClientPayloadHandler;
import com.targetedentropy.lockers.mc.network.ChangeAccessPacket;
import com.targetedentropy.lockers.mc.network.LoadoutActionPacket;
import com.targetedentropy.lockers.mc.network.LockerPayloadHandler;
import com.targetedentropy.lockers.mc.network.Payloads;
import com.targetedentropy.lockers.mc.network.SyncLockerPacket;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/**
 * Registers the Lockers payload types with NeoForge. Handlers run on the main
 * thread (NeoForge's default), so they can mutate block-entity state.
 */
@EventBusSubscriber(modid = Lockers.MOD_ID)
public final class LockersNetwork {

    private LockersNetwork() {}

    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar r = event.registrar(Lockers.MOD_ID).versioned(Payloads.PROTOCOL_VERSION);

        r.playToServer(LoadoutActionPacket.TYPE, LoadoutActionPacket.STREAM_CODEC, (pkt, ctx) -> {
            if (ctx.player() instanceof ServerPlayer sp) LockerPayloadHandler.handleLoadoutAction(pkt, sp);
        });
        r.playToServer(ChangeAccessPacket.TYPE, ChangeAccessPacket.STREAM_CODEC, (pkt, ctx) -> {
            if (ctx.player() instanceof ServerPlayer sp) LockerPayloadHandler.handleChangeAccess(pkt, sp);
        });
        r.playToClient(SyncLockerPacket.TYPE, SyncLockerPacket.STREAM_CODEC,
                (pkt, ctx) -> ClientPayloadHandler.handleSync(pkt));
    }
}
