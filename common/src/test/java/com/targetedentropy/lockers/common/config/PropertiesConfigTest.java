package com.targetedentropy.lockers.common.config;

import static org.assertj.core.api.Assertions.assertThat;

import com.targetedentropy.lockers.common.config.CommonConfig.AccessoryImplPreference;
import com.targetedentropy.lockers.common.model.AccessControl;
import java.io.IOException;
import java.io.StringReader;
import java.util.Properties;
import org.junit.jupiter.api.Test;

class PropertiesConfigTest {

    private static Properties props(String text) throws IOException {
        Properties p = new Properties();
        p.load(new StringReader(text));
        return p;
    }

    @Test
    void emptyFileGivesDefaults() throws IOException {
        PropertiesConfig.Result r = PropertiesConfig.parse(props(""));
        assertThat(r.config()).isEqualTo(CommonConfig.defaults());
        assertThat(r.problems()).isEmpty();
    }

    @Test
    void readsEveryKeyCaseInsensitively() throws IOException {
        PropertiesConfig.Result r = PropertiesConfig.parse(props("""
                default_access = public
                ops_bypass_ownership = FALSE
                preferred_accessory_impl = accessories
                """));
        assertThat(r.config()).isEqualTo(
                new CommonConfig(AccessControl.PUBLIC, false, AccessoryImplPreference.ACCESSORIES));
        assertThat(r.problems()).isEmpty();
    }

    @Test
    void invalidValuesFallBackAndAreReported() throws IOException {
        PropertiesConfig.Result r = PropertiesConfig.parse(props("""
                default_access=team
                ops_bypass_ownership=maybe
                preferred_accessory_impl=trinkets
                """));
        assertThat(r.config()).isEqualTo(CommonConfig.defaults());
        assertThat(r.problems()).hasSize(3)
                .anySatisfy(p -> assertThat(p).startsWith("default_access=team"))
                .anySatisfy(p -> assertThat(p).startsWith("ops_bypass_ownership=maybe"))
                .anySatisfy(p -> assertThat(p).startsWith("preferred_accessory_impl=trinkets"));
    }

    @Test
    void renderedFileParsesBackToTheSameConfig() throws IOException {
        CommonConfig c = new CommonConfig(AccessControl.PUBLIC, false, AccessoryImplPreference.NONE);
        PropertiesConfig.Result r = PropertiesConfig.parse(props(PropertiesConfig.render(c)));
        assertThat(r.config()).isEqualTo(c);
        assertThat(r.problems()).isEmpty();
    }
}
