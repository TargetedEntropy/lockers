package com.targetedentropy.lockers.mc.menu;

import com.targetedentropy.lockers.common.model.LockerData;
import com.targetedentropy.lockers.mc.block.LockerBlockEntity;
import com.targetedentropy.lockers.mc.registry.LockersContent;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;

/**
 * A player's open Locker, on both sides; it has no item slots.
 * <ul>
 *   <li>Server: {@code player.containerMenu} being a {@code LockerMenu} is
 *       what says which Locker a payload acts on ({@link #locker()}), and who
 *       is viewing a Locker when it changes.</li>
 *   <li>Client: it holds the latest {@link LockerData} the server synced
 *       ({@link #data()}); the screen listens for changes.</li>
 * </ul>
 */
public class LockerMenu extends AbstractContainerMenu {

    private final BlockPos pos;
    private final ContainerLevelAccess access;
    private Optional<LockerData> data = Optional.empty();
    private Runnable onDataChanged = () -> {};

    public LockerMenu(int containerId, Inventory inv, BlockPos pos) {
        super(LockersContent.LOCKER_MENU.get(), containerId);
        this.pos = pos;
        this.access = ContainerLevelAccess.create(inv.player.level(), pos);
    }

    public BlockPos getPos() {
        return pos;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        // No real slots; shift-click does nothing.
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(access, player, LockersContent.LOCKER.get())
                && player instanceof ServerPlayer sp
                && locker().map(be -> be.canAccess(sp)).orElse(false);
    }

    /** Server: the Locker this menu is open on, if it is still there. */
    public Optional<LockerBlockEntity> locker() {
        return access.evaluate((level, p) -> level.getBlockEntity(p) instanceof LockerBlockEntity be
                ? be
                : null);
    }

    // --- client --------------------------------------------------------------

    /** Client: the Locker's state as last synced; empty until the first sync. */
    public Optional<LockerData> data() {
        return data;
    }

    /** Client: a sync from the server arrived. */
    public void receive(LockerData newData) {
        this.data = Optional.of(newData);
        onDataChanged.run();
    }

    /** Client: run {@code listener} after every {@link #receive}. */
    public void onDataChanged(Runnable listener) {
        this.onDataChanged = listener;
    }
}
