package com.targetedentropy.lockers.neoforge;

import com.targetedentropy.lockers.common.config.CommonConfig;
import com.targetedentropy.lockers.common.config.CommonConfig.AccessoryImplPreference;
import com.targetedentropy.lockers.common.model.AccessControl;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * {@code config/lockers-startup.toml}. A STARTUP config: it is read once when
 * the mod is constructed (the accessory bridge is chosen then), so changes
 * take effect after a restart.
 */
public final class LockersConfig {

    private static final ModConfigSpec.EnumValue<AccessControl> DEFAULT_ACCESS;
    private static final ModConfigSpec.BooleanValue OPS_BYPASS_OWNERSHIP;
    private static final ModConfigSpec.EnumValue<AccessoryImplPreference> PREFERRED_ACCESSORY_IMPL;
    private static final ModConfigSpec SPEC;

    static {
        CommonConfig defaults = CommonConfig.defaults();
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        DEFAULT_ACCESS = b
                .comment("Access setting of a newly placed Locker. The owner can change it in the GUI.")
                .defineEnum("default_access", defaults.defaultAccess(),
                        AccessControl.OWNER_ONLY, AccessControl.PUBLIC);
        OPS_BYPASS_OWNERSHIP = b
                .comment("Whether operators (permission level 2) can use and reconfigure any Locker.")
                .define("ops_bypass_ownership", defaults.opsBypassOwnership());
        PREFERRED_ACCESSORY_IMPL = b
                .comment("Which accessory mod's slots Lockers save. AUTO prefers Curios, then",
                        "Accessories. A preference for a mod that is not installed falls back",
                        "to AUTO with a warning. NONE saves armor and offhand only.")
                .defineEnum("preferred_accessory_impl", defaults.preferredAccessoryImpl());
        SPEC = b.build();
    }

    private LockersConfig() {}

    /** Register the config file and read it: STARTUP configs load as soon as they are registered. */
    public static CommonConfig load(ModContainer container) {
        container.registerConfig(ModConfig.Type.STARTUP, SPEC);
        return new CommonConfig(DEFAULT_ACCESS.get(), OPS_BYPASS_OWNERSHIP.get(), PREFERRED_ACCESSORY_IMPL.get());
    }
}
