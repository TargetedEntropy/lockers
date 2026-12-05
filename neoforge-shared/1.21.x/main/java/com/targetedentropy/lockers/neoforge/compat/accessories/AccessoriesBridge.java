package com.targetedentropy.lockers.neoforge.compat.accessories;

import com.targetedentropy.lockers.neoforge.compat.IndexedAccessoryBridge;
import io.wispforest.accessories.api.AccessoriesCapability;
import io.wispforest.accessories.api.AccessoriesContainer;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/**
 * Accessories slots, compiled unchanged against Accessories 1.1 (MC 1.21.1)
 * and 1.2 (1.21.4). Not built for 26.1.2, where no Accessories release exists
 * yet. Slot ids encode as {@code accessories:<container>/<index>}.
 */
public final class AccessoriesBridge extends IndexedAccessoryBridge {

    public AccessoriesBridge() {
        super("accessories");
    }

    @Override
    protected Map<String, Group> groups(ServerPlayer player) {
        Map<String, Group> out = new LinkedHashMap<>();
        AccessoriesCapability.getOptionally(player).ifPresent(cap ->
                cap.getContainers().forEach((name, container) -> out.put(name, new Container(container))));
        return out;
    }

    private record Container(AccessoriesContainer container) implements Group {
        @Override public int size() { return container.getAccessories().getContainerSize(); }
        @Override public ItemStack get(int index) { return container.getAccessories().getItem(index); }
        @Override public void set(int index, ItemStack stack) {
            container.getAccessories().setItem(index, stack);
            container.markChanged();
        }
    }
}
