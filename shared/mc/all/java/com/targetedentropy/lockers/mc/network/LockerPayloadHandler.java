package com.targetedentropy.lockers.mc.network;

import com.targetedentropy.lockers.mc.block.LockerBlockEntity;
import com.targetedentropy.lockers.mc.menu.LockerMenu;
import java.util.function.Consumer;
import net.minecraft.server.level.ServerPlayer;

/**
 * Server-side payload handlers, on the server thread. The Locker is the one
 * whose menu the sender has open: a payload for any other menu (one closed
 * since, or a forged id) is ignored, and so is one from a player the menu no
 * longer allows (moved away, lost access). The block entity then enforces
 * who may do what. The client side is
 * {@link com.targetedentropy.lockers.mc.client.ClientPayloadHandler}.
 */
public final class LockerPayloadHandler {

    private LockerPayloadHandler() {}

    public static void handleLoadoutAction(LoadoutActionPacket pkt, ServerPlayer sp) {
        withOpenLocker(pkt.containerId(), sp, be -> be.perform(pkt.action(), pkt.slot(), pkt.name(), sp));
    }

    public static void handleChangeAccess(ChangeAccessPacket pkt, ServerPlayer sp) {
        withOpenLocker(pkt.containerId(), sp, be -> be.changeAccess(pkt.access(), sp));
    }

    private static void withOpenLocker(int containerId, ServerPlayer sp, Consumer<LockerBlockEntity> op) {
        if (sp.containerMenu instanceof LockerMenu menu
                && menu.containerId == containerId
                && menu.stillValid(sp)) {
            menu.locker().ifPresent(op);
        }
    }
}
