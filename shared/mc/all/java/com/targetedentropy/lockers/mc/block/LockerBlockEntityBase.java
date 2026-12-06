package com.targetedentropy.lockers.mc.block;

import com.targetedentropy.lockers.common.access.AccessPolicy;
import com.targetedentropy.lockers.common.loadout.LoadoutAction;
import com.targetedentropy.lockers.common.loadout.LoadoutOutcome;
import com.targetedentropy.lockers.common.loadout.LoadoutService;
import com.targetedentropy.lockers.common.model.AccessControl;
import com.targetedentropy.lockers.common.model.LockerData;
import com.targetedentropy.lockers.mc.Lockers;
import com.targetedentropy.lockers.mc.version.Ops;
import com.targetedentropy.lockers.mc.version.Overlays;
import com.targetedentropy.lockers.mc.nbt.LockerDataNbt;
import com.targetedentropy.lockers.mc.menu.LockerMenu;
import com.targetedentropy.lockers.mc.network.Payloads;
import com.targetedentropy.lockers.mc.network.SyncLockerPacket;
import com.targetedentropy.lockers.mc.registry.LockersContent;
import java.time.Instant;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;


/**
 * Everything the Locker's block entity does except NBT persistence, whose
 * override signatures differ per MC version. Each version's
 * {@code LockerBlockEntity} extends this and implements
 * {@code saveAdditional}/{@code loadAdditional} via {@link #encodedData()} and
 * {@link #readEncodedData(CompoundTag)}.
 * <p>
 * This class is the single authority on who may do what: every mutation
 * checks {@link AccessPolicy} here, whatever the caller already checked.
 * Loadout rules live in {@link LoadoutService}.
 */
public abstract class LockerBlockEntityBase extends BlockEntity {

    protected static final String TAG_ROOT = "lockerData";

    /** {@code null} only for a Locker that was never claimed, e.g. one made with {@code /setblock}. */
    private LockerData data;

    protected LockerBlockEntityBase(BlockPos pos, BlockState state) {
        super(LockersContent.LOCKER_BLOCK_ENTITY.get(), pos, state);
    }

    public void initOnPlace(ServerPlayer placer) {
        replaceData(LockerData.fresh(placer.getUUID(), placer.getName().getString(), Instant.now())
                .withAccess(Lockers.config().defaultAccess()));
    }

    /** The persisted {@link LockerData}; empty for an unclaimed Locker. */
    public Optional<LockerData> data() {
        return Optional.ofNullable(data);
    }

    /**
     * Replace the state wholesale: used when a Locker is re-placed carrying
     * saved data. Named to avoid colliding with the
     * inherited {@code BlockEntity.setData(AttachmentType, T)}.
     */
    public void replaceData(LockerData newData) {
        this.data = newData;
        setChanged();
    }

    /** Whether {@code player} may open this Locker and use its loadouts. */
    public boolean canAccess(ServerPlayer player) {
        return data != null && AccessPolicy.canAccess(
                player.getUUID(), Ops.isOp(player), data, Lockers.config());
    }

    /**
     * Run a loadout action for {@code sp}. Dropped silently when they may not
     * use this Locker, so a non-user learns nothing about it.
     */
    public void perform(LoadoutAction action, int slot, String rawName, ServerPlayer sp) {
        if (!canAccess(sp)) return;
        LoadoutOutcome outcome = Lockers.loadouts().perform(action, data, slot, rawName, sp);
        outcome.updated().ifPresent(this::commit);
        outcome.feedback().ifPresent(f ->
                Overlays.show(sp, Component.translatable(f.translationKey(), f.args().toArray())));
    }

    /** Owner-only (or op-bypass) access toggle; dropped silently otherwise. */
    public void changeAccess(AccessControl newAccess, ServerPlayer sp) {
        if (data == null || !AccessPolicy.canModifyAccess(
                sp.getUUID(), Ops.isOp(sp), data, Lockers.config())) {
            return;
        }
        commit(data.withAccess(newAccess));
    }

    /** Send the state to {@code sp} if they have this Locker's menu open and may still use it. */
    public void syncTo(ServerPlayer sp) {
        if (data != null
                && sp.containerMenu instanceof LockerMenu menu
                && menu.getPos().equals(worldPosition)
                && canAccess(sp)) {
            Payloads.sendToPlayer(sp, new SyncLockerPacket(menu.containerId, data));
        }
    }

    /** A change is shown to everyone viewing this Locker, not only who made it. */
    private void commit(LockerData newData) {
        replaceData(newData);
        if (level instanceof ServerLevel serverLevel) {
            serverLevel.players().forEach(this::syncTo);
        }
    }

    // --- persistence hooks for the per-version subclass ----------------------

    /** The state as NBT, or empty when there is none to save. */
    protected Optional<CompoundTag> encodedData() {
        return data().map(LockerDataNbt::encode);
    }

    protected void readEncodedData(CompoundTag tag) {
        this.data = LockerDataNbt.decode(tag);
    }
}
