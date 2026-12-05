package com.targetedentropy.lockers.mc.client;

import com.targetedentropy.lockers.mc.network.SyncLockerPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client side of the Lockers payloads. Only loaded on the client. */
public final class ClientPayloadHandler {

    private ClientPayloadHandler() {}

    /** Hand the latest LockerData to the open screen, if it is a Locker's. */
    public static void handleSync(SyncLockerPacket pkt) {
        if (Minecraft.getInstance().screen instanceof LockerScreen screen) {
            screen.onSync(pkt);
        }
    }

    public static void sendToServer(CustomPacketPayload payload) {
        var connection = Minecraft.getInstance().getConnection();
        if (connection != null) connection.send(new ServerboundCustomPayloadPacket(payload));
    }
}
