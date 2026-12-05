package com.targetedentropy.lockers.mc.block;

import com.mojang.serialization.MapCodec;
import com.targetedentropy.lockers.mc.registry.LockersContent;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;

/** Locker block for MC 1.21.4 to 26.2: the pick-block override whose signature changed in 1.21.4, and the block codec (gone in 26.3). */
public class LockerBlock extends LockerBlockBase {

    public LockerBlock(Properties props) {
        super(props);
    }

    @Override
    protected MapCodec<LockerBlock> codec() {
        return simpleCodec(LockerBlock::new);
    }

    /** Since 1.21.4 the caller says whether to include data (false for survival pick-block). */
    @Override
    protected ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData) {
        return includeData ? cloneWithData(level, pos, state) : new ItemStack(LockersContent.LOCKER_ITEM.get());
    }
}
