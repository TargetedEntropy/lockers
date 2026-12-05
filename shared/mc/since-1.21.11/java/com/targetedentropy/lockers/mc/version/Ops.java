package com.targetedentropy.lockers.mc.version;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permissions;

/**
 * Operator check. 1.21.11 replaced numeric permission levels with permission sets.
 */
public final class Ops {

    private Ops() {}

    public static boolean isOp(ServerPlayer player) {
        return player.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER);
    }
}
