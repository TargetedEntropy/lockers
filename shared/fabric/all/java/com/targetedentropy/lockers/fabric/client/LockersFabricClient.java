package com.targetedentropy.lockers.fabric.client;

import com.targetedentropy.lockers.mc.client.ClientPayloadHandler;
import com.targetedentropy.lockers.mc.client.LockerScreen;
import com.targetedentropy.lockers.mc.network.SyncLockerPacket;
import com.targetedentropy.lockers.mc.registry.LockersContent;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.screens.MenuScreens;

/** Fabric client entry point: the Locker screen and the sync receiver. */
public final class LockersFabricClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        MenuScreens.register(LockersContent.LOCKER_MENU.get(), LockerScreen::new);
        ClientPlayNetworking.registerGlobalReceiver(SyncLockerPacket.TYPE,
                (pkt, ctx) -> ClientPayloadHandler.handleSync(pkt));
    }
}
