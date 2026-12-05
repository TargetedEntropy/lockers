#!/usr/bin/env bash
# Boot a real (non-dev) server with only the built jar in mods/, the way a
# player installs it: catches packaging bugs the dev runs hide, such as
# missing `common` classes or a bad fabric.mod.json / neoforge.mods.toml.
# PASS when the server finishes starting, Lockers logged its startup line and
# nothing mentioning lockers was logged as an error.
#
#   ./gradlew :fabric-1.21.1:build && scripts/smoke-jar.sh fabric-1.21.1 [timeout-seconds]
#
# EXTRA_MODS="<url> ..." downloads more mods into mods/ (e.g. Curios), and
# EXPECT_BRIDGE=curios fails the run unless that accessory bridge was chosen.
#
# Downloads the loader's server installer (and Fabric API) into
# build/smoke-jar/. Uses port 25601.
set -euo pipefail

module="$1"
timeout="${2:-600}"
loader="${module%%-*}"
mc="${module#*-}"
key="${mc//./_}"
root="$(cd "$(dirname "$0")/.." && pwd)"
prop() { grep "^$1=" "$root/gradle.properties" | cut -d= -f2- || true; }

java_version="$(prop "java_version_$key")"
java_version="${java_version:-21}"
java="/usr/lib/jvm/java-$java_version-openjdk-amd64/bin/java"
[[ -x "$java" ]] || java="$(command -v java)"

jar="$root/$module/build/libs/lockers-$loader-$(prop mod_version)+$mc.jar"
[[ -f "$jar" ]] || { echo "FAIL $module: no $jar; run ./gradlew :$module:build first"; exit 1; }

dir="$root/$module/build/smoke-jar"
rm -rf "$dir/world" "$dir/mods" "$dir/logs" "$dir/config"
mkdir -p "$dir/mods"
cd "$dir"
echo "eula=true" > eula.txt
cat > server.properties <<'EOF'
level-type=minecraft\:flat
online-mode=false
server-port=25601
view-distance=4
simulation-distance=4
EOF
cp "$jar" mods/
for url in ${EXTRA_MODS:-}; do
    curl -fsSL -o "mods/$(basename "$url")" "$url"
done

case "$loader" in
fabric)
    fabric_api="$(prop "fabric_api_version_$key")"
    loader_version="$(prop fabric_loader_version)"
    installer="$(curl -fsS https://meta.fabricmc.net/v2/versions/installer | grep -o '"version": *"[^"]*"' | head -1 | cut -d'"' -f4)"
    [[ -f server.jar ]] || curl -fsSL -o server.jar \
        "https://meta.fabricmc.net/v2/versions/loader/$mc/$loader_version/$installer/server/jar"
    curl -fsSL -o "mods/fabric-api-$fabric_api.jar" \
        "https://maven.fabricmc.net/net/fabricmc/fabric-api/fabric-api/$fabric_api/fabric-api-$fabric_api.jar"
    cmd=("$java" -Xmx2G -jar server.jar nogui)
    ;;
neoforge)
    neoforge="$(prop "neoforge_version_$key")"
    if [[ ! -f run.sh ]]; then
        curl -fsSL -o installer.jar \
            "https://maven.neoforged.net/releases/net/neoforged/neoforge/$neoforge/neoforge-$neoforge-installer.jar"
        "$java" -jar installer.jar --installServer . > installer.log 2>&1
    fi
    cmd=(env "JAVA=$java" bash -c "PATH=$(dirname "$java"):\$PATH ./run.sh nogui")
    ;;
*)
    echo "unknown loader $loader"; exit 2 ;;
esac

# Own process group, so stopping it also stops the JVM that run.sh starts.
setsid "${cmd[@]}" > console.log 2>&1 < /dev/null &
pid=$!
status=1
for _ in $(seq "$timeout"); do
    if grep -q 'Done (' console.log 2>/dev/null; then status=0; break; fi
    kill -0 "$pid" 2>/dev/null || break
    sleep 1
done
kill -- "-$pid" 2>/dev/null || true
wait "$pid" 2>/dev/null || true

if [[ $status -ne 0 ]]; then
    echo "FAIL $module: server did not finish starting (see $dir/console.log)"
    tail -30 console.log
    exit 1
fi
if ! grep -q '\[lockers\] .* loader, accessory bridge' console.log; then
    echo "FAIL $module: Lockers did not initialise (see $dir/console.log)"
    exit 1
fi
if [[ -n "${EXPECT_BRIDGE:-}" ]] && ! grep -q "accessory bridge: $EXPECT_BRIDGE" console.log; then
    echo "FAIL $module: expected accessory bridge $EXPECT_BRIDGE; got: $(grep -o 'accessory bridge: .*' console.log)"
    exit 1
fi
if grep -nE '/ERROR\]|Exception' console.log | grep -i 'lockers'; then
    echo "FAIL $module: errors mentioning lockers in $dir/console.log"
    exit 1
fi
echo "PASS $module (jar): $(grep -o '\[lockers\] .*' console.log | head -1)"
