package com.targetedentropy.lockers.fabric;

import com.targetedentropy.lockers.common.compat.AccessoryBridge;
import com.targetedentropy.lockers.common.config.CommonConfig;
import com.targetedentropy.lockers.mc.McCompat;
import com.targetedentropy.lockers.mc.menu.LockerMenu;
import com.targetedentropy.lockers.mc.platform.Platform;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.fabricmc.loader.api.FabricLoader;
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
 * {@link Platform} on Fabric: registries are written directly during
 * initialization, menus carry their position through Fabric API's extended
 * menu types, and the config is {@code config/lockers.properties}.
 */
final class FabricPlatform implements Platform {

    @Override
    public String name() {
        return "Fabric";
    }

    @Override
    public boolean isModLoaded(String modId) {
        return FabricLoader.getInstance().isModLoaded(modId);
    }

    @Override
    public CommonConfig loadConfig() {
        return FabricConfig.load(FabricLoader.getInstance().getConfigDir().resolve("lockers.properties"));
    }

    @Override
    public <T> Supplier<T> register(Registry<? super T> registry, String name, Supplier<T> factory) {
        T value = Registry.register(registry, McCompat.id(name), factory.get());
        return () -> value;
    }

    @Override
    public <T extends BlockEntity> BlockEntityType<T> blockEntityType(
            BiFunction<BlockPos, BlockState, T> factory, Block block) {
        return FabricBlockEntityTypeBuilder.<T>create(factory::apply, block).build();
    }

    @Override
    public MenuType<LockerMenu> lockerMenuType() {
        return FabricCompat.lockerMenuType();
    }

    @Override
    public void openLockerMenu(ServerPlayer player, MenuProvider provider, BlockPos pos) {
        FabricCompat.openMenu(player, provider, pos);
    }

    @Override
    public CreativeModeTab.Builder creativeTabBuilder() {
        return FabricCompat.creativeTabBuilder();
    }

    /** Curios is NeoForge-only. */
    @Override
    public Optional<Supplier<AccessoryBridge<ServerPlayer>>> curiosBridge() {
        return Optional.empty();
    }
}
