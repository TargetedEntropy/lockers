package com.targetedentropy.lockers.common.access;

import com.targetedentropy.lockers.common.config.CommonConfig;
import com.targetedentropy.lockers.common.model.LockerData;
import java.util.Objects;
import java.util.UUID;

/** Pure-function access control for Lockers. */
public final class AccessPolicy {

    private AccessPolicy() {}

    /**
     * Whether {@code playerId} may open the Locker and save / load / rename /
     * delete loadouts. {@code TEAM} is reserved and behaves as owner-only.
     */
    public static boolean canAccess(UUID playerId, boolean isOp, LockerData data, CommonConfig cfg) {
        return switch (data.access()) {
            case PUBLIC -> true;
            case OWNER_ONLY, TEAM -> canModifyAccess(playerId, isOp, data, cfg);
        };
    }

    /** Whether a player may change the Locker's access setting: the owner, or an op when ops bypass. */
    public static boolean canModifyAccess(UUID playerId, boolean isOp, LockerData data, CommonConfig cfg) {
        Objects.requireNonNull(playerId, "playerId");
        Objects.requireNonNull(cfg, "cfg");
        return (isOp && cfg.opsBypassOwnership()) || playerId.equals(data.owner());
    }
}
