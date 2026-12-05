package com.targetedentropy.lockers.mc.menu;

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
 * Menu for the Locker. Intentionally minimal — the GUI is a stateless
 * control surface: it sends save/load/rename/delete packets rather than
 * carrying real item slots. Slot management happens server-side in the
 * BlockEntity + AccessoryBridge, not here.
 */
public class LockerMenu extends AbstractContainerMenu {

    private final BlockPos pos;
    private final ContainerLevelAccess access;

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
                && resolveBlockEntity().map(be -> be.canAccess(sp)).orElse(false);
    }

    private Optional<LockerBlockEntity> resolveBlockEntity() {
        return access.evaluate((level, p) -> level.getBlockEntity(p) instanceof LockerBlockEntity be
                ? be
                : null);
    }
}
