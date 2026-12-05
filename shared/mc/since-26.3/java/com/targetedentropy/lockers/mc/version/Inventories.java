package com.targetedentropy.lockers.mc.version;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Prediction;
import net.minecraft.world.item.ItemStack;

/**
 * Putting a stack in a player's inventory. 26.3 added the client-prediction argument.
 */
public final class Inventories {

    private Inventories() {}

    /** Into the main inventory, or dropped at the player's feet if it does not fit. */
    public static void giveOrDrop(ServerPlayer player, ItemStack stack) {
        player.getInventory().placeItemBackInInventory(stack, Prediction.SERVER_ONLY);
    }
}
