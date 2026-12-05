package com.targetedentropy.lockers.mc.block;

import com.targetedentropy.lockers.mc.registry.LockersContent;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;

/** Locker block for MC 26.3 and later, which dropped block codecs. */
public class LockerBlock extends LockerBlockBase {

    public LockerBlock(Properties props) {
        super(props);
    }

    /** Since 1.21.4 the caller says whether to include data (false for survival pick-block). */
    @Override
    protected ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData) {
        return includeData ? cloneWithData(level, pos, state) : new ItemStack(LockersContent.LOCKER_ITEM.get());
    }
}
