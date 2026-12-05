package com.targetedentropy.lockers.mc.version;

import net.minecraft.server.level.ServerPlayer;

/**
 * A player's profile name.
 */
public final class Profiles {

    private Profiles() {}

    public static String name(ServerPlayer player) {
        return player.getGameProfile().getName();
    }
}
