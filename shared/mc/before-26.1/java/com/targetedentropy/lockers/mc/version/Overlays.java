package com.targetedentropy.lockers.mc.version;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/**
 * Action-bar messages.
 */
public final class Overlays {

    private Overlays() {}

    public static void show(ServerPlayer player, Component message) {
        player.displayClientMessage(message, true);
    }
}
