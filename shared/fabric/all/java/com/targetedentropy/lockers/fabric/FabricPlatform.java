package com.targetedentropy.lockers.fabric;

import com.targetedentropy.lockers.common.config.CommonConfig;
import com.targetedentropy.lockers.common.config.PropertiesConfig;
import com.targetedentropy.lockers.mc.Lockers;
import com.targetedentropy.lockers.mc.version.Ids;
import com.targetedentropy.lockers.mc.menu.LockerMenu;
import com.targetedentropy.lockers.mc.platform.Platform;
import java.nio.file.Path;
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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * {@link Platform} on Fabric: registries are written directly during
 * initialization, menus carry their position through Fabric API's extended
 * menu types, and the config is {@code config/lockers.properties}.
 */
final class FabricPlatform implements Platform {

    private static final Logger LOG = LoggerFactory.getLogger(FabricPlatform.class);

    @Override
    public String name() {
        return "Fabric";
    }

    @Override
    public boolean isModLoaded(String modId) {
        return FabricLoader.getInstance().isModLoaded(modId);
    }

    /** {@code config/lockers.properties}: written with the defaults on first start. */
    @Override
    public CommonConfig loadConfig() {
        Path file = FabricLoader.getInstance().getConfigDir().resolve("lockers.properties");
        PropertiesConfig.Result result = PropertiesConfig.load(file);
        result.problems().forEach(problem -> LOG.warn("[{}] {}: {}", Lockers.MOD_ID, file, problem));
        return result.config();
    }

    @Override
    public <T> Supplier<T> register(Registry<? super T> registry, String name, Supplier<T> factory) {
        T value = Registry.register(registry, Ids.id(name), factory.get());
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
}
