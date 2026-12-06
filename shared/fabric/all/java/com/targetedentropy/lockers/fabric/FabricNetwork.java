package com.targetedentropy.lockers.fabric;

import com.targetedentropy.lockers.mc.network.Payloads;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Registers {@link Payloads}' payload types with Fabric API, and the server's
 * receivers (the client's are in {@code LockersFabricClient}). Receivers run
 * on the server thread.
 */
final class FabricNetwork {

    private FabricNetwork() {}

    static void register() {
        Payloads.SERVERBOUND.forEach(FabricNetwork::serverbound);
        Payloads.CLIENTBOUND.forEach(FabricNetwork::clientbound);
    }

    private static <T extends CustomPacketPayload> void clientbound(Payloads.Clientbound<T> p) {
        FabricCompat.clientboundPlay().register(p.type(), p.codec());
    }

    private static <T extends CustomPacketPayload> void serverbound(Payloads.Serverbound<T> p) {
        FabricCompat.serverboundPlay().register(p.type(), p.codec());
        ServerPlayNetworking.registerGlobalReceiver(p.type(), (pkt, ctx) -> p.handler().accept(pkt, ctx.player()));
    }
}
