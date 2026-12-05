package com.targetedentropy.lockers.fabric;

import com.targetedentropy.lockers.mc.menu.LockerMenu;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerFactory;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerType;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTab;

/**
 * Fabric API calls whose names changed when Fabric API moved to Mojang's
 * names in MC 26.1; this copy is for MC before 26.1.
 */
final class FabricCompat {

    private FabricCompat() {}

    static MenuType<LockerMenu> lockerMenuType() {
        return new ExtendedScreenHandlerType<>(LockerMenu::new, BlockPos.STREAM_CODEC);
    }

    static void openMenu(ServerPlayer player, MenuProvider provider, BlockPos pos) {
        player.openMenu(new ExtendedScreenHandlerFactory<BlockPos>() {
            @Override public BlockPos getScreenOpeningData(ServerPlayer p) { return pos; }
            @Override public Component getDisplayName() { return provider.getDisplayName(); }
            @Override public AbstractContainerMenu createMenu(int id, Inventory inv, Player p) {
                return provider.createMenu(id, inv, p);
            }
        });
    }

    static CreativeModeTab.Builder creativeTabBuilder() {
        return FabricItemGroup.builder();
    }

    static PayloadTypeRegistry<RegistryFriendlyByteBuf> serverboundPlay() {
        return PayloadTypeRegistry.playC2S();
    }

    static PayloadTypeRegistry<RegistryFriendlyByteBuf> clientboundPlay() {
        return PayloadTypeRegistry.playS2C();
    }
}
