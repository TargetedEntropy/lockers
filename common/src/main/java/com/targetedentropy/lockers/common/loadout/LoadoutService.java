package com.targetedentropy.lockers.common.loadout;

import com.targetedentropy.lockers.common.model.EquipmentSlot;
import com.targetedentropy.lockers.common.model.ItemBlob;
import com.targetedentropy.lockers.common.model.Loadout;
import com.targetedentropy.lockers.common.model.LockerData;
import com.targetedentropy.lockers.common.model.SlotId;
import java.time.Instant;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * The loadout rules of a Locker, independent of Minecraft version.
 * <ul>
 *   <li><b>Save moves gear in.</b> Armor, offhand and accessories are copied
 *       into the slot and then cleared off the player. Saving with nothing
 *       equipped is rejected. Saving over a populated slot first returns that
 *       slot's items to the player.</li>
 *   <li><b>Load moves gear out, merging.</b> Only slots named in the loadout
 *       are touched. Whatever the player wore there, and any saved item whose
 *       slot this player no longer has, goes to their inventory. The locker
 *       slot is emptied afterwards. No item is ever silently dropped.</li>
 *   <li><b>Rename and delete</b> only edit locker state.</li>
 * </ul>
 * Slot indices arrive from client packets, so an out-of-range index is
 * treated as "nothing to do" rather than an error.
 * <p>
 * Every method is pure with respect to {@link LockerData}: it returns the new
 * state in a {@link LoadoutOutcome} and the caller persists it.
 *
 * @param <P> the platform player type
 */
public final class LoadoutService<P> {

    private final SlotStore<P, EquipmentSlot> equipment;
    private final SlotStore<P, SlotId> accessories;
    private final PlayerInventory<P> inventory;
    private final Supplier<Instant> clock;

    public LoadoutService(SlotStore<P, EquipmentSlot> equipment, SlotStore<P, SlotId> accessories,
                          PlayerInventory<P> inventory, Supplier<Instant> clock) {
        this.equipment = Objects.requireNonNull(equipment, "equipment");
        this.accessories = Objects.requireNonNull(accessories, "accessories");
        this.inventory = Objects.requireNonNull(inventory, "inventory");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    /** Dispatch {@code action}; {@code rawName} is only read by SAVE and RENAME. */
    public LoadoutOutcome perform(LoadoutAction action, LockerData data, int slot, String rawName, P player) {
        return switch (action) {
            case SAVE -> save(data, slot, rawName, player);
            case LOAD -> load(data, slot, player);
            case RENAME -> rename(data, slot, rawName);
            case DELETE -> delete(data, slot);
        };
    }

    public LoadoutOutcome save(LockerData data, int slot, String rawName, P player) {
        if (!LockerData.isValidSlot(slot)) return LoadoutOutcome.NONE;

        Map<EquipmentSlot, ItemBlob> worn = equipment.read(player);
        Map<SlotId, ItemBlob> wornAccessories = accessories.read(player);
        if (worn.isEmpty() && wornAccessories.isEmpty()) {
            return LoadoutOutcome.message(LoadoutOutcome.NOTHING_TO_SAVE);
        }

        data.slot(slot).ifPresent(previous -> giveBack(player, previous));

        String name = Loadout.sanitizeName(rawName, "Loadout " + (slot + 1));
        Loadout saved = new Loadout(name, clock.get(), worn, wornAccessories);
        worn.keySet().forEach(s -> equipment.clear(player, s));
        wornAccessories.keySet().forEach(s -> accessories.clear(player, s));
        return LoadoutOutcome.updated(data.withSlot(slot, saved), LoadoutOutcome.SAVED, name);
    }

    public LoadoutOutcome load(LockerData data, int slot, P player) {
        Optional<Loadout> stored = slotOf(data, slot);
        if (stored.isEmpty()) return LoadoutOutcome.NONE;
        Loadout loadout = stored.get();

        equipInto(equipment, player, loadout.equipment());
        equipInto(accessories, player, loadout.accessories());
        return LoadoutOutcome.updated(data.clearSlot(slot), LoadoutOutcome.LOADED, loadout.name());
    }

    public LoadoutOutcome rename(LockerData data, int slot, String rawName) {
        return slotOf(data, slot)
                .map(l -> LoadoutOutcome.updated(
                        data.withSlot(slot, l.withName(Loadout.sanitizeName(rawName, l.name())))))
                .orElse(LoadoutOutcome.NONE);
    }

    public LoadoutOutcome delete(LockerData data, int slot) {
        return slotOf(data, slot)
                .map(l -> LoadoutOutcome.updated(data.clearSlot(slot)))
                .orElse(LoadoutOutcome.NONE);
    }

    private static Optional<Loadout> slotOf(LockerData data, int slot) {
        return LockerData.isValidSlot(slot) ? data.slot(slot) : Optional.empty();
    }

    /** Equip every stack; whatever comes back (displaced, or no such slot) goes to the inventory. */
    private <K> void equipInto(SlotStore<P, K> store, P player, Map<K, ItemBlob> stacks) {
        stacks.forEach((slot, stack) ->
                store.put(player, slot, stack).ifPresent(left -> inventory.give(player, left)));
    }

    private void giveBack(P player, Loadout loadout) {
        loadout.equipment().values().forEach(stack -> inventory.give(player, stack));
        loadout.accessories().values().forEach(stack -> inventory.give(player, stack));
    }
}
