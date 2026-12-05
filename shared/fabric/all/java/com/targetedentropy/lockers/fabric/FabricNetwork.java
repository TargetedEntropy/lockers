package com.targetedentropy.lockers.fabric;

import com.targetedentropy.lockers.mc.network.ChangeAccessPacket;
import com.targetedentropy.lockers.mc.network.LoadoutActionPacket;
import com.targetedentropy.lockers.mc.network.LockerPayloadHandler;
import com.targetedentropy.lockers.mc.network.SyncLockerPacket;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

/** Registers the Lockers payload types with Fabric API. Receivers run on the server thread. */
final class FabricNetwork {

    private FabricNetwork() {}

    static void register() {
        FabricCompat.serverboundPlay().register(LoadoutActionPacket.TYPE, LoadoutActionPacket.STREAM_CODEC);
        FabricCompat.serverboundPlay().register(ChangeAccessPacket.TYPE, ChangeAccessPacket.STREAM_CODEC);
        FabricCompat.clientboundPlay().register(SyncLockerPacket.TYPE, SyncLockerPacket.STREAM_CODEC);

        ServerPlayNetworking.registerGlobalReceiver(LoadoutActionPacket.TYPE,
                (pkt, ctx) -> LockerPayloadHandler.handleLoadoutAction(pkt, ctx.player()));
        ServerPlayNetworking.registerGlobalReceiver(ChangeAccessPacket.TYPE,
                (pkt, ctx) -> LockerPayloadHandler.handleChangeAccess(pkt, ctx.player()));
    }
}
