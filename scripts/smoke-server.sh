#!/usr/bin/env bash
# Boot a module's dev server, wait until the world is loaded, then stop it.
# Passes when the server reaches "Done", Lockers logged its startup line and
# the log has no ERROR lines or exceptions mentioning lockers.
#
#   scripts/smoke-server.sh neoforge-1.21.1 [timeout-seconds]
set -euo pipefail

module="$1"
timeout="${2:-600}"
root="$(cd "$(dirname "$0")/.." && pwd)"
run="$root/$module/run/server"
log="$run/logs/latest.log"
out="$root/$module/build/smoke-server.out"

mkdir -p "$run" "$(dirname "$out")"
echo "eula=true" > "$run/eula.txt"
# A small flat world keeps startup quick.
cat > "$run/server.properties" <<'EOF'
level-type=minecraft\:flat
online-mode=false
spawn-protection=0
view-distance=4
simulation-distance=4
EOF
rm -rf "$run/world" "$log"

"$root/gradlew" -p "$root" ":$module:runServer" --console=plain > "$out" 2>&1 &
gradle_pid=$!

status=1
for _ in $(seq "$timeout"); do
    if [[ -f "$log" ]] && grep -q 'Done (' "$log"; then status=0; break; fi
    if ! kill -0 "$gradle_pid" 2>/dev/null; then break; fi
    sleep 1
done

kill "$gradle_pid" 2>/dev/null || true
wait "$gradle_pid" 2>/dev/null || true
# The server JVM is a child of the Gradle daemon; make sure it is gone.
pkill -f "$run" 2>/dev/null || true

if [[ $status -ne 0 ]]; then
    echo "FAIL $module: server did not finish starting (see $out and $log)"
    tail -40 "$out"
    exit 1
fi
if ! grep -q '\[lockers\] .* loader, accessory bridge' "$log"; then
    echo "FAIL $module: Lockers did not initialise"
    exit 1
fi
if grep -nE '/ERROR\]|Exception' "$log" | grep -i 'lockers'; then
    echo "FAIL $module: errors mentioning lockers in $log"
    exit 1
fi
echo "PASS $module: $(grep -o '\[lockers\] .*' "$log" | head -1)"
