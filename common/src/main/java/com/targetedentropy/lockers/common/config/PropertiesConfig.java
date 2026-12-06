package com.targetedentropy.lockers.common.config;

import com.targetedentropy.lockers.common.config.CommonConfig.AccessoryImplPreference;
import com.targetedentropy.lockers.common.model.AccessControl;
import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Properties;
import java.util.function.Function;

/**
 * {@link CommonConfig} as a {@code .properties} file, for loaders without a
 * config system of their own (Fabric). The keys match NeoForge's
 * {@code lockers-startup.toml}. A missing or invalid value falls back to its
 * default and is reported in {@link Result#problems()}.
 */
public final class PropertiesConfig {

    public static final String DEFAULT_ACCESS = "default_access";
    public static final String OPS_BYPASS_OWNERSHIP = "ops_bypass_ownership";
    public static final String PREFERRED_ACCESSORY_IMPL = "preferred_accessory_impl";

    private PropertiesConfig() {}

    /** The parsed config and any values that had to fall back to their default. */
    public record Result(CommonConfig config, List<String> problems) {
        public Result {
            problems = List.copyOf(problems);
        }
    }

    /**
     * Read {@code file}. A file that doesn't exist yet is written with the
     * defaults, as a template to edit; a file that can't be written or read
     * gives the defaults, with the reason in the problems.
     */
    public static Result load(Path file) {
        if (!Files.exists(file)) {
            try {
                Path dir = file.toAbsolutePath().getParent();
                Files.createDirectories(dir);
                Files.writeString(file, render(CommonConfig.defaults()), StandardCharsets.UTF_8);
                return new Result(CommonConfig.defaults(), List.of());
            } catch (IOException e) {
                return new Result(CommonConfig.defaults(),
                        List.of("could not write the default config (" + e + "); using defaults"));
            }
        }
        Properties props = new Properties();
        try (Reader in = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            props.load(in);
        } catch (IOException e) {
            return new Result(CommonConfig.defaults(), List.of("could not read the config (" + e + "); using defaults"));
        }
        return parse(props);
    }

    public static Result parse(Properties props) {
        CommonConfig defaults = CommonConfig.defaults();
        List<String> problems = new ArrayList<>();
        AccessControl access = read(props, DEFAULT_ACCESS, defaults.defaultAccess(),
                s -> {
                    AccessControl a = AccessControl.valueOf(s.toUpperCase(Locale.ROOT));
                    if (a == AccessControl.TEAM) throw new IllegalArgumentException("TEAM is not supported");
                    return a;
                }, problems);
        boolean opsBypass = read(props, OPS_BYPASS_OWNERSHIP, defaults.opsBypassOwnership(),
                PropertiesConfig::parseBoolean, problems);
        AccessoryImplPreference preferred = read(props, PREFERRED_ACCESSORY_IMPL, defaults.preferredAccessoryImpl(),
                s -> AccessoryImplPreference.valueOf(s.toUpperCase(Locale.ROOT)), problems);
        return new Result(new CommonConfig(access, opsBypass, preferred), problems);
    }

    /** The text of a config file holding {@code config}, with a comment per key. */
    public static String render(CommonConfig config) {
        return String.join("\n",
                "# Lockers configuration. Read once at startup: restart the game or server after editing.",
                "",
                "# Access setting of a newly placed Locker (OWNER_ONLY or PUBLIC). The owner can change it in the GUI.",
                DEFAULT_ACCESS + "=" + config.defaultAccess(),
                "",
                "# Whether operators (permission level 2) can use and reconfigure any Locker.",
                OPS_BYPASS_OWNERSHIP + "=" + config.opsBypassOwnership(),
                "",
                "# Which accessory mod's slots Lockers save: AUTO, CURIOS, ACCESSORIES or NONE.",
                "# AUTO prefers Curios, then Accessories. A preference for a mod that is not",
                "# installed falls back to AUTO with a warning. NONE saves armor and offhand only.",
                PREFERRED_ACCESSORY_IMPL + "=" + config.preferredAccessoryImpl(),
                "");
    }

    private static <T> T read(Properties props, String key, T fallback, Function<String, T> parser,
                              List<String> problems) {
        String raw = props.getProperty(key);
        if (raw == null) return fallback;
        try {
            return parser.apply(raw.strip());
        } catch (IllegalArgumentException e) {
            problems.add(key + "=" + raw + " is not valid; using " + fallback);
            return fallback;
        }
    }

    private static boolean parseBoolean(String s) {
        if (s.equalsIgnoreCase("true")) return true;
        if (s.equalsIgnoreCase("false")) return false;
        throw new IllegalArgumentException(s);
    }
}
