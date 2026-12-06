package com.targetedentropy.lockers.neoforge.network;

import com.targetedentropy.lockers.mc.Lockers;
import com.targetedentropy.lockers.mc.network.Payloads;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/**
 * Registers {@link Payloads}' payload types with NeoForge. Handlers run on
 * the main thread (NeoForge's default), so they can mutate block-entity state.
 */
@EventBusSubscriber(modid = Lockers.MOD_ID)
public final class LockersNetwork {

    private LockersNetwork() {}

    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(Lockers.MOD_ID).versioned(Payloads.PROTOCOL_VERSION);
        Payloads.SERVERBOUND.forEach(p -> serverbound(registrar, p));
        Payloads.CLIENTBOUND.forEach(p -> clientbound(registrar, p));
    }

    private static <T extends CustomPacketPayload> void serverbound(PayloadRegistrar r, Payloads.Serverbound<T> p) {
        r.playToServer(p.type(), p.codec(), (pkt, ctx) -> {
            if (ctx.player() instanceof ServerPlayer sp) p.handler().accept(pkt, sp);
        });
    }

    private static <T extends CustomPacketPayload> void clientbound(PayloadRegistrar r, Payloads.Clientbound<T> p) {
        r.playToClient(p.type(), p.codec(), (pkt, ctx) -> p.handler().accept(pkt));
    }
}
