package com.targetedentropy.lockers.neoforge;

import java.util.Set;
import java.util.function.BiFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * NeoForge calls that differ by MC version; this copy is for MC 1.21.2 and
 * later, where vanilla removed {@code BlockEntityType.Builder} and NeoForge
 * makes the constructor accessible.
 */
final class NeoForgeCompat {

    private NeoForgeCompat() {}

    static <T extends BlockEntity> BlockEntityType<T> blockEntityType(
            BiFunction<BlockPos, BlockState, T> factory, Block block) {
        return new BlockEntityType<>(factory::apply, Set.of(block));
    }
}
