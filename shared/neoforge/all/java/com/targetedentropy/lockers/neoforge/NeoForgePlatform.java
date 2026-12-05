package com.targetedentropy.lockers.neoforge;

import com.targetedentropy.lockers.common.compat.AccessoryBridge;
import com.targetedentropy.lockers.common.config.CommonConfig;
import com.targetedentropy.lockers.mc.Lockers;
import com.targetedentropy.lockers.mc.menu.LockerMenu;
import com.targetedentropy.lockers.mc.platform.Platform;
import com.targetedentropy.lockers.neoforge.compat.curios.CuriosBridge;
import java.util.HashMap;
import java.util.Map;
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
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredRegister;

/** {@link Platform} on NeoForge: deferred registers on the mod bus, FML config and mod list. */
final class NeoForgePlatform implements Platform {

    private final IEventBus modBus;
    private final ModContainer container;
    private final Map<Registry<?>, DeferredRegister<?>> registers = new HashMap<>();

    NeoForgePlatform(IEventBus modBus, ModContainer container) {
        this.modBus = modBus;
        this.container = container;
    }

    @Override
    public String name() {
        return "NeoForge";
    }

    @Override
    public boolean isModLoaded(String modId) {
        return ModList.get().isLoaded(modId);
    }

    @Override
    public CommonConfig loadConfig() {
        return LockersConfig.load(container);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> Supplier<T> register(Registry<? super T> registry, String name, Supplier<T> factory) {
        DeferredRegister<Object> register = (DeferredRegister<Object>) registers.computeIfAbsent(registry, r -> {
            DeferredRegister<Object> created = DeferredRegister.create((Registry<Object>) r, Lockers.MOD_ID);
            created.register(modBus);
            return created;
        });
        return (Supplier<T>) register.register(name, factory);
    }

    @Override
    public <T extends BlockEntity> BlockEntityType<T> blockEntityType(
            BiFunction<BlockPos, BlockState, T> factory, Block block) {
        return NeoForgeCompat.blockEntityType(factory, block);
    }

    @Override
    public MenuType<LockerMenu> lockerMenuType() {
        return IMenuTypeExtension.create((id, inv, buf) -> new LockerMenu(id, inv, buf.readBlockPos()));
    }

    @Override
    public void openLockerMenu(ServerPlayer player, MenuProvider provider, BlockPos pos) {
        player.openMenu(provider, pos);
    }

    @Override
    public CreativeModeTab.Builder creativeTabBuilder() {
        return CreativeModeTab.builder();
    }

    @Override
    public Optional<Supplier<AccessoryBridge<ServerPlayer>>> curiosBridge() {
        return Optional.of(CuriosBridge::new);
    }
}
