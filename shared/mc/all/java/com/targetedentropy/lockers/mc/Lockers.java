package com.targetedentropy.lockers.mc;

import com.targetedentropy.lockers.common.compat.AccessoryBridge;
import com.targetedentropy.lockers.common.compat.BridgeSelector;
import com.targetedentropy.lockers.common.compat.BridgeSelector.Selection;
import com.targetedentropy.lockers.common.compat.NoopAccessoryBridge;
import com.targetedentropy.lockers.common.config.CommonConfig;
import com.targetedentropy.lockers.common.loadout.LoadoutService;
import com.targetedentropy.lockers.mc.compat.AccessoriesSupport;
import com.targetedentropy.lockers.mc.compat.CuriosSupport;
import com.targetedentropy.lockers.mc.platform.Platform;
import com.targetedentropy.lockers.mc.player.ServerPlayerEquipment;
import com.targetedentropy.lockers.mc.registry.LockersContent;
import java.time.Instant;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.server.level.ServerPlayer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * The mod's loader-neutral entry point and the state it sets up once at
 * startup. Each loader's entry point calls {@link #init} with its
 * {@link Platform}.
 */
public final class Lockers {

    public static final String MOD_ID = "lockers";
    private static final Logger LOG = LoggerFactory.getLogger(Lockers.class);

    private static Platform platform;
    private static CommonConfig config = CommonConfig.defaults();
    private static LoadoutService<ServerPlayer> loadouts;

    private Lockers() {}

    public static void init(Platform p) {
        platform = p;
        config = p.loadConfig();
        LockersContent.register(p);
        AccessoryBridge<ServerPlayer> bridge = selectAccessoryBridge(p);
        loadouts = new LoadoutService<>(ServerPlayerEquipment.INSTANCE, bridge,
                ServerPlayerEquipment::give, Instant::now);
        LOG.info("[{}] {} loader, accessory bridge: {}", MOD_ID, p.name(), bridge.id());
    }

    public static Platform platform() {
        return platform;
    }

    public static CommonConfig config() {
        return config;
    }

    public static LoadoutService<ServerPlayer> loadouts() {
        return loadouts;
    }

    private static AccessoryBridge<ServerPlayer> selectAccessoryBridge(Platform p) {
        // A module built without an accessory mod (no release for its loader
        // or MC version) offers no bridge for it, so a config preference for
        // it degrades with a warning, the same as when the mod isn't installed.
        Optional<Supplier<AccessoryBridge<ServerPlayer>>> curios =
                CuriosSupport.bridge().filter(b -> p.isModLoaded("curios"));
        Optional<Supplier<AccessoryBridge<ServerPlayer>>> accessories =
                AccessoriesSupport.bridge().filter(b -> p.isModLoaded("accessories"));

        Selection sel = BridgeSelector.choose(curios.isPresent(), accessories.isPresent(),
                config.preferredAccessoryImpl());
        sel.unmetPreference().ifPresent(wanted ->
                LOG.warn("[{}] accessory impl {} requested but not available; falling back to {}",
                        MOD_ID, wanted, sel.kind()));
        return switch (sel.kind()) {
            case CURIOS -> curios.orElseThrow().get();
            case ACCESSORIES -> accessories.orElseThrow().get();
            case NOOP -> new NoopAccessoryBridge<>();
        };
    }
}
