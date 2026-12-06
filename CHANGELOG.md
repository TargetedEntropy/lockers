# Changelog

All notable changes to Lockers will be documented here. Format follows
[Keep a Changelog](https://keepachangelog.com/en/1.1.0/), versioning follows
[Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [0.3.0] — 2026-12-06

### Fixed

- Clicking a button in a Locker that another player just broke no longer
  disconnects you from the server.
- When two players have the same public Locker open, each one's screen now
  shows the other's changes.
- A Locker only acts on its own screen's buttons while you are in reach and
  allowed to use it, the same rule that keeps the screen open.

### Changed

- Network protocol version 3: clients and servers must both run this
  version.

## [0.3.0-alpha.1] — 2026-12-05

### Added

- **Fabric support.** Lockers now runs on Fabric (with Fabric API) as well
  as NeoForge. Same block, same GUI, same loadouts. On Fabric the settings
  are in `config/lockers.properties`.
- **More Minecraft versions.** Each of these now has a NeoForge and a Fabric
  build: 1.21.1, 1.21.4, 1.21.5, 1.21.8, 1.21.10, 1.21.11, 26.1.2, 26.2
  and 26.3.
- **Accessories on Fabric** (1.21.1 to 1.21.10, where Accessories has a
  release), and Curios on every NeoForge version.
- **The Locker screen works on Minecraft 26.x.** It was a blank placeholder
  on 26.1.2 before.
- `config/lockers-startup.toml` (NeoForge): `default_access` (whether new
  Lockers start private or public), `ops_bypass_ownership`, and
  `preferred_accessory_impl` (AUTO, CURIOS, ACCESSORIES or NONE). Changes
  apply after a restart.

### Fixed

- **The Locker can be crafted.** The recipe (8 iron ingots around a diamond)
  was in a folder Minecraft 1.21 no longer reads, so it never loaded.
- **The Locker item has its model on 1.21.4 and later** instead of the
  missing-texture cube.
- **Loading a loadout no longer deletes accessories that can't be equipped.**
  Before, if a loadout had Curios or Accessories items saved and the server
  had since removed that mod, switched to the other one, or no longer had
  the slot, loading the loadout threw those items away. They now go to your
  inventory (or drop at your feet if it's full).
- A Locker item whose saved data can't be read is still placed as an empty
  Locker, but the server log now records the full saved data so an admin
  can recover the gear.

### Changed

- Network protocol version 2: clients and servers must both run this
  version.

## [0.2.0-alpha.3] — 2026-11-27

### Fixed

- **Minecraft 26.1.2: the game no longer crashes on startup with Lockers
  installed.** The alpha.1 / alpha.2 builds for 26.1.2 failed to load
  ("Block id not set"). Please update if you're on 26.1.2.
- Release pages on CurseForge and Modrinth now list alpha builds as
  **alpha** rather than as stable releases.

### Changed

- Internal cleanup so all three Minecraft versions (1.21.1, 1.21.4, 26.1.2)
  run the same code for saving, loading and the Locker block. No gameplay
  changes intended; if a loadout behaves differently than it did in alpha.2,
  please report it.

## [0.2.0-alpha.2] — 2026-04-26

### Fixed

- Fixed a packaging bug that caused the v0.2.0-alpha.1 file to be rejected
  on CurseForge. The mod itself is unchanged — if you already have alpha.1
  installed locally, you don't need to update.

## [0.2.0-alpha.1] — 2026-04-26

Adds **Minecraft 26.1.2** support. The 1.21.1 and 1.21.4 builds from v0.1.0
continue to be supported and ship at parity.

### Heads up — alpha quality on 26.1.2

Mojang reset Minecraft's version numbering with 26.1.2 (no more `1.` prefix),
and most of the modding ecosystem is still catching up. In this release on
the 26.1.2 line:

- **The Locker GUI is a placeholder.** The window opens blank — Mojang
  rewrote the rendering pipeline and a follow-up release will catch up. You
  can still place a Locker, and saved loadouts persist correctly across
  world reloads, but you can't currently interact with them through the UI.
- **Accessories support is disabled** — Wisp Forest's library doesn't have
  a 26.1.2 build yet. Curios works.
- **For the fully-polished experience, stay on Minecraft 1.21.1 or 1.21.4.**
  Those builds are at v0.1.0 parity with full GUI, Curios, and Accessories.

### What's working on all three MC lines (1.21.1 / 1.21.4 / 26.1.2)

- Place a Locker, owner stamping, persistence across world reload
- The block carries its saved loadouts when broken and replaced (just like in v0.1.0)

## [0.1.0] — 2026-04-26

Initial public release. Inspired by the Locker block in the game **Rust**:
place a Locker, stash your kit, swap between up to 6 saved loadouts.

### Added

- **Locker block.** A 3-block-tall multiblock with custom front, side, and
  top textures by Calmingstorm. Crafts from 8 iron ingots + 1 diamond.
- **6 named loadout slots per Locker.** Type a name into each row in the
  GUI; defaults to "Loadout *N*" if you skip it.
- **Save** physically takes your armor and offhand off and stashes them in
  the selected slot. Overwriting a populated slot ejects the old contents
  to your inventory and requires a "Confirm?" click so you don't lose gear
  by accident.
- **Load** equips the saved gear; whatever you were wearing in those slots
  returns to your inventory (or drops on the floor if it's full — never
  silently deleted).
- **Delete** clears a slot. Two-click confirm so misclicks don't wipe a kit.
- **Curios + Accessories integration.** Saves and restores every accessory
  slot the same way it does armor and offhand. Auto-detects which library
  is installed; if both are, picks Curios by default. Server config option
  `preferred_accessory_impl` overrides.
- **Owner-only by default.** Other players see "This locker belongs to
  someone else." in the action bar and can't open the GUI. Owners can
  toggle a Locker public from the top-right of the GUI for shared bases on
  multiplayer servers.
- **Loadouts survive when the Locker is broken.** Pick the dropped item up,
  place it again somewhere else — your saved loadouts come along. Whoever
  places it becomes the new owner.

### Supported

- Minecraft **1.21.1** on NeoForge 21.1.228+
- Minecraft **1.21.4** on NeoForge 21.4.157+
- Curios (optional)
- Wisp Forest Accessories (optional)
- Java 21+

[0.2.0-alpha.2]: https://github.com/targetedentropy/lockers/releases/tag/v0.2.0-alpha.2
[0.2.0-alpha.1]: https://github.com/targetedentropy/lockers/releases/tag/v0.2.0-alpha.1
[0.1.0]: https://github.com/targetedentropy/lockers/releases/tag/v0.1.0
