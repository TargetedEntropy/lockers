package com.targetedentropy.lockers.fabric.client;

import com.targetedentropy.lockers.mc.client.LockerScreen;
import com.targetedentropy.lockers.mc.network.Payloads;
import com.targetedentropy.lockers.mc.registry.LockersContent;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Fabric client entry point: the Locker screen and the client's payload receivers. */
public final class LockersFabricClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        MenuScreens.register(LockersContent.LOCKER_MENU.get(), LockerScreen::new);
        Payloads.CLIENTBOUND.forEach(LockersFabricClient::receive);
    }

    private static <T extends CustomPacketPayload> void receive(Payloads.Clientbound<T> p) {
        ClientPlayNetworking.registerGlobalReceiver(p.type(), (pkt, ctx) -> p.handler().accept(pkt));
    }
}
