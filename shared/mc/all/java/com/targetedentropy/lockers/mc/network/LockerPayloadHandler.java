package com.targetedentropy.lockers.mc.network;

import com.targetedentropy.lockers.mc.block.LockerBlockEntity;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/**
 * Server-side packet handlers, called by each loader's network glue on the
 * server thread. They only resolve the Locker and dispatch: the block entity
 * enforces who may do what. The client-side handler is
 * {@link com.targetedentropy.lockers.mc.client.ClientPayloadHandler}.
 */
public final class LockerPayloadHandler {

    private LockerPayloadHandler() {}

    public static void handleLoadoutAction(LoadoutActionPacket pkt, ServerPlayer sp) {
        withLocker(pkt.pos(), sp, be -> be.perform(pkt.action(), pkt.slot(), pkt.name(), sp));
    }

    public static void handleChangeAccess(ChangeAccessPacket pkt, ServerPlayer sp) {
        withLocker(pkt.pos(), sp, be -> be.changeAccess(pkt.access(), sp));
    }

    /** Run {@code op} on the Locker at {@code pos}; disconnect the sender on a bogus position. */
    private static void withLocker(BlockPos pos, ServerPlayer sp, Consumer<LockerBlockEntity> op) {
        if (!(sp.level().getBlockEntity(pos) instanceof LockerBlockEntity be)) {
            sp.connection.disconnect(Component.literal("Locker block entity missing at " + pos));
            return;
        }
        op.accept(be);
    }
}
