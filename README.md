# Lockers

A Minecraft mod for **NeoForge** and **Fabric** that mirrors the Locker
feature from the game **Rust**: place a Locker block, save up to
**6 loadouts** of armor + offhand (+ accessories), and instantly swap between
them.

- **Owner-only** access by default; the owner can make a Locker public, and
  operators can bypass ownership (configurable).
- Loadouts persist per-block across chunk unloads and server restarts, and
  travel with the Locker when you break and re-place it.
- **Curios** (NeoForge) and **Accessories** (NeoForge and Fabric) slots are
  saved and restored alongside armor and offhand, auto-detected. The config
  picks one if both are installed (`AUTO` / `CURIOS` / `ACCESSORIES` /
  `NONE`).
- Crafted from 8 iron ingots around a diamond.

## Supported versions

Every Minecraft version below has a NeoForge build and a Fabric build
(Fabric needs Fabric API).

| Minecraft | NeoForge | Fabric API | Java | Curios (NeoForge) | Accessories |
| --------- | -------- | ---------- | ---- | ----------------- | ----------- |
| 1.21.1    | 21.1     | 0.116+     | 21   | 9.x               | 1.1         |
| 1.21.4    | 21.4     | 0.119+     | 21   | 10.x              | 1.2         |
| 1.21.5    | 21.5     | 0.128+     | 21   | 11.x              | 1.3         |
| 1.21.8    | 21.8     | 0.136+     | 21   | 12.x              | 1.3         |
| 1.21.10   | 21.10    | 0.138+     | 21   | 13.x              | 1.4         |
| 1.21.11   | 21.11    | 0.141+     | 21   | 14.x              | —           |
| 26.1.2    | 26.1.2   | 0.155+     | 25   | 15.x              | —           |
| 26.2      | 26.2     | 0.161+     | 25   | 16.x              | —           |
| 26.3      | 26.3     | 0.169+     | 25   | 17.x              | —           |

"—": Accessories has no release for that Minecraft version yet.

## Configuration

Read once at startup; restart after editing.

- NeoForge: `config/lockers-startup.toml`
- Fabric: `config/lockers.properties`

| Key | Default | Meaning |
| --- | ------- | ------- |
| `default_access` | `OWNER_ONLY` | Access of a newly placed Locker (`OWNER_ONLY` or `PUBLIC`). |
| `ops_bypass_ownership` | `true` | Whether operators can use and reconfigure any Locker. |
| `preferred_accessory_impl` | `AUTO` | `AUTO`, `CURIOS`, `ACCESSORIES` or `NONE`. |

## Build

Each `<loader>-<mc version>` module builds one jar; all of them come from the
same sources under `shared/` (see [CLAUDE.md](CLAUDE.md) for the layout).

```
./gradlew build                               # every jar + common's tests
./gradlew :common:check                       # unit tests + 90% JaCoCo gate
./gradlew :fabric-1.21.1:build                # one jar: fabric-1.21.1/build/libs/
./gradlew :neoforge-26.3:runClient            # dev client
scripts/smoke-server.sh fabric-26.3           # boot a dev server with the mod
scripts/gui-e2e.py neoforge-1.21.10           # headless GUI test: place, open, save, load
```

## License

MIT — see [LICENSE](LICENSE).
