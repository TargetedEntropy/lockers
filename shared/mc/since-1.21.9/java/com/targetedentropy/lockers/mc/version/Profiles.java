package com.targetedentropy.lockers.mc.version;

import net.minecraft.server.level.ServerPlayer;

/**
 * A player's profile name. 1.21.9 (authlib 7) made {@code GameProfile} a record.
 */
public final class Profiles {

    private Profiles() {}

    public static String name(ServerPlayer player) {
        return player.getGameProfile().name();
    }
}
