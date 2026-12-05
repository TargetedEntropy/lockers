package com.targetedentropy.lockers.neoforge.compat;

import com.targetedentropy.lockers.common.compat.AccessoryBridge;
import com.targetedentropy.lockers.common.model.ItemBlob;
import com.targetedentropy.lockers.common.model.SlotId;
import com.targetedentropy.lockers.neoforge.nbt.ItemStackSerializer;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.HolderLookup;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/**
 * An {@link AccessoryBridge} for an accessory mod whose slots come in named
 * groups of indexed stacks: a Curios slot type, an Accessories container.
 * Slot ids encode as {@code <namespace>:<group>/<index>}. Subclasses only
 * adapt the mod's inventory to {@link Group}s.
 */
public abstract class IndexedAccessoryBridge implements AccessoryBridge<ServerPlayer> {

    /** One named group of accessory slots. */
    protected interface Group {
        int size();
        ItemStack get(int index);
        void set(int index, ItemStack stack);
    }

    private final String namespace;

    protected IndexedAccessoryBridge(String namespace) {
        this.namespace = namespace;
    }

    /** The player's slot groups by name; empty when the mod has no inventory for this player. */
    protected abstract Map<String, Group> groups(ServerPlayer player);

    @Override
    public String id() {
        return namespace;
    }

    @Override
    public Map<SlotId, ItemBlob> read(ServerPlayer player) {
        HolderLookup.Provider regs = registries(player);
        Map<SlotId, ItemBlob> out = new LinkedHashMap<>();
        groups(player).forEach((name, group) -> {
            for (int i = 0; i < group.size(); i++) {
                SlotId id = SlotId.indexed(namespace, name, i);
                ItemStackSerializer.encode(group.get(i), regs).ifPresent(blob -> out.put(id, blob));
            }
        });
        return out;
    }

    @Override
    public Optional<ItemBlob> put(ServerPlayer player, SlotId slot, ItemBlob stack) {
        Optional<Located> at = locate(player, slot);
        Optional<ItemStack> decoded = ItemStackSerializer.decode(stack, registries(player));
        if (at.isEmpty() || decoded.isEmpty()) return Optional.of(stack);
        ItemStack displaced = at.get().group().get(at.get().index());
        at.get().group().set(at.get().index(), decoded.get());
        return ItemStackSerializer.encode(displaced, registries(player));
    }

    @Override
    public void clear(ServerPlayer player, SlotId slot) {
        locate(player, slot).ifPresent(at -> at.group().set(at.index(), ItemStack.EMPTY));
    }

    private record Located(Group group, int index) {}

    /** The group and index {@code slot} names on this player, if it is one of ours and exists. */
    private Optional<Located> locate(ServerPlayer player, SlotId slot) {
        if (!namespace.equals(slot.namespace())) return Optional.empty();
        return slot.parseIndexed().flatMap(p -> {
            Group group = groups(player).get(p.group());
            return group != null && p.index() >= 0 && p.index() < group.size()
                    ? Optional.of(new Located(group, p.index()))
                    : Optional.empty();
        });
    }

    private static HolderLookup.Provider registries(ServerPlayer player) {
        return player.level().registryAccess();
    }
}
