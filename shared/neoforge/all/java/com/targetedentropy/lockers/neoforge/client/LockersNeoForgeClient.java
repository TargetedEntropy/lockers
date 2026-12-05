package com.targetedentropy.lockers.neoforge.client;

import com.targetedentropy.lockers.mc.Lockers;
import com.targetedentropy.lockers.mc.client.LockerScreen;
import com.targetedentropy.lockers.mc.registry.LockersContent;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

@EventBusSubscriber(modid = Lockers.MOD_ID, value = Dist.CLIENT)
public final class LockersNeoForgeClient {

    private LockersNeoForgeClient() {}

    @SubscribeEvent
    public static void onRegisterMenuScreens(RegisterMenuScreensEvent event) {
        event.register(LockersContent.LOCKER_MENU.get(), LockerScreen::new);
    }
}
