#!/usr/bin/env python3
"""End-to-end check of one module in a real (headless) client.

Starts the module's dev server (flat world, RCON on) and its dev client
under Xvfb, joined to that server as an op called Tester. Then, the way a
player would:

  1. equip an iron chestplate and a diamond helmet, get a Locker;
  2. right-click to place it, right-click again to open it;
  3. click Save on row 1: both armor pieces must leave the player;
  4. click Load on row 1: both must come back.

Armor is checked through RCON with `execute if items`; screenshots of each
step go to <module>/build/gui-e2e/. Exit status 0 on success.

    scripts/gui-e2e.py fabric-1.21.1 [slot]

`slot` (default 0) offsets the X display and ports, so several runs can go
at once. Needs Xvfb, xdotool and ImageMagick's `import`.
"""
import hashlib
import os
import shutil
import signal
import socket
import struct
import subprocess
import sys
import time
import uuid
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
PLAYER = "Tester"
SLOT = int(sys.argv[2]) if len(sys.argv) > 2 else 0
SERVER_PORT = 25565 + 100 * SLOT
RCON_PORT = 25575 + 100 * SLOT
RCON_PASSWORD = "lockers-e2e"
GUI_SCALE = 2
# LockerPanel layout (gui-scaled pixels): panel size, row 1's Save/Load centres.
PANEL_W, PANEL_H = 256, 184
SAVE_X, LOAD_X, ROW1_Y = 256 - 132 + 25, 256 - 76 + 25, 24 + 10


def offline_uuid(name: str) -> str:
    """Java's UUID.nameUUIDFromBytes("OfflinePlayer:" + name)."""
    h = bytearray(hashlib.md5(("OfflinePlayer:" + name).encode()).digest())
    h[6] = (h[6] & 0x0F) | 0x30
    h[8] = (h[8] & 0x3F) | 0x80
    return str(uuid.UUID(bytes=bytes(h)))


class Rcon:
    def __init__(self, port: int, password: str):
        self.sock = socket.create_connection(("127.0.0.1", port), timeout=10)
        self.req = 0
        self._send(3, password)
        self._recv()

    def _send(self, kind: int, body: str):
        self.req += 1
        data = struct.pack("<ii", self.req, kind) + body.encode() + b"\x00\x00"
        self.sock.sendall(struct.pack("<i", len(data)) + data)

    def _recv(self) -> str:
        (length,) = struct.unpack("<i", self._read(4))
        data = self._read(length)
        return data[8:-2].decode(errors="replace")

    def _read(self, n: int) -> bytes:
        buf = b""
        while len(buf) < n:
            chunk = self.sock.recv(n - len(buf))
            if not chunk:
                raise ConnectionError("RCON closed")
            buf += chunk
        return buf

    def cmd(self, command: str) -> str:
        self._send(2, command)
        out = self._recv()
        print(f"  rcon> {command}\n        {out}")
        return out


def wait_for(predicate, timeout: float, what: str, interval: float = 1.0):
    end = time.time() + timeout
    while time.time() < end:
        if predicate():
            return
        time.sleep(interval)
    raise TimeoutError(f"timed out waiting for {what}")


def log_has(path: Path, text: str) -> bool:
    return path.exists() and text in path.read_text(errors="replace")


