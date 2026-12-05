package com.targetedentropy.lockers.common.access;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.targetedentropy.lockers.common.config.CommonConfig;
import com.targetedentropy.lockers.common.config.CommonConfig.AccessoryImplPreference;
import com.targetedentropy.lockers.common.model.AccessControl;
import com.targetedentropy.lockers.common.model.LockerData;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class AccessPolicyTest {

    private static final UUID OWNER = UUID.randomUUID();
    private static final UUID OTHER = UUID.randomUUID();
    private static final Instant T0 = Instant.parse("2026-04-25T00:00:00Z");
    private static final CommonConfig BYPASS_ON = new CommonConfig(
            AccessControl.OWNER_ONLY, true, AccessoryImplPreference.AUTO);
    private static final CommonConfig BYPASS_OFF = new CommonConfig(
            AccessControl.OWNER_ONLY, false, AccessoryImplPreference.AUTO);

    private static LockerData data(AccessControl access) {
        return LockerData.fresh(OWNER, "alice", T0).withAccess(access);
    }

    @Test
    void ownerOnly() {
        LockerData d = data(AccessControl.OWNER_ONLY);
        assertThat(AccessPolicy.canAccess(OWNER, false, d, BYPASS_ON)).isTrue();
        assertThat(AccessPolicy.canAccess(OTHER, false, d, BYPASS_ON)).isFalse();
        assertThat(AccessPolicy.canAccess(OTHER, true, d, BYPASS_ON)).isTrue();
        assertThat(AccessPolicy.canAccess(OTHER, true, d, BYPASS_OFF)).isFalse();
    }

    @Test
    void publicAllowsEveryone() {
        LockerData d = data(AccessControl.PUBLIC);
        assertThat(AccessPolicy.canAccess(OWNER, false, d, BYPASS_OFF)).isTrue();
        assertThat(AccessPolicy.canAccess(OTHER, false, d, BYPASS_OFF)).isTrue();
    }

    @Test
    void teamBehavesLikeOwnerOnlyForNow() {
        LockerData d = data(AccessControl.TEAM);
        assertThat(AccessPolicy.canAccess(OWNER, false, d, BYPASS_ON)).isTrue();
        assertThat(AccessPolicy.canAccess(OTHER, false, d, BYPASS_ON)).isFalse();
    }

    @Test
    void onlyOwnerOrBypassingOpMayModifyAccess() {
        LockerData d = data(AccessControl.PUBLIC);
        assertThat(AccessPolicy.canModifyAccess(OWNER, false, d, BYPASS_ON)).isTrue();
        assertThat(AccessPolicy.canModifyAccess(OTHER, false, d, BYPASS_ON)).isFalse();
        assertThat(AccessPolicy.canModifyAccess(OTHER, true, d, BYPASS_ON)).isTrue();
        assertThat(AccessPolicy.canModifyAccess(OTHER, true, d, BYPASS_OFF)).isFalse();
    }

    @Test
    void rejectsNullArguments() {
        LockerData d = data(AccessControl.OWNER_ONLY);
        assertThatThrownBy(() -> AccessPolicy.canAccess(null, false, d, BYPASS_ON))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> AccessPolicy.canAccess(OWNER, false, null, BYPASS_ON))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> AccessPolicy.canAccess(OWNER, false, d, null))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> AccessPolicy.canModifyAccess(OWNER, false, null, BYPASS_ON))
                .isInstanceOf(NullPointerException.class);
    }
}
