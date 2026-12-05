package com.targetedentropy.lockers.mc.version;

import net.minecraft.server.level.ServerPlayer;

/**
 * Operator check: vanilla permission level 2 (gamemaster commands).
 */
public final class Ops {

    private Ops() {}

    public static boolean isOp(ServerPlayer player) {
        return player.hasPermissions(2);
    }
}