def main() -> int:
    module = sys.argv[1]
    mod_dir = ROOT / module
    server_dir = mod_dir / "run" / "server"
    client_dir = mod_dir / "run" / "client"
    shots = mod_dir / "build" / "gui-e2e"
    shutil.rmtree(shots, ignore_errors=True)
    shots.mkdir(parents=True)

    # --- server: flat, peaceful, RCON, Tester is op -------------------------
    server_dir.mkdir(parents=True, exist_ok=True)
    shutil.rmtree(server_dir / "world", ignore_errors=True)
    (server_dir / "logs" / "latest.log").unlink(missing_ok=True)
    (server_dir / "eula.txt").write_text("eula=true\n")
    (server_dir / "server.properties").write_text("\n".join([
        r"level-type=minecraft\:flat", "online-mode=false", "spawn-protection=0",
        "difficulty=peaceful", "gamemode=survival", "view-distance=4",
        "simulation-distance=4", f"server-port={SERVER_PORT}", "enable-rcon=true", f"rcon.port={RCON_PORT}",
        f"rcon.password={RCON_PASSWORD}", "spawn-monsters=false", "",
    ]))
    (server_dir / "ops.json").write_text(
        f'[{{"uuid":"{offline_uuid(PLAYER)}","name":"{PLAYER}","level":4,"bypassesPlayerLimit":false}}]')

    # --- client: skip first-run screens, fixed GUI scale --------------------
    client_dir.mkdir(parents=True, exist_ok=True)
    (client_dir / "logs" / "latest.log").unlink(missing_ok=True)
    (client_dir / "options.txt").write_text("\n".join([
        "onboardAccessibility:false", f"guiScale:{GUI_SCALE}", "pauseOnLostFocus:false",
        "renderDistance:2", "simulationDistance:5", "soundCategory_master:0.0",
        "skipMultiplayerWarning:true", "joinedFirstServer:true", "tutorialStep:none",
        "narrator:0", "fullscreen:false", "maxFps:30", "",
    ]))

    # NeoForge's GL loading window needs a GLX visual Xvfb's Mesa may lack (26.3+
    # asks for sRGB); the game itself falls back to Vulkan, the early window can't.
    (client_dir / "config").mkdir(exist_ok=True)
    (client_dir / "config" / "fml.toml").write_text("earlyWindowControl = false\n")

    display = f":{97 - SLOT}"
    procs = []
    env = dict(os.environ, DISPLAY=display)
    try:
        procs.append(subprocess.Popen(["Xvfb", display, "-screen", "0", "1280x720x24", "-nolisten", "tcp"],
                                      stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL))
        time.sleep(2)

        server_log = server_dir / "logs" / "latest.log"
        server_out = open(mod_dir / "build" / "gui-e2e" / "server.out", "w")
        procs.append(subprocess.Popen(
            [str(ROOT / "gradlew"), "-p", str(ROOT), f":{module}:runServer", "--console=plain"],
            stdout=server_out, stderr=subprocess.STDOUT, start_new_session=True))
        print("waiting for server...")
        wait_for(lambda: log_has(server_log, "Done ("), 900, "server start")
        wait_for(lambda: log_has(server_log, "RCON running"), 60, "RCON")
        rcon = Rcon(RCON_PORT, RCON_PASSWORD)

        client_out = open(mod_dir / "build" / "gui-e2e" / "client.out", "w")
        procs.append(subprocess.Popen(
            [str(ROOT / "gradlew"), "-p", str(ROOT), f":{module}:runClient", "--console=plain",
             f"-Plockers.clientArgs=--username {PLAYER} --quickPlayMultiplayer localhost:{SERVER_PORT}"],
            stdout=client_out, stderr=subprocess.STDOUT, env=env, start_new_session=True))
        print("waiting for client to join...")
        wait_for(lambda: log_has(server_log, f"{PLAYER} joined the game"), 900, "client join")
        time.sleep(15)  # chunks, first frames

        def xdo(*args) -> str:
            return subprocess.run(["xdotool", *args], env=env, capture_output=True, text=True).stdout.strip()

        def shot(name: str):
            subprocess.run(["import", "-window", "root", str(shots / f"{name}.png")], env=env)

        def geometry(w: str):
            geo = dict(line.strip().split(": ", 1) for line in xdo("getwindowgeometry", w).splitlines()[1:])
            x, y = (int(v) for v in geo["Position"].split(" ")[0].split(","))
            width, height = (int(v) for v in geo["Geometry"].split("x"))
            return x, y, width, height

        # By title; SDL-era clients (26.3+) may not set one, so else the largest visible window.
        wins = [w for w in xdo("search", "--onlyvisible", "--name", "Minecraft").split("\n") if w]
        if not wins:
            wins = sorted((w for w in xdo("search", "--onlyvisible", "--name", "").split("\n") if w),
                          key=lambda w: geometry(w)[2] * geometry(w)[3], reverse=True)
        if not wins:
            raise RuntimeError("no Minecraft window")
        win = wins[0]
        wx, wy, ww, wh = geometry(win)
        print(f"window {win} at {wx},{wy} size {ww}x{wh}")
        xdo("mousemove", str(wx + ww // 2), str(wy + wh // 2))

        def click(gui_x: int, gui_y: int, button: int = 1):
            xdo("mousemove", str(wx + gui_x * GUI_SCALE), str(wy + gui_y * GUI_SCALE))
            time.sleep(0.3)
            xdo("click", str(button))
            time.sleep(1.5)

        rcon.cmd(f"clear {PLAYER}")
        rcon.cmd(f"item replace entity {PLAYER} armor.chest with minecraft:iron_chestplate")
        rcon.cmd(f"item replace entity {PLAYER} armor.head with minecraft:diamond_helmet")
        rcon.cmd(f"give {PLAYER} lockers:locker")
        rcon.cmd(f"execute as {PLAYER} at @s run tp @s ~ ~ ~ 0 55")
        time.sleep(2)
        xdo("key", "1")
        shot("1-ready")

        xdo("click", "3")  # place
        time.sleep(2)
        placed = "Test failed" in rcon.cmd(f"execute if items entity {PLAYER} weapon.mainhand lockers:locker")
        shot("2-placed")
        if not placed:
            raise AssertionError("Locker was not placed")

        xdo("click", "3")  # open
        time.sleep(3)
        shot("3-open")

        sw, sh = ww // GUI_SCALE, wh // GUI_SCALE
        left, top = (sw - PANEL_W) // 2, (sh - PANEL_H) // 2
        click(left + SAVE_X, top + ROW1_Y)
        shot("4-saved")
        saved = all("Test failed" in rcon.cmd(f"execute if items entity {PLAYER} armor.{s} *")
                    for s in ("chest", "head"))
        if not saved:
            raise AssertionError("Save did not take the armor off")

        click(left + LOAD_X, top + ROW1_Y)
        shot("5-loaded")
        loaded = ("Test passed" in rcon.cmd(f"execute if items entity {PLAYER} armor.chest minecraft:iron_chestplate")
                  and "Test passed" in rcon.cmd(f"execute if items entity {PLAYER} armor.head minecraft:diamond_helmet"))
        if not loaded:
            raise AssertionError("Load did not put the armor back")

        print(f"PASS {module}: placed, opened, saved and loaded a loadout through the GUI")
        rcon.cmd("stop")
        return 0
    except Exception as e:  # noqa: BLE001 - report any failure the same way
        print(f"FAIL {module}: {e}")
        return 1
    finally:
        for p in reversed(procs):
            try:
                os.killpg(p.pid, signal.SIGTERM) if p.args[0] != "Xvfb" else p.terminate()
            except (ProcessLookupError, PermissionError):
                pass
        subprocess.run(["pkill", "-f", str(mod_dir / "run")], capture_output=True)


if __name__ == "__main__":
    sys.exit(main())
