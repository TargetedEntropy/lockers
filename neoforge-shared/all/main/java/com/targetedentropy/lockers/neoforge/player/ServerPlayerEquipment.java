package com.targetedentropy.lockers.neoforge.player;

import com.targetedentropy.lockers.common.loadout.SlotStore;
import com.targetedentropy.lockers.common.model.EquipmentSlot;
import com.targetedentropy.lockers.common.model.ItemBlob;
import com.targetedentropy.lockers.neoforge.nbt.ItemStackSerializer;
import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.HolderLookup;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * A {@link ServerPlayer}'s armor and offhand as a {@link SlotStore}, plus
 * {@link #give}, the player's main inventory as a
 * {@link com.targetedentropy.lockers.common.loadout.PlayerInventory}.
 */
public final class ServerPlayerEquipment implements SlotStore<ServerPlayer, EquipmentSlot> {

    public static final ServerPlayerEquipment INSTANCE = new ServerPlayerEquipment();
    private static final Logger LOG = LoggerFactory.getLogger(ServerPlayerEquipment.class);

    private ServerPlayerEquipment() {}

    @Override
    public Map<EquipmentSlot, ItemBlob> read(ServerPlayer player) {
        Map<EquipmentSlot, ItemBlob> out = new EnumMap<>(EquipmentSlot.class);
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            ItemStackSerializer.encode(player.getItemBySlot(toMc(slot)), registries(player))
                    .ifPresent(blob -> out.put(slot, blob));
        }
        return out;
    }

    @Override
    public Optional<ItemBlob> put(ServerPlayer player, EquipmentSlot slot, ItemBlob stack) {
        Optional<ItemStack> decoded = ItemStackSerializer.decode(stack, registries(player));
        if (decoded.isEmpty()) return Optional.of(stack);
        net.minecraft.world.entity.EquipmentSlot mcSlot = toMc(slot);
        ItemStack displaced = player.getItemBySlot(mcSlot);
        player.setItemSlot(mcSlot, decoded.get());
        return ItemStackSerializer.encode(displaced, registries(player));
    }

    @Override
    public void clear(ServerPlayer player, EquipmentSlot slot) {
        player.setItemSlot(toMc(slot), ItemStack.EMPTY);
    }

    /**
     * Put {@code stack} in the player's main inventory, or drop it at their
     * feet if the inventory is full. A stack that no longer parses (its mod
     * was removed) cannot be materialised; it is logged so an admin can see
     * what was lost.
     */
    public static void give(ServerPlayer player, ItemBlob stack) {
        ItemStackSerializer.decode(stack, registries(player)).ifPresentOrElse(
                item -> {
                    if (item.isEmpty()) return;
                    if (!player.getInventory().add(item)) player.drop(item, false);
                },
                () -> LOG.warn("Could not restore an item ({} bytes) for {}: it no longer parses,"
                        + " most likely because its mod was removed", stack.length(),
                        player.getName().getString()));
    }

    private static HolderLookup.Provider registries(ServerPlayer player) {
        return player.level().registryAccess();
    }

    private static net.minecraft.world.entity.EquipmentSlot toMc(EquipmentSlot slot) {
        return switch (slot) {
            case HEAD    -> net.minecraft.world.entity.EquipmentSlot.HEAD;
            case CHEST   -> net.minecraft.world.entity.EquipmentSlot.CHEST;
            case LEGS    -> net.minecraft.world.entity.EquipmentSlot.LEGS;
            case FEET    -> net.minecraft.world.entity.EquipmentSlot.FEET;
            case OFFHAND -> net.minecraft.world.entity.EquipmentSlot.OFFHAND;
        };
    }
}
