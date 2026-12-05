package com.targetedentropy.lockers.neoforge.network;

import com.targetedentropy.lockers.neoforge.block.LockerBlockEntity;
import com.targetedentropy.lockers.neoforge.client.LockerScreen;
import java.util.function.BiConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Packet handlers. The C2S handlers only resolve the Locker and dispatch:
 * the block entity enforces who may do what.
 */
public final class LockerPayloadHandler {

    private LockerPayloadHandler() {}

    public static void handleLoadoutAction(LoadoutActionPacket pkt, IPayloadContext ctx) {
        withLocker(pkt.pos(), ctx, (be, sp) -> be.perform(pkt.action(), pkt.slot(), pkt.name(), sp));
    }

    public static void handleChangeAccess(ChangeAccessPacket pkt, IPayloadContext ctx) {
        withLocker(pkt.pos(), ctx, (be, sp) -> be.changeAccess(pkt.access(), sp));
    }

    /** Client-side: hand the latest LockerData to the open screen (if any). */
    public static void handleSync(SyncLockerPacket pkt, IPayloadContext ctx) {
        if (Minecraft.getInstance().screen instanceof LockerScreen screen) {
            screen.onSync(pkt);
        }
    }

    /** Resolve the sender and the locker at {@code pos}; disconnect on a bogus position. */
    private static void withLocker(BlockPos pos, IPayloadContext ctx,
                                   BiConsumer<LockerBlockEntity, ServerPlayer> op) {
        if (!(ctx.player() instanceof ServerPlayer sp)) return;
        if (!(sp.level().getBlockEntity(pos) instanceof LockerBlockEntity be)) {
            ctx.disconnect(Component.literal("Locker block entity missing at " + pos));
            return;
        }
        op.accept(be, sp);
    }
}
