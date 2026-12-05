package com.targetedentropy.lockers.common.compat;

import static org.assertj.core.api.Assertions.assertThat;

import com.targetedentropy.lockers.common.model.ItemBlob;
import com.targetedentropy.lockers.common.model.SlotId;
import org.junit.jupiter.api.Test;

class NoopAccessoryBridgeTest {

    private static final SlotId RING = SlotId.parse("curios:ring/0");
    private final NoopAccessoryBridge<Object> bridge = new NoopAccessoryBridge<>();

    @Test
    void idIsNoop() {
        assertThat(bridge.id()).isEqualTo("noop");
    }

    @Test
    void readsNothing() {
        assertThat(bridge.read(new Object())).isEmpty();
    }

    @Test
    void handsBackEveryStack() {
        ItemBlob stack = new ItemBlob(new byte[] {1});
        assertThat(bridge.put(new Object(), RING, stack)).contains(stack);
    }

    @Test
    void clearIsNoop() {
        bridge.clear(new Object(), RING);
    }
}
