package com.targetedentropy.lockers.neoforge;

import com.targetedentropy.lockers.common.compat.AccessoryBridge;
import com.targetedentropy.lockers.common.compat.BridgeSelector;
import com.targetedentropy.lockers.common.compat.BridgeSelector.Selection;
import com.targetedentropy.lockers.common.compat.NoopAccessoryBridge;
import com.targetedentropy.lockers.common.config.CommonConfig;
import com.targetedentropy.lockers.common.config.CommonConfig.AccessoryImplPreference;
import com.targetedentropy.lockers.common.loadout.LoadoutService;
import com.targetedentropy.lockers.neoforge.compat.curios.CuriosBridge;
import com.targetedentropy.lockers.neoforge.player.ServerPlayerEquipment;
import com.targetedentropy.lockers.neoforge.registry.LockersBlockEntities;
import com.targetedentropy.lockers.neoforge.registry.LockersBlocks;
import com.targetedentropy.lockers.neoforge.registry.LockersItems;
import com.targetedentropy.lockers.neoforge.registry.LockersMenus;
import java.time.Instant;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(LockersMod.MOD_ID)
public final class LockersMod {

    public static final String MOD_ID = "lockers";
    private static final Logger LOG = LoggerFactory.getLogger(LockersMod.class);

    // Set once at mod construction, before any world loads.
    private static CommonConfig config = CommonConfig.defaults();
    private static LoadoutService<ServerPlayer> loadouts;

    public LockersMod(IEventBus modBus, ModContainer container) {
        LockersBlocks.REGISTRY.register(modBus);
        LockersItems.REGISTRY.register(modBus);
        LockersBlockEntities.REGISTRY.register(modBus);
        LockersMenus.REGISTRY.register(modBus);
        LockersCreativeTab.REGISTRY.register(modBus);

        config = LockersConfig.load(container);
        AccessoryBridge<ServerPlayer> bridge = selectAccessoryBridge(config.preferredAccessoryImpl());
        loadouts = new LoadoutService<>(ServerPlayerEquipment.INSTANCE, bridge,
                ServerPlayerEquipment::give, Instant::now);
        LOG.info("[{}] using accessory bridge: {}", MOD_ID, bridge.id());
    }

    public static CommonConfig config() {
        return config;
    }

    public static LoadoutService<ServerPlayer> loadouts() {
        return loadouts;
    }

    private static AccessoryBridge<ServerPlayer> selectAccessoryBridge(AccessoryImplPreference preference) {
        // An MC line with no Accessories build reports it as unavailable, so a
        // config preference for it degrades (with a warning) like any other.
        Optional<Supplier<AccessoryBridge<ServerPlayer>>> accessoriesImpl = McCompat.accessoriesBridge();
        boolean curios = ModList.get().isLoaded("curios");
        boolean accessories = accessoriesImpl.isPresent() && ModList.get().isLoaded("accessories");

        Selection sel = BridgeSelector.choose(curios, accessories, preference);
        sel.unmetPreference().ifPresent(wanted ->
                LOG.warn("[{}] accessory impl {} requested but not available; falling back to {}",
                        MOD_ID, wanted, sel.kind()));
        return switch (sel.kind()) {
            case CURIOS -> new CuriosBridge();
            case ACCESSORIES -> accessoriesImpl.orElseThrow().get();
            case NOOP -> new NoopAccessoryBridge<>();
        };
    }
}
