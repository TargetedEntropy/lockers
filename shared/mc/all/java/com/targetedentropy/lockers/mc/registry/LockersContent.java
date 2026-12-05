package com.targetedentropy.lockers.mc.registry;

import com.targetedentropy.lockers.mc.McCompat;
import com.targetedentropy.lockers.mc.block.LockerBlock;
import com.targetedentropy.lockers.mc.block.LockerBlockEntity;
import com.targetedentropy.lockers.mc.menu.LockerMenu;
import com.targetedentropy.lockers.mc.platform.Platform;
import java.util.function.Supplier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.material.MapColor;

/**
 * Every registry entry the mod adds. {@link #register} runs once from
 * {@link com.targetedentropy.lockers.mc.Lockers#init}; each field resolves
 * once its loader has registered it.
 */
public final class LockersContent {

    public static Supplier<LockerBlock> LOCKER;
    public static Supplier<BlockItem> LOCKER_ITEM;
    public static Supplier<BlockEntityType<LockerBlockEntity>> LOCKER_BLOCK_ENTITY;
    public static Supplier<MenuType<LockerMenu>> LOCKER_MENU;
    public static Supplier<CreativeModeTab> TAB;

    private LockersContent() {}

    public static void register(Platform p) {
        LOCKER = p.register(BuiltInRegistries.BLOCK, "locker", () -> new LockerBlock(
                McCompat.blockProperties("locker")
                        .mapColor(MapColor.METAL)
                        .strength(5.0F, 1200.0F)
                        .requiresCorrectToolForDrops()
                        .sound(SoundType.METAL)));
        LOCKER_ITEM = p.register(BuiltInRegistries.ITEM, "locker",
                () -> McCompat.blockItem(LOCKER.get(), "locker"));
        LOCKER_BLOCK_ENTITY = p.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, "locker",
                () -> p.blockEntityType(LockerBlockEntity::new, LOCKER.get()));
        LOCKER_MENU = p.register(BuiltInRegistries.MENU, "locker", p::lockerMenuType);
        TAB = p.register(BuiltInRegistries.CREATIVE_MODE_TAB, "main", () -> p.creativeTabBuilder()
                .title(Component.translatable("itemGroup.lockers.main"))
                .icon(() -> new ItemStack(LOCKER_ITEM.get()))
                .displayItems((params, out) -> out.accept(LOCKER_ITEM.get()))
                .build());
    }
}
