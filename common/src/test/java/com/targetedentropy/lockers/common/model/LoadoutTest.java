package com.targetedentropy.lockers.common.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;

class LoadoutTest {

    private static final Instant T0 = Instant.parse("2026-04-25T00:00:00Z");

    @Test
    void emptyLoadoutHasNoItems() {
        Loadout lo = Loadout.empty("pvp", T0);
        assertThat(lo.name()).isEqualTo("pvp");
        assertThat(lo.savedAt()).isEqualTo(T0);
        assertThat(lo.equipment()).isEmpty();
        assertThat(lo.accessories()).isEmpty();
    }

    private static ItemBlob b(int v) { return new ItemBlob(new byte[] {(byte) v}); }

    @Test
    void constructorCopiesMaps() {
        EnumMap<EquipmentSlot, ItemBlob> eq = new EnumMap<>(EquipmentSlot.class);
        eq.put(EquipmentSlot.CHEST, b(1));
        LinkedHashMap<SlotId, ItemBlob> acc = new LinkedHashMap<>();
        acc.put(SlotId.parse("curios:ring/0"), b(4));

        Loadout lo = new Loadout("x", T0, eq, acc);
        eq.put(EquipmentSlot.HEAD, b(7));
        acc.put(SlotId.parse("curios:ring/1"), b(9));

        assertThat(lo.equipment()).containsOnlyKeys(EquipmentSlot.CHEST);
        assertThat(lo.accessories()).hasSize(1);
    }

    @Test
    void equalsIsValueBased() {
        Loadout a = new Loadout("a", T0, Map.of(EquipmentSlot.OFFHAND, b(1)), Map.of());
        Loadout same = new Loadout("a", T0, Map.of(EquipmentSlot.OFFHAND, b(1)), Map.of());

        assertThat(a).isEqualTo(same);
        assertThat(a.hashCode()).isEqualTo(same.hashCode());
        assertThat(a).isNotEqualTo(new Loadout("a", T0, Map.of(EquipmentSlot.OFFHAND, b(2)), Map.of()));
        assertThat(a).isNotEqualTo(new Loadout("a", T0, Map.of(EquipmentSlot.HEAD, b(1)), Map.of()));
    }

    @Test
    void withNameReturnsNewLoadoutAndPreservesOthers() {
        Loadout a = new Loadout("orig", T0, Map.of(EquipmentSlot.HEAD, b(1)), Map.of());
        Loadout b = a.withName("renamed");

        assertThat(b.name()).isEqualTo("renamed");
        assertThat(b.savedAt()).isEqualTo(a.savedAt());
        assertThat(b).isEqualTo(a.withName("renamed"));
        assertThat(a.name()).isEqualTo("orig");
    }

    @Test
    void nameExceedingMaxLengthIsRejected() {
        String tooLong = "x".repeat(Loadout.MAX_NAME_LENGTH + 1);
        assertThatThrownBy(() -> Loadout.empty(tooLong, T0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("exceeds");
    }

    @Test
    void nameAtMaxLengthIsAllowed() {
        String atLimit = "x".repeat(Loadout.MAX_NAME_LENGTH);
        Loadout lo = Loadout.empty(atLimit, T0);
        assertThat(lo.name()).hasSize(Loadout.MAX_NAME_LENGTH);
    }

    @Test
    void constructorRejectsNullName() {
        assertThatThrownBy(() -> new Loadout(null, T0, Map.of(), Map.of()))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void constructorRejectsNullSavedAt() {
        assertThatThrownBy(() -> new Loadout("x", null, Map.of(), Map.of()))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void constructorRejectsNullEquipment() {
        assertThatThrownBy(() -> new Loadout("x", T0, null, Map.of()))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void constructorRejectsNullAccessories() {
        assertThatThrownBy(() -> new Loadout("x", T0, Map.of(), null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void constructorRejectsNullEquipmentValue() {
        Map<EquipmentSlot, ItemBlob> bad = new HashMap<>();
        bad.put(EquipmentSlot.HEAD, null);
        assertThatThrownBy(() -> new Loadout("x", T0, bad, Map.of()))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void constructorRejectsNullAccessoryValue() {
        Map<SlotId, ItemBlob> bad = new HashMap<>();
        bad.put(SlotId.parse("curios:ring/0"), null);
        assertThatThrownBy(() -> new Loadout("x", T0, Map.of(), bad))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void sanitizeNameStripsFallsBackAndTruncates() {
        assertThat(Loadout.sanitizeName("  pvp ", "fb")).isEqualTo("pvp");
        assertThat(Loadout.sanitizeName(null, "fb")).isEqualTo("fb");
        assertThat(Loadout.sanitizeName("   ", "fb")).isEqualTo("fb");
        assertThat(Loadout.sanitizeName("x".repeat(40), "fb"))
                .hasSize(Loadout.MAX_NAME_LENGTH);
    }
}
