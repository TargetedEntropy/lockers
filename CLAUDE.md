# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project summary

**Lockers** is a NeoForge Minecraft mod. Players place a Locker block and save up to 6 named loadouts (4 armor slots + offhand + all accessory slots), then swap between them instantly. Inspired by Rust's locker.

The repo supports **multiple Minecraft versions in parallel**: each version is its own Gradle subproject (`neoforge-1.21.1`, `neoforge-1.21.4`, `neoforge-26.1.2`), but almost all NeoForge code is written once under `neoforge-shared/` and compiled into every one of them. A version module holds only what genuinely differs.

## Architecture

### `common` module — **no Minecraft code allowed**

`common/` is plain `java-library`. It holds every piece of logic that is version-independent:

- `model/` — `SlotId`, `ItemBlob` (one serialized item stack, value equality), `Loadout`, `LockerData` records (+ `Loadout.sanitizeName`, `SlotId.parseIndexed`)
- `loadout/` — `LoadoutService` (every save/load/rename/delete rule: MOVE semantics, MERGE on apply, empty-save rejection, where displaced or unplaceable items go) over two `SlotStore<P, K>` ports (vanilla `EquipmentSlot`s, accessory `SlotId`s) and a `PlayerInventory<P>` port; dispatches a `LoadoutAction`; returns a `LoadoutOutcome` (new state + feedback message) for the caller to persist
- `serialize/` — `DataTag` sealed-interface facade (our MC-free NBT substitute) and `LockerDataCodec`
- `compat/` — `AccessoryBridge<P>` (a `SlotStore<P, SlotId>` with an id), `NoopAccessoryBridge`, `BridgeSelector` selection logic
- `access/` — `AccessPolicy.canAccess` / `canModifyAccess` pure functions (`AccessControl` enum is in `model/`)
- `config/` — `CommonConfig` DTO, filled from `config/lockers-startup.toml` by `LockersConfig`

`common` is where the **90% JaCoCo coverage gate** is enforced. Unit tests here must not import `net.minecraft.*` — doing so would pull Mojang mappings into `common` and defeat the whole architecture. If you need a MC type in a test, add a factory interface to `common` instead and mock it.

### NeoForge code: shared trees + per-version seam

NeoForge sources are layered. Each module applies the `lockers.neoforge-module` convention plugin (`build-logic/`) and names its shared trees with `lockers { sharedTrees(...) }`; the plugin adds each tree's `main/java` (and `gametest/java`, if any) as extra `srcDir`s. Everything else that differs per version (NeoForge, Curios, Accessories, Parchment, Java version, mods.toml ranges) is a `gradle.properties` entry suffixed with the MC version, e.g. `curios_version_1_21_4`; leaving out `accessories_*` or `parchment_*` drops that dependency.

| Tree | Compiled into | Holds |
|---|---|---|
| `neoforge-shared/all/main/java` | every module | `LockersMod`, `LockersConfig`, registries, `LockerBlockBase`, `LockerBlockEntityBase`, `LockerMenu`, packets (`LoadoutActionPacket`, `ChangeAccessPacket`, `SyncLockerPacket`) + `LockerPayloadHandler`, `IndexedAccessoryBridge` + `CuriosBridge`, `ItemStackSerializer`, `DataTagBridge`, `LockerDataNbt`, `ServerPlayerEquipment` |
| `neoforge-shared/1.21.x/main/java` | 1.21.1, 1.21.4 | `LockerScreen` (full GUI), `LockerBlockEntity` (CompoundTag persistence), `AccessoriesBridge` |
| `neoforge-shared/since-1.21.4/main/java` | 1.21.4, 26.1.2 | `LockerBlock` (the `getCloneItemStack(…, includeData)` override) |
| `neoforge-shared/1.21.x/gametest/java` | 1.21.1, 1.21.4 gametest source set | `LockerPlacementGameTest` |
| `neoforge-<ver>/src/main/java` | that module only | `McCompat`, plus (1.21.1) `LockerBlock`, (26.1.2) `LockerBlockEntity` and the `LockerScreen` stub |

**`McCompat` is the version seam.** Every API call that differs between MC lines (`id()` for `ResourceLocation` vs `Identifier`, action-bar messages, profile name, op check, `CompoundTag.getCompound`, NBT key set and primitive values, max build height, `BlockEntityType` construction, which Accessories bridge exists) is a static method with the same signature in each module's `McCompat`. Shared code calls `McCompat.x(...)` and never names the differing API directly.

