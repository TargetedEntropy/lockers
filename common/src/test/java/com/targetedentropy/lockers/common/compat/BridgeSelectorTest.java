package com.targetedentropy.lockers.common.compat;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.targetedentropy.lockers.common.compat.BridgeSelector.Kind;
import com.targetedentropy.lockers.common.compat.BridgeSelector.Selection;
import com.targetedentropy.lockers.common.config.CommonConfig.AccessoryImplPreference;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class BridgeSelectorTest {

    private static Selection choose(boolean curios, boolean accessories, AccessoryImplPreference pref) {
        return BridgeSelector.choose(curios, accessories, pref);
    }

    private static Selection met(Kind kind) { return new Selection(kind, Optional.empty()); }

    private static Selection unmet(Kind kind, Kind wanted) { return new Selection(kind, Optional.of(wanted)); }

    @Test
    void autoPrefersCuriosThenAccessoriesThenNoop() {
        assertThat(choose(true, true, AccessoryImplPreference.AUTO)).isEqualTo(met(Kind.CURIOS));
        assertThat(choose(true, false, AccessoryImplPreference.AUTO)).isEqualTo(met(Kind.CURIOS));
        assertThat(choose(false, true, AccessoryImplPreference.AUTO)).isEqualTo(met(Kind.ACCESSORIES));
        assertThat(choose(false, false, AccessoryImplPreference.AUTO)).isEqualTo(met(Kind.NOOP));
    }

    @Test
    void nonePreferenceAlwaysYieldsNoop() {
        assertThat(choose(true, true, AccessoryImplPreference.NONE)).isEqualTo(met(Kind.NOOP));
        assertThat(choose(false, false, AccessoryImplPreference.NONE)).isEqualTo(met(Kind.NOOP));
    }

    @Test
    void curiosPreference() {
        assertThat(choose(true, true, AccessoryImplPreference.CURIOS)).isEqualTo(met(Kind.CURIOS));
        assertThat(choose(false, true, AccessoryImplPreference.CURIOS))
                .isEqualTo(unmet(Kind.ACCESSORIES, Kind.CURIOS));
        assertThat(choose(false, false, AccessoryImplPreference.CURIOS))
                .isEqualTo(unmet(Kind.NOOP, Kind.CURIOS));
    }

    @Test
    void accessoriesPreference() {
        assertThat(choose(true, true, AccessoryImplPreference.ACCESSORIES)).isEqualTo(met(Kind.ACCESSORIES));
        assertThat(choose(true, false, AccessoryImplPreference.ACCESSORIES))
                .isEqualTo(unmet(Kind.CURIOS, Kind.ACCESSORIES));
        assertThat(choose(false, false, AccessoryImplPreference.ACCESSORIES))
                .isEqualTo(unmet(Kind.NOOP, Kind.ACCESSORIES));
    }

    @Test
    void rejectsNulls() {
        assertThatThrownBy(() -> choose(true, true, null)).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new Selection(null, Optional.empty())).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new Selection(Kind.NOOP, null)).isInstanceOf(NullPointerException.class);
    }
}
