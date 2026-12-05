package com.targetedentropy.lockers.fabric;

import com.targetedentropy.lockers.common.config.CommonConfig;
import com.targetedentropy.lockers.common.config.PropertiesConfig;
import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** {@code config/lockers.properties}: written with defaults on first start, read once per start. */
final class FabricConfig {

    private static final Logger LOG = LoggerFactory.getLogger(FabricConfig.class);

    private FabricConfig() {}

    static CommonConfig load(Path file) {
        if (Files.notExists(file)) {
            try {
                Files.createDirectories(file.getParent());
                Files.writeString(file, PropertiesConfig.render(CommonConfig.defaults()), StandardCharsets.UTF_8);
            } catch (IOException e) {
                LOG.warn("Could not write default config {}; using defaults", file, e);
            }
            return CommonConfig.defaults();
        }
        Properties props = new Properties();
        try (Reader in = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            props.load(in);
        } catch (IOException e) {
            LOG.warn("Could not read config {}; using defaults", file, e);
            return CommonConfig.defaults();
        }
        PropertiesConfig.Result result = PropertiesConfig.parse(props);
        result.problems().forEach(p -> LOG.warn("{}: {}", file.getFileName(), p));
        return result.config();
    }
}
