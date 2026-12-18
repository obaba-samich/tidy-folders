#!/usr/bin/env bash
# Runs the in-game self-test for each target (e.g. 26.3-fabric 26.3-neoforge), headless and silent, in a throwaway
# game folder run/<target>. Prints PASS/FAIL per target; exits non-zero if any failed.
#   scripts/selftest.sh 26.3-fabric 26.3-forge
#   scripts/selftest.sh all
set -u
cd "$(dirname "$0")/.."
targets=("$@")
if [ "${targets[0]:-}" = all ]; then
    mapfile -t targets < <(sed -n 's/^ *"\([0-9.]*\)" to listOf(\(.*\)),/\1 \2/p' settings.gradle.kts \
        | while read -r mc loaders; do for l in $(echo "$loaders" | tr -d '",'); do echo "$mc-$l"; done; done)
fi
failed=0
for target in "${targets[@]}"; do
    dir="run/$target"
    # Start from a clean instance every time, keeping only what the game downloads
    rm -rf "$dir/saves" "$dir/resourcepacks" "$dir/config" "$dir/servers.dat" "$dir/servers.dat_old" "$dir"/organizable_* \
        "$dir/tidyfolders_backups" "$dir/tidyfolders-selftest.txt" "$dir/options.txt" "$dir/logs"
    mkdir -p "$dir"
    cp -r selftest/saves "$dir/saves"
    # No sound, no first-start screens
    printf 'onboardAccessibility:false\nsoundCategory_master:0.0\ntutorialStep:none\njoinedFirstServer:true\nskipMultiplayerWarning:true\n' > "$dir/options.txt"
    log="run/selftest-$target.log"
    # Fabric runs the built jar like a real install; NeoForge and Forge use their dev launch
    case "$target" in *-fabric) task=runProductionSelfTest ;; *) task=runClient ;; esac
    # No WAYLAND_DISPLAY: on a Wayland desktop GLFW would open a real window instead of using the hidden X server
    env -u WAYLAND_DISPLAY ALSOFT_DRIVERS=null timeout "${SELFTEST_TIMEOUT:-420}" nice -n 19 xvfb-run -a -s "-screen 0 1280x720x24" \
        ./gradlew --no-daemon --max-workers=2 ":$target:$task" -Ptidyfolders.selftest=true ${GRADLE_ARGS:-} > "$log" 2>&1
    if [ -f "$dir/tidyfolders-selftest.txt" ]; then
        result=$(cat "$dir/tidyfolders-selftest.txt")
    else
        result="FAIL: no result (see $log)"
    fi
    echo "$target: $result"
    case "$result" in PASS*) ;; *) failed=1 ;; esac
done
exit $failed