**Base + thin subclass** where an *override signature* differs (can't be shimmed): `LockerBlockBase` → per-version `LockerBlock` (`codec()`, `getCloneItemStack`), `LockerBlockEntityBase` → per-version/tier `LockerBlockEntity` (`saveAdditional`/`loadAdditional`).

Rules of thumb:
- New NeoForge code goes in `neoforge-shared/all` unless it won't compile there. If it differs by one call, add a `McCompat` method; don't copy the file.
- If logic doesn't need Minecraft types at all, it belongs in `common` (with tests), not in `neoforge-shared`.
- IntelliJ attaches a shared srcDir to only one module; Gradle compiles it for all. Always build every module (`./gradlew build`) after touching `neoforge-shared/`.

### Compat layer contract (important)

`AccessoryBridge<P>` is a `SlotStore<P, SlotId>`: it only reads, puts and clears stacks (as `ItemBlob`s), so Minecraft types never leak into `common` and every rule about displaced items lives in `LoadoutService`. `put` hands back the displaced stack, or the offered stack itself when the player has no such slot (another mod's namespace, a slot that no longer exists); the service gives whatever comes back to the player. Both real bridges extend `IndexedAccessoryBridge` and only adapt the mod's inventory into named groups of indexed slots. At mod construction, `LockersMod` reads `LockersConfig`, feeds `ModList.get().isLoaded(...)` into `BridgeSelector.choose(...)`, builds the one `LoadoutService<ServerPlayer>` (`LockersMod.loadouts()`) with the bridge it got, which is one of:

- `CuriosBridge` if Curios is loaded (preferred when both present, per default config). One class compiles against Curios 9, 10 and 15.
- `AccessoriesBridge` if Accessories is loaded **and** `McCompat.accessoriesBridge()` offers one for this MC line (26.1.2 has none yet, so Accessories counts as unavailable there and a preference for it degrades with a warning)
- `NoopAccessoryBridge` (from `common`) otherwise — armor + offhand still save, just no accessory slots

The `preferred_accessory_impl` key in `config/lockers-startup.toml` (AUTO | CURIOS | ACCESSORIES | NONE) overrides; it is a STARTUP config, so changes need a restart. The same file holds `default_access` and `ops_bypass_ownership`. Do **not** reach for `ServiceLoader` — `ModList` is authoritative.

### Version divergence is real

API deltas we've hit (each is absorbed by `McCompat` or a base/subclass split):

- 1.21.4: `DirectionProperty` removed (`LockerBlockBase.FACING` is typed `Property<Direction>` so it fits both); `BlockEntityType.Builder` removed; `getMaxBuildHeight()` → `getMaxY()`; `getCloneItemStack` gained an `includeData` parameter.
- `BlockEntity.saveAdditional` / `loadAdditional` take `HolderLookup.Provider` in both 1.21.1 and 1.21.4 (the addition landed before 1.21.1).
- 26.1.2: `ResourceLocation` → `Identifier`; `ValueOutput`/`ValueInput` persistence; `GameProfile` is a record; permission sets replace levels; `sendOverlayMessage`; `CompoundTag.getCompound` returns `Optional`; GUI pipeline rewrite (screen is a stub). Full list in `docs/PORTING-NOTES-26.1.2.md`.
- Curios 9 / 10 / 15 and Accessories 1.1 / 1.2: **no** break in the API surface we use, so there is one bridge class each.

## Common commands

### Build and test

```sh
./gradlew build                                 # everything
./gradlew :common:check                         # unit tests + JaCoCo 90% gate
./gradlew :common:jacocoTestReport              # HTML at common/build/reports/jacoco/test/html/
./gradlew :neoforge-1.21.1:build                # 1.21.1 jar
./gradlew :neoforge-1.21.4:build                # 1.21.4 jar
```

### Single-test execution

```sh
./gradlew :common:test --tests "com.targetedentropy.lockers.common.access.AccessControlTest"
./gradlew :common:test --tests "*Codec*"        # glob patterns work
```

### In-world (dev client / dedicated server / GameTest)

```sh
./gradlew :neoforge-1.21.1:runClient
./gradlew :neoforge-1.21.1:runServer
./gradlew :neoforge-1.21.1:runGameTestServer    # CI runs this headless; pass/fail only, no coverage
./gradlew :neoforge-1.21.1:runData              # regenerate DataGen output into src/generated/
```

Replace `1.21.1` with `1.21.4` for the other branch. Gradle daemon persists between runs — use `--stop` if you see classloader weirdness after a refactor.

## Testing philosophy

- **Unit tests in `common`** carry the coverage budget. Hard CI gate is **90% line / 85% branch** (enforced by `:common:jacocoTestCoverageVerification`). Current coverage is 100% line / 100% branch — keep it there.
- **GameTest** carries in-world behavior verification: place block, save/load loadout, access control denies non-owners, Curios/Accessories capture roundtrips. GameTest is **not** a coverage source — do not collect JaCoCo from GameTest runs; the agent instrumentation conflicts with NeoForge runtime transforms.
- **Manual verification** via `runClient` is expected for GUI changes. CI cannot catch screen layout regressions.

## CI gates

`.github/workflows/ci.yml` on every PR:

1. `:common:check` (JUnit + JaCoCo verification) runs once unmatrixed.
2. Matrix over MC versions: `:neoforge-<ver>:build` + `:neoforge-<ver>:runGameTestServer`.
3. Codecov upload of the `common` JaCoCo XML report.

PRs must be green before merge. Branch protection should be enabled on `main`
after repo creation; the `ci.yml` checks for `common` and each MC version
should be marked required.

## Release

`.github/workflows/release.yml` triggers on `v*` tags. It builds all variants,
creates a GitHub Release with jars attached, then uploads to CurseForge
(required) and Modrinth (optional — skipped if `MODRINTH_TOKEN` is absent).

- Release notes come from `scripts/release-notes.sh <mod_version> <owner/repo>`, which
  prints that version's `## [<mod_version>]` section of `CHANGELOG.md` (or a pointer
  to the full changelog if there is none). Run it locally to preview.
- The CurseForge/Modrinth channel follows `mod_version`: `-alpha*` → alpha,
  `-beta*`/`-rc*` → beta, otherwise release.
- Every CI/release job sets up Java 21 + 25 and Gradle via the local composite
  action `.github/actions/setup-build`.

**Required secrets** (set in GitHub repo settings before tagging a release):

- `CURSEFORGE_TOKEN` — CurseForge API token with upload scope
- `MODRINTH_TOKEN` (optional) — Modrinth PAT

Tag format: `v<mod_version>` (e.g. `v0.1.0-alpha.1`). Jar names pattern:
`lockers-neoforge-<mod_version>+<mc_version>.jar`.

## Adding a new Minecraft version

1. Copy `neoforge-26.1.2/` to `neoforge-<new-ver>/` — it's small: a ~10-line build script naming its `neoforge-shared/` trees, `mods.toml`, `McCompat`, and the few classes not yet shared.
2. Add the `*_<new_ver>` entries to `gradle.properties`: `neoforge_version`, `curios_version`, `mc_version_range`, `neoforge_version_range`, and optionally `accessories_version`, `parchment_mc` + `parchment_version`, `java_version`. Check the Modrinth API for Curios and Accessories versions targeting the new MC (see commands below).
3. Add the new subproject to `settings.gradle.kts`.
5. Fix compile errors. Where shared code breaks on a single call, add a
   `McCompat` method (in **every** module) rather than forking the file; where
   an override signature changes, put the override in the version's
   `LockerBlock` / `LockerBlockEntity` subclass.
5. Add the new version to the CI matrix in `.github/workflows/ci.yml`.

```sh
# Look up current Curios version for MC 1.21.x
curl -s "https://api.modrinth.com/v2/project/curios/version?loaders=%5B%22neoforge%22%5D&game_versions=%5B%221.21.x%22%5D" | jq '.[0].version_number'
```

## Things to avoid

- **Don't import `net.minecraft.*` in `common/`.** It defeats the architecture and breaks unit tests.
- **Don't put Curios/Accessories logic in `common/`.** Only the generic interface goes there.
- **Don't collect JaCoCo from GameTest runs.** The agent conflicts with NeoForge transforms.
- **Don't use `ServiceLoader` for bridge selection.** `ModList.get().isLoaded(...)` is authoritative.
- **Don't copy a NeoForge class into another version module.** Put it in `neoforge-shared/` and route the differing call through `McCompat`.
- **Don't use `--no-verify` on commits.** If a hook fails, fix it.

## Current state (2026-11-28)

- **Latest release: `v0.2.0-alpha.3`** (tag on `38adb5a`, merged to `main` at `0d3f7e4`). It is live on GitHub Releases (6 jars), CurseForge and Modrinth, on the alpha channel, for 1.21.1, 1.21.4 and 26.1.2. It fixed the 26.1.2 startup crash ("Block id not set") and came with the shared-sources refactor.
- **Builds:** `./gradlew build` is green on all three modules. `common` coverage is 100% line and 100% branch.
- **Runtime:** the mod constructs in the GameTest server on all three versions. `LockerPlacementGameTest` then fails with `Missing test structure: lockers:empty_3x3`. Nobody has authored the `.nbt` yet (1.21 path: `data/lockers/structure/empty_3x3.nbt`), so the CI job stays `if: false`.
- **Not yet verified by hand:**
  - the GUI flow in `runClient`;
  - the release jars in a real launcher;
  - whether the 1.21.4 alpha.2 jar also crashed on startup.
- **Open design question:** Delete throws away the items stored in that loadout slot. Should it return them to the player instead?
- **Branches:**
  - `refactor/shared-sources` is merged but still exists on the remote (safe to delete).
  - `feat/mc-26.1.2-wip` is old pre-merge work.
  - Several Dependabot branches are waiting for review.

## What's implemented vs. stubbed (v0.2.0-alpha.3)

- ✅ `common` domain model + codec + access policy + bridge selector (100% line, 100% branch coverage)
- ✅ Multi-module Gradle + MDG 2.0.141 + both per-MC-version modules build clean
- ✅ **Multi-block (BOTTOM/MIDDLE/TOP)** — Locker is a 3-block-tall multi-block structure (door-style), so the upper visual cells are real solid blocks that prevent placement of other blocks. Only BOTTOM has the `LockerBlockEntity`; right-click on any part forwards to BOTTOM via `bottomOf(...)`. Breaking any part atomically removes all three; saved loadouts ride out on the dropped item via `CUSTOM_DATA`. Placement is blocked when the 2 cells above are occupied. Property: `EnumProperty<LockerPart> PART = {BOTTOM, MIDDLE, TOP}`.
- ✅ Block + BlockEntity persist `LockerData` through `DataTagBridge`
- ✅ Menu + Screen open for the owner; non-owners are denied with a translatable message
- ✅ Creative-tab registration; static blockstate/model/recipe/loot table JSON
- ✅ **Network packets** — `LoadoutActionPacket` (SAVE/LOAD/RENAME/DELETE), `ChangeAccessPacket` and `SyncLockerPacket`, registered via `RegisterPayloadHandlersEvent` (protocol version 2). The handlers only resolve the Locker; `LockerBlockEntityBase` checks `AccessPolicy` on every mutation (client trust = 0).
- ✅ **Real capture/apply for vanilla slots** — `LoadoutService` (common) drives `ServerPlayerEquipment` (the `SlotStore<ServerPlayer, EquipmentSlot>` port) over the 4 armor slots + offhand; displaced items go to the main inventory via `ServerPlayerEquipment.give` (dropped on the floor if full — never silently deleted; an item whose mod was removed is logged).
- ✅ **`CuriosBridge`** (one class for Curios 9 / 10 / 15) — adapts `CuriosApi.getCuriosInventory(Player)` → `ICuriosItemHandler.getCurios()` → `IDynamicStackHandler` into `IndexedAccessoryBridge` groups. Slot ids encode as `curios:<type>/<index>` (`SlotId.indexed` / `parseIndexed`).
- ✅ **`AccessoriesBridge`** (1.21.x only, Accessories 1.1 / 1.2) — adapts `AccessoriesCapability.getOptionally(Player)` → `AccessoriesContainer.getAccessories()` the same way. Displaced items, and saved accessories whose slot or mod is gone, return to the main inventory or drop (never silently deleted); that rule lives in `LoadoutService`.
- ✅ **Rename UX** — `LockerScreen` renders an `EditBox` per row; Enter or focus-out sends a RENAME action; auto-named "Loadout N" if blank on save.
- ✅ **GUI wired end-to-end** — `LockerScreen` holds the latest `LockerData` from `SyncLockerPacket`; per-row state (populated vs. empty) drives button enable/disable; in-progress edits aren't clobbered by sync events.
- ✅ `BlockEntity.data()` returns `Optional<LockerData>`; callers handle empty rather than risking NPE.
- ✅ **MOVE semantics for save/load** (0.1.0-alpha.3) — Save physically takes gear off the player and writes it to the slot; Load installs the saved items on the player and clears the slot. Loadouts are one-shot in this sense: load empties the slot, save again to refill. Replaces the earlier copy-snapshot behavior that allowed item duplication.
- ✅ **MERGE on apply** — only slots named in the saved loadout are touched on Load; untouched player slots keep their existing gear. Items displaced from touched slots return to the player's main inventory or drop on the floor.
- ✅ **`SlotStore.clear(player, slot)`** — Save uses this to empty each captured slot. The service already holds the snapshot, so cleared items are not returned to inventory.
- ✅ **Save-onto-populated and Delete are confirm-gated** — button label flips to `Confirm?` / `?` for 2 s; second click commits, otherwise reverts.
- ✅ **Public/Private access toggle** in the GUI, visible only to the owner. `ChangeAccessPacket` validated server-side via `AccessPolicy.canModifyAccess`.
- ✅ **Empty saves are rejected** ("Nothing to save..." action-bar message).
- ✅ **Locker carries loadouts through break + replace** via `DataComponents.CUSTOM_DATA` under key `lockers:saved_locker_data`. New placer becomes owner; saved slots survive. Middle-click pick-block also copies the data on creative.
- ⚠️ **26.1.2 GUI is a placeholder.** `neoforge-26.1.2/.../client/LockerScreen` opens blank (26.1's `GuiGraphicsExtractor` rewrite); server-side block, persistence, networking and Curios work. Accessories is unavailable on 26.1.2 until Wisp Forest publishes a build.
- ⚠️ **DataGen is not active.** Recipes, models, loot, and blockstates live as static JSON under `common-resources/`. If the set grows, wire `GatherDataEvent` in each module and delete the static copies.
- ⚠️ **GUI textures not authored.** `LockerScreen` draws a plain dark rectangle — `textures/gui/locker.png` is referenced but not shipped; the plain fill fallback is acceptable for alpha.
- ⚠️ **GameTest job remains gated** (`if: false`). `LockerPlacementGameTest` (`@PrefixGameTestTemplate(false)`, `template = "empty_3x3"`) compiles and is discovered, and the server boots on 1.21.1 and 1.21.4. It fails with `Missing test structure: lockers:empty_3x3` because no structure has been authored. Fix: author `data/lockers/structure/empty_3x3.nbt` (1.21 uses the singular `structure/`), e.g. by saving a 3×3 air structure block in `runClient`. Then confirm it loads on both versions and remove `if: false`.

## Manual verification (required before tagging a release)

Automated coverage in `common` + the CI build matrix catch logic and compile regressions, but the client-facing save/load/GUI flow cannot be exercised from the CLI. Before tagging:

```sh
./gradlew :neoforge-1.21.1:runClient
# in-game:
#   /give @s minecraft:iron_chestplate
#   /give @s minecraft:diamond_helmet
#   (equip them)
#   /give @s lockers:locker
#   place the locker, right-click it
#   click [Save] on Slot 1 — expect overlay "Saved loadout 'Loadout 1'."
#   remove armor (drop it or /clear @s)
#   right-click the locker again, click [Load] on Slot 1 — expect armor restored
#   click [X] on Slot 1 — expect slot to go back to "Empty"
#   try to access with a second player (/op second; /deop self) — expect "This locker belongs to someone else."
#   break the locker, re-place it, verify saved loadouts survived (new placer becomes owner)
# repeat with :neoforge-1.21.4:runClient
# 26.1.2: GUI is a blank stub — only check that the screen opens without crashing
```

If this flow works end-to-end on both 1.21.x versions, bump `mod_version`, add the `CHANGELOG.md` section, tag `v<mod_version>` and let the release workflow publish.

### Smoke-test the published jar (NOT just `runClient`)

`runClient` builds a multi-module classpath that masks packaging bugs. Before
tagging any release, ALSO drop the *built* jar into a real launcher (PrismLauncher
or stock NeoForge installer):

```sh
./gradlew :neoforge-1.21.1:build
cp neoforge-1.21.1/build/libs/lockers-*+1.21.1.jar  ~/.../mods/
# launch the instance; if it crashes with NoClassDefFoundError on a
# com.targetedentropy.lockers.common.* class, the common module's classes
# are missing from the jar (see commit 269c8b7 for the fix).
```

This guard caught a real bug in the v0.1.0-alpha.1 build where
`implementation(project(":common"))` had been used without merging
common's output into the per-version jar.
