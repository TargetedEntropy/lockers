package com.targetedentropy.lockers.common.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class ItemBlobTest {

    @Test
    void valueEqualityOverBytes() {
        ItemBlob a = new ItemBlob(new byte[] {1, 2});
        assertThat(a).isEqualTo(new ItemBlob(new byte[] {1, 2}));
        assertThat(a.hashCode()).isEqualTo(new ItemBlob(new byte[] {1, 2}).hashCode());
        assertThat(a).isNotEqualTo(new ItemBlob(new byte[] {1, 3}));
        assertThat(a).isNotEqualTo("not a blob");
    }

    @Test
    void copiesInAndOut() {
        byte[] src = {1, 2};
        ItemBlob a = new ItemBlob(src);
        src[0] = 9;
        a.bytes()[1] = 9;
        assertThat(a.bytes()).containsExactly(1, 2);
        assertThat(a.length()).isEqualTo(2);
    }

    @Test
    void toStringShowsLengthOnly() {
        assertThat(new ItemBlob(new byte[3])).hasToString("ItemBlob[length=3]");
    }

    @Test
    void rejectsNull() {
        assertThatThrownBy(() -> new ItemBlob(null)).isInstanceOf(NullPointerException.class);
    }
}
