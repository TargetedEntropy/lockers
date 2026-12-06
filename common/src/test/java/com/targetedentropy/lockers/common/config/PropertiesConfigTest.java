package com.targetedentropy.lockers.common.config;

import static org.assertj.core.api.Assertions.assertThat;

import com.targetedentropy.lockers.common.config.CommonConfig.AccessoryImplPreference;
import com.targetedentropy.lockers.common.model.AccessControl;
import java.io.IOException;
import java.io.StringReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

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

    @Test
    void loadWritesTheDefaultsWhenTheFileIsMissing(@TempDir Path dir) throws IOException {
        Path file = dir.resolve("config").resolve("lockers.properties");
        PropertiesConfig.Result r = PropertiesConfig.load(file);
        assertThat(r.config()).isEqualTo(CommonConfig.defaults());
        assertThat(r.problems()).isEmpty();
        assertThat(Files.readString(file)).isEqualTo(PropertiesConfig.render(CommonConfig.defaults()));
    }

    @Test
    void loadReadsAnExistingFile(@TempDir Path dir) throws IOException {
        Path file = dir.resolve("lockers.properties");
        Files.writeString(file, "default_access=PUBLIC\nops_bypass_ownership=true\npreferred_accessory_impl=maybe\n");
        PropertiesConfig.Result r = PropertiesConfig.load(file);
        assertThat(r.config()).isEqualTo(
                new CommonConfig(AccessControl.PUBLIC, true, CommonConfig.defaults().preferredAccessoryImpl()));
        assertThat(r.problems()).singleElement().asString().contains("preferred_accessory_impl=maybe");
    }

    @Test
    void loadFallsBackWhenTheFileCannotBeRead(@TempDir Path dir) throws IOException {
        Path notAFile = Files.createDirectory(dir.resolve("lockers.properties"));
        PropertiesConfig.Result r = PropertiesConfig.load(notAFile);
        assertThat(r.config()).isEqualTo(CommonConfig.defaults());
        assertThat(r.problems()).singleElement().asString().startsWith("could not read the config");
    }

    @Test
    void loadFallsBackWhenTheDefaultCannotBeWritten(@TempDir Path dir) throws IOException {
        Path blocker = Files.writeString(dir.resolve("config"), "a file where the folder should be");
        PropertiesConfig.Result r = PropertiesConfig.load(blocker.resolve("lockers.properties"));
        assertThat(r.config()).isEqualTo(CommonConfig.defaults());
        assertThat(r.problems()).singleElement().asString().startsWith("could not write the default config");
    }
}
