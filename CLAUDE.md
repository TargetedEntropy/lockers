# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project summary

**Lockers** is a Minecraft mod for **NeoForge and Fabric**. Players place a Locker block and save up to 6 named loadouts (4 armor slots + offhand + all accessory slots), then swap between them instantly. Inspired by Rust's locker.

The repo builds **every supported MC version for both loaders** from one source tree. Each `<loader>-<mc version>` Gradle module (e.g. `neoforge-1.21.1`, `fabric-26.3`) is just a two-line build script; its sources come from `shared/`, picked by version. The MC versions are listed once, in `mc-versions.txt` (read by `settings.gradle.kts`, CI and the release workflow).

## Architecture

Three layers, innermost first. Each may only use the ones inside it.

| Layer | Where | May use |
|---|---|---|
| `common` | `common/` (plain `java-library`) | Java only — **no Minecraft, no loader** |
| Minecraft layer | `shared/mc/<tree>/` (package `…lockers.mc`) | Minecraft (Mojang names) + `common` — **no loader API** |
| Loader layer | `shared/neoforge/<tree>/`, `shared/fabric/<tree>/` | NeoForge or Fabric API + the above |

### `common` module — **no Minecraft code allowed**

`common/` holds every piece of logic that is version- and loader-independent:

- `model/` — `SlotId`, `ItemBlob` (one serialized item stack, value equality), `Loadout`, `LockerData` records (+ `Loadout.sanitizeName`, `SlotId.parseIndexed`)
- `loadout/` — `LoadoutService` (every save/load/rename/delete rule: MOVE semantics, MERGE on apply, empty-save rejection, where displaced or unplaceable items go) over two `SlotStore<P, K>` ports (vanilla `EquipmentSlot`s, accessory `SlotId`s) and a `PlayerInventory<P>` port; dispatches a `LoadoutAction`; returns a `LoadoutOutcome` (new state + feedback message) for the caller to persist
- `serialize/` — `DataTag` sealed-interface facade (our MC-free NBT substitute) and `LockerDataCodec`
- `compat/` — `AccessoryBridge<P>` (a `SlotStore<P, SlotId>` with an id), `NoopAccessoryBridge`, `BridgeSelector` selection logic
- `access/` — `AccessPolicy.canAccess` / `canModifyAccess` pure functions (`AccessControl` enum is in `model/`)
- `config/` — `CommonConfig` DTO; `PropertiesConfig` loads it from a `.properties` file, writing the defaults on first start (Fabric's `config/lockers.properties`). NeoForge fills it from `config/lockers-startup.toml` (`LockersConfig`).

`common` is where the **90% JaCoCo coverage gate** is enforced. Unit tests here must not import `net.minecraft.*`. If you need a MC type in a test, add a port interface to `common` instead and fake it.

### Minecraft layer (`shared/mc`)

All gameplay code: `Lockers` (entry point + startup state), `LockersContent` (registrations), `LockerBlockBase` / `LockerBlockEntityBase`, `LockerMenu`, the three payloads + `LockerPayloadHandler`, `IndexedAccessoryBridge` + `CuriosBridge` + `AccessoriesBridge`, `ItemStackSerializer`, `DataTagBridge`, `LockerDataNbt`, `ServerPlayerEquipment`, and the client's `LockerPanel` (all screen behaviour) + `ClientPayloadHandler`.

It reaches the loader only through **`Platform`** (`mc/platform/Platform.java`): mod list, config, registration (`register(registry, name, factory)`), block-entity and menu types, opening a menu with its position, the creative-tab builder. `NeoForgePlatform` and `FabricPlatform` implement it; each loader's entry point (`LockersNeoForge`, `LockersFabric`) calls `Lockers.init(platform)`.

**Payloads.** `Payloads.SERVERBOUND` / `CLIENTBOUND` list every payload with its codec and handler; each loader just loops over them to register (`LockersNetwork` / `FabricNetwork` + `LockersFabricClient`). Adding a payload is one entry there. Sending needs no loader API (vanilla's custom-payload packet).

**The menu is the session.** Payloads carry the menu's `containerId`, never a position. The server acts on the Locker of the sender's open `LockerMenu` (`player.containerMenu`), and only while `stillValid` (in reach, still allowed); anything else is ignored. A change is synced to every player with that Locker's menu open. On the client the `LockerMenu` holds the latest `LockerData`, and `LockerPanel` listens to it.

### Version selection: shared trees

A module compiles every `shared/<layer>/<tree>/` whose name matches it, for layers `mc` and its loader (`build-logic/src/main/kotlin/SharedTrees.kt`):

| Tree name | Compiled into |
|---|---|
| `all` | every module |
| `since-X` / `before-Y` / `since-X-before-Y` | MC versions in [X, Y) |
| `only-X` | MC version X |
| `with-F` / `without-F` | modules that have / lack feature F (`accessories`: `accessories_version_<mc>` is set; `curios`: NeoForge modules) |

Each tree may hold `java/` and `resources/`. Comparison is numeric (1.21.10 > 1.21.9, 26.1 > 1.21.11).

**The version seam is `mc/version/`**: one small class per API change, with a copy on each side of the version that changed it. A tree name says when: `since-1.21.11/…/version/Ids.java` is "`ResourceLocation` became `Identifier` in 1.21.11". Shared code calls `Ids.id(…)`, `Nbt.compound(…)`, `Blocks.properties(…)`, `Ops.isOp(…)`, `Overlays.show(…)`, `Inventories.giveOrDrop(…)` and never names the differing API. Before adding one, look for an API that is stable across the range (`isOutsideBuildHeight`, `getName()`, `player.containerMenu` each replaced a version class). Where an *override signature* changes, the overriding class itself is split by version: `LockerBlock` (pick-block, codec), `LockerBlockEntity` (NBT vs `ValueInput`/`ValueOutput`), `LockerScreen` (input events, `GuiGraphics` vs `GuiGraphicsExtractor`), each a thin subclass/adapter over the shared base. Loader APIs that changed get the same treatment in their layer (`NeoForgeCompat`, `FabricCompat`).

Rules of thumb:
- Gameplay code goes in `shared/mc/all` unless it won't compile there. If one call differs, add (or extend) a `mc/version/` class on both sides of the change; don't copy the file.
- Loader code goes behind `Platform`; keep the loader layers thin.
- If logic doesn't need Minecraft types at all, it belongs in `common` (with tests).
- IntelliJ attaches a shared srcDir to only one module; Gradle compiles it for all. Build every module after touching `shared/` (`./gradlew build`).

### Build logic

`build-logic/` (included build) has three convention plugins: `lockers.mod-base` (module name → loader + MC version, tree selection, Java version, `common` merged into the jar, resource templates), `lockers.neoforge-module` (ModDevGradle) and `lockers.fabric-module` (Fabric Loom: the remapping plugin with Mojang mappings for 1.21.x, the no-remap plugin for unobfuscated 26.x). Everything else that differs per version is a `gradle.properties` entry suffixed with the MC version (`neoforge_version_1_21_4`, `fabric_api_version_26_3`, …). `neoforge.mods.toml` and `fabric.mod.json` are single templates under `shared/<loader>/all/resources`.

### Compat layer contract (important)

`AccessoryBridge<P>` is a `SlotStore<P, SlotId>`: it only reads, puts and clears stacks (as `ItemBlob`s), so Minecraft types never leak into `common` and every rule about displaced items lives in `LoadoutService`. `put` hands back the displaced stack, or the offered stack itself when the player has no such slot (another mod's namespace, a slot that no longer exists); the service gives whatever comes back to the player. Both real bridges extend `IndexedAccessoryBridge` and only adapt the mod's inventory into named groups of indexed slots. At startup `Lockers.init` reads the config, asks the platform whether each mod is loaded, feeds that into `BridgeSelector.choose(...)` and builds the one `LoadoutService<ServerPlayer>` (`Lockers.loadouts()`) with:

- `CuriosBridge` (NeoForge only, every MC version; the `with-curios` tree) if Curios is loaded (preferred when both present, per default config).
- `AccessoriesBridge` (both loaders, MC versions with an Accessories release: 1.21.1–1.21.10) if Accessories is loaded. The `with-accessories` / `without-accessories` trees decide whether it is compiled in.
- `NoopAccessoryBridge` (from `common`) otherwise — armor + offhand still save, just no accessory slots.

`preferred_accessory_impl` (AUTO | CURIOS | ACCESSORIES | NONE) overrides; a preference for an unavailable mod degrades with a warning. The config is read once at startup. Do **not** reach for `ServiceLoader` — the loader's mod list is authoritative.

### Version divergence is real

What changed, and where it is absorbed (tree names say the version):

- 1.21.2: block/item ids must be set on `Properties` before construction; `getMaxBuildHeight` → `getMaxY`; `BlockEntityType.Builder` removed (NeoForge: public constructor; Fabric: `FabricBlockEntityTypeBuilder`); recipe ingredients became plain ids.
- 1.21.4: `getCloneItemStack` gained `includeData`; items need `assets/<ns>/items/<id>.json`.
- 1.21.5: `CompoundTag` getters return `Optional`, `getAllKeys` → `keySet`, primitive tags are records.
- 1.21.6: block entities persist through `ValueInput`/`ValueOutput`; GUI blur may happen once per frame (never call `renderBackground` yourself).
- 1.21.9: screens get `KeyEvent` / `MouseButtonEvent`.
- 1.21.11: `ResourceLocation` → `Identifier`; permission sets replace levels.
- 26.1: unobfuscated; `sendOverlayMessage`; GUI moved to `GuiGraphicsExtractor`, screen size is a constructor argument; Fabric API adopted Mojang names (`ExtendedMenuType`, `FabricCreativeModeTab`, `PayloadTypeRegistry.serverboundPlay`).
- 26.3: block codecs removed; inventory/drop methods take a `Prediction`; key codes are no longer GLFW's (use `KeyEvent.isConfirmation()`).
- Curios 9–17 and Accessories 1.1–1.4: no break in the API surface we use.

## Common commands

### Build and test

```sh
./gradlew build                                 # everything: common + every <loader>-<mc> module
./gradlew :common:check                         # unit tests + JaCoCo 90% gate
./gradlew :common:jacocoTestReport              # HTML at common/build/reports/jacoco/test/html/
./gradlew :neoforge-1.21.1:build                # one jar
./gradlew :fabric-26.3:build
```

Jars: `<loader>-<mc>/build/libs/lockers-<loader>-<mod_version>+<mc>.jar`.

### Single-test execution

```sh
./gradlew :common:test --tests "com.targetedentropy.lockers.common.access.AccessPolicyTest"
./gradlew :common:test --tests "*Codec*"        # glob patterns work
```

### In-world

```sh
./gradlew :neoforge-1.21.1:runClient            # any <loader>-<mc>
./gradlew :fabric-1.21.1:runServer
scripts/smoke-server.sh fabric-26.3             # boot a dev server; PASS if Lockers initialises with no errors
scripts/gui-e2e.py neoforge-1.21.10             # headless client + server: place, open, Save, Load through the GUI
```

`gui-e2e.py` needs Xvfb, xdotool and ImageMagick; screenshots of each step land in `<module>/build/gui-e2e/`. It drives the client with `-Plockers.clientArgs=...` (both loader plugins pass that to the client run). The Gradle daemon persists between runs — use `--stop` if you see classloader weirdness after a refactor.

## Testing philosophy

- **Unit tests in `common`** carry the coverage budget. Hard CI gate is **90% line / 85% branch** (enforced by `:common:jacocoTestCoverageVerification`). Current coverage is 100% line / 100% branch — keep it there.
- **Server smoke test** (`scripts/smoke-server.sh`, every module in CI): the mod loads, registers and initialises against the real game on each loader and version.
- **GUI end-to-end** (`scripts/gui-e2e.py`): the whole player flow through the real client — menu opening, payloads both ways, the screen, MOVE semantics. Run it on every module before a release.
- Never collect JaCoCo from in-game runs; the agent conflicts with loader transforms.

## CI gates

`.github/workflows/ci.yml` on every PR:

1. `:common:check` (JUnit + JaCoCo verification) runs once unmatrixed.
2. Matrix over loader × `mc-versions.txt`: `:<loader>-<mc>:build` + `scripts/smoke-server.sh`.
3. Codecov upload of the `common` JaCoCo XML report.

PRs must be green before merge.

## Release

`.github/workflows/release.yml` triggers on `v*` tags. It builds every loader × MC version,
creates a GitHub Release with all jars attached, then uploads each jar to CurseForge
and Modrinth (each skipped if its token is absent).

- Release notes come from `scripts/release-notes.sh <mod_version> <owner/repo>`, which
  prints that version's `## [<mod_version>]` section of `CHANGELOG.md` (or a pointer
  to the full changelog if there is none). Run it locally to preview.
- Only full releases are published, never alpha/beta/rc: the workflow fails if
  `mod_version` has a pre-release suffix, and uploads to the release channel. Each upload's version number is
  `<mod_version>+<mc>-<loader>`, unique per jar.
- Every CI/release job sets up Java 21 + 25 and Gradle via the local composite
  action `.github/actions/setup-build`.

**Required secrets** (set in GitHub repo settings before tagging a release):

- `CURSEFORGE_TOKEN` — CurseForge API token with upload scope
- `MODRINTH_TOKEN` (optional) — Modrinth PAT

Tag format: `v<mod_version>` (e.g. `v0.3.0`).

## Adding a new Minecraft version

1. Add it to `mc-versions.txt`, and create `neoforge-<ver>/build.gradle.kts` and `fabric-<ver>/build.gradle.kts` (two lines each: apply `lockers.neoforge-module` / `lockers.fabric-module`).
2. Add the `*_<ver>` entries to `gradle.properties`: `mc_version_range`, `neoforge_version` + `neoforge_version_range`, `curios_version` + `curios_version_range`, `fabric_api_version`, and if they exist `accessories_version`, `parchment_mc` + `parchment_version`, `java_version` (default 21). Look versions up on Modrinth / the loaders' mavens (commands below).
3. `./gradlew :neoforge-<ver>:compileJava :fabric-<ver>:compileJava --continue`. For each break: if one call changed, find (or create) its `mc/version/` class and split it — move the current file to `before-<ver>/` and write the new one in `since-<ver>/`; if an override signature changed, split the overriding class the same way. The MC sources jar MDG leaves in `neoforge-<ver>/build/moddev/artifacts/` is the quickest way to see the new API.
4. `scripts/smoke-server.sh` and `scripts/gui-e2e.py` for both new modules.

```sh
curl -s "https://api.modrinth.com/v2/project/curios/version?loaders=%5B%22neoforge%22%5D&game_versions=%5B%2226.3%22%5D" | jq '.[0].version_number'
curl -s https://meta.fabricmc.net/v2/versions/game | jq -r '.[] | select(.stable) | .version' | head
```

## Things to avoid

- **Don't import `net.minecraft.*` in `common/`.** It defeats the architecture and breaks unit tests.
- **Don't use a loader API in `shared/mc/`.** Add a `Platform` method instead.
- **Don't put Curios/Accessories logic in `common/`.** Only the generic interface goes there.
- **Don't copy a class to fork it for one changed call.** Split the smallest `mc/version/` class instead.
- **Don't call `renderBackground` from a screen's render method.** The framework already does; since 1.21.6 a second blur in one frame crashes the client.
- **Don't collect JaCoCo from in-game runs.** The agent conflicts with loader transforms.
- **Don't use `ServiceLoader` for bridge selection.** The loader's mod list is authoritative.
- **Don't use `--no-verify` on commits.** If a hook fails, fix it.

## Current state (2026-12-06)

- **Release `v0.3.0`**: multi-loader release — NeoForge and Fabric for MC 1.21.1, 1.21.4, 1.21.5, 1.21.8, 1.21.10, 1.21.11, 26.1.2, 26.2 and 26.3 (18 jars).
- **Verified for every one of the 18 modules:** `./gradlew build`; `scripts/smoke-server.sh` (dev server boots, Lockers initialises, no errors); `scripts/gui-e2e.py` (real client: place, open, Save takes the armor, Load returns it).
- **Not yet verified:** Curios / Accessories slots in game (only compiled against); the access toggle and a second (non-owner) player; break-and-replace carrying loadouts — all unchanged gameplay code, but untested on the new versions.
- **Open design question:** Delete throws away the items stored in that loadout slot. Should it return them to the player instead?

## What's implemented

- ✅ `common` domain model + codec + access policy + bridge selector + `.properties` config (100% line, 100% branch coverage)
- ✅ **NeoForge and Fabric**, 9 MC versions each, from one source tree (`shared/`), with `Platform` as the only loader seam
- ✅ **Multi-block (BOTTOM/MIDDLE/TOP)** — Locker is a 3-block-tall multi-block structure (door-style), so the upper visual cells are real solid blocks. Only BOTTOM has the `LockerBlockEntity`; right-click on any part forwards to BOTTOM via `bottomOf(...)`. Breaking any part atomically removes all three; saved loadouts ride out on the dropped item via `CUSTOM_DATA`. Placement is blocked when the 2 cells above are occupied.
- ✅ Block + BlockEntity persist `LockerData` through `DataTagBridge` (NBT before 1.21.6, `ValueInput`/`ValueOutput` after)
- ✅ Menu + Screen open for the owner; non-owners are denied with a translatable message
- ✅ Creative tab; static blockstate / block + item models / item definition (1.21.4+) / recipe JSON (format split at 1.21.2)
- ✅ **Network payloads** — `LoadoutActionPacket` (SAVE/LOAD/RENAME/DELETE), `ChangeAccessPacket` and `SyncLockerPacket` (protocol version 3: by `containerId`). The handlers only resolve the sender's open Locker; `LockerBlockEntityBase` checks `AccessPolicy` on every mutation (client trust = 0) and syncs every viewer.
- ✅ **Capture/apply for vanilla slots** — `LoadoutService` (common) drives `ServerPlayerEquipment` over the 4 armor slots + offhand; displaced items go to the main inventory (dropped if full — never silently deleted; an item whose mod was removed is logged).
- ✅ **`CuriosBridge`** (NeoForge, Curios 9–17) and **`AccessoriesBridge`** (NeoForge + Fabric, Accessories 1.1–1.4) over `IndexedAccessoryBridge`. Slot ids encode as `curios:<type>/<index>` / `accessories:<container>/<index>`.
- ✅ **GUI** — `LockerPanel` (all behaviour) + a thin per-era `LockerScreen`: rename via `EditBox` (Enter or focus-out), auto-name "Loadout N", Save-onto-populated and Delete confirm-gated (2 s), Public/Private toggle for the owner, sync packets don't clobber an edit in progress. Works on 26.x (it was a blank stub on 26.1.2 before).
- ✅ **MOVE semantics** — Save takes gear off the player into the slot; Load puts it back and clears the slot. **MERGE on apply** — only slots named in the loadout are touched.
- ✅ **Empty saves are rejected** ("Nothing to save..." action-bar message).
- ✅ **Locker carries loadouts through break + replace** (`CUSTOM_DATA` key `lockers:saved_locker_data`); the new placer becomes owner. Pick-block copies the data in creative.
- ⚠️ **DataGen is not active.** Recipes, models and blockstates are static JSON under `shared/mc/<tree>/resources`.
- ⚠️ **GUI textures not authored.** `LockerScreen` draws a plain dark panel.

## Before tagging a release

```sh
./gradlew build
for m in $(sed 's/^/neoforge-/' mc-versions.txt) $(sed 's/^/fabric-/' mc-versions.txt); do
  scripts/smoke-jar.sh $m       # the built jar in a real server (catches packaging bugs)
  scripts/gui-e2e.py $m         # the player flow through a real client
done
```

`smoke-jar.sh` installs a real server from the loader's installer and puts only the built jar (plus Fabric API) in `mods/` — dev runs use a multi-module classpath that hides packaging bugs (v0.1.0-alpha.1 shipped without `common`'s classes). Then bump `mod_version`, add the `CHANGELOG.md` section, merge, tag `v<mod_version>` on `main` and let the release workflow publish.
