package com.targetedentropy.lockers.mc.client;

import com.targetedentropy.lockers.mc.menu.LockerMenu;
import com.targetedentropy.lockers.mc.network.SyncLockerPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client side of the Lockers payloads. Only loaded on the client. */
public final class ClientPayloadHandler {

    private ClientPayloadHandler() {}

    /** Hand the Locker's latest state to its open menu; the screen follows the menu. */
    public static void handleSync(SyncLockerPacket pkt) {
        var player = Minecraft.getInstance().player;
        if (player != null
                && player.containerMenu instanceof LockerMenu menu
                && menu.containerId == pkt.containerId()) {
            menu.receive(pkt.data());
        }
    }

    public static void sendToServer(CustomPacketPayload payload) {
        var connection = Minecraft.getInstance().getConnection();
        if (connection != null) connection.send(new ServerboundCustomPayloadPacket(payload));
    }
}
