package com.targetedentropy.lockers.neoforge.compat.curios;

import com.targetedentropy.lockers.neoforge.compat.IndexedAccessoryBridge;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.inventory.IDynamicStackHandler;

/**
 * Curios slots, compiled unchanged against Curios 9 (MC 1.21.1), 10 (1.21.4)
 * and 15 (26.1.2). Slot ids encode as {@code curios:<type>/<index>}.
 */
public final class CuriosBridge extends IndexedAccessoryBridge {

    public CuriosBridge() {
        super("curios");
    }

    @Override
    protected Map<String, Group> groups(ServerPlayer player) {
        Map<String, Group> out = new LinkedHashMap<>();
        CuriosApi.getCuriosInventory(player).ifPresent(inv ->
                inv.getCurios().forEach((type, handler) -> out.put(type, new Stacks(handler.getStacks()))));
        return out;
    }

    private record Stacks(IDynamicStackHandler handler) implements Group {
        @Override public int size() { return handler.getSlots(); }
        @Override public ItemStack get(int index) { return handler.getStackInSlot(index); }
        @Override public void set(int index, ItemStack stack) { handler.setStackInSlot(index, stack); }
    }
}
