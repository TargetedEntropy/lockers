package com.targetedentropy.lockers.mc.platform;

import com.targetedentropy.lockers.common.compat.AccessoryBridge;
import com.targetedentropy.lockers.common.config.CommonConfig;
import com.targetedentropy.lockers.mc.menu.LockerMenu;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Everything the loader-neutral code needs from the mod loader. NeoForge and
 * Fabric each implement it once (under {@code shared/neoforge} and
 * {@code shared/fabric}) and pass it to {@link com.targetedentropy.lockers.mc.Lockers#init}.
 * Anything vanilla can do itself (sending a payload, a block's behaviour) is
 * not here.
 */
public interface Platform {

    /** Loader name for logs. */
    String name();

    boolean isModLoaded(String modId);

    /** The config, read once at startup. */
    CommonConfig loadConfig();

    /**
     * Register {@code factory}'s value as {@code lockers:<name>} in
     * {@code registry}, at the time the loader allows; the supplier resolves
     * once it is registered.
     */
    <T> Supplier<T> register(Registry<? super T> registry, String name, Supplier<T> factory);

    /**
     * A block entity type for {@code block}. Vanilla's own constructor is not
     * public since 1.21.2; each loader has its way around that.
     */
    <T extends BlockEntity> BlockEntityType<T> blockEntityType(BiFunction<BlockPos, BlockState, T> factory, Block block);

    /** A menu type whose client side is opened with the Locker's position. */
    MenuType<LockerMenu> lockerMenuType();

    /** Open {@code provider}'s menu, sending {@code pos} to the client's menu factory. */
    void openLockerMenu(ServerPlayer player, MenuProvider provider, BlockPos pos);

    CreativeModeTab.Builder creativeTabBuilder();

    /** The Curios bridge, if this loader has Curios and it is installed. */
    Optional<Supplier<AccessoryBridge<ServerPlayer>>> curiosBridge();
}
