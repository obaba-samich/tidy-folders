#!/usr/bin/env bash
# Releases a new version: scripts/release.sh 1.3.0
#
# 1. Checks the tree is clean and CHANGELOG.md has a "## 1.3.0" section.
# 2. Sets mod_version and builds every Minecraft version and loader.
# 3. Puts the new jar in your own game instance first, replacing the old one (see scripts/release.local below).
# 4. Commits the version, tags v1.3.0 and pushes. GitHub Actions (.github/workflows/publish.yml) then builds again,
#    makes the GitHub release and uploads every jar to Modrinth.
#
# --instance-only stops after step 3, to try a build in your instance without publishing it.
#
# scripts/release.local (not committed) holds your own settings, for example:
#   INSTANCE_MODS="$HOME/.local/share/PrismLauncher/instances/My Pack/minecraft/mods"
#   INSTANCE_TARGET=26.3-fabric
#   GRADLE_ARGS="-Porg.gradle.java.installations.paths=/path/to/jdk-25,/path/to/jdk-21"
set -euo pipefail
cd "$(dirname "$0")/.."

version="${1:-}"
instance_only=false
[ "${2:-}" = "--instance-only" ] && instance_only=true
if ! [[ "$version" =~ ^[0-9]+\.[0-9]+\.[0-9]+$ ]]; then
    echo "usage: scripts/release.sh <version, e.g. 1.3.0> [--instance-only]" >&2
    exit 1
fi

INSTANCE_MODS=""
INSTANCE_TARGET="26.3-fabric"
GRADLE_ARGS=""
[ -f scripts/release.local ] && . scripts/release.local

if [ "$instance_only" = false ]; then
    if [ -n "$(git status --porcelain)" ]; then
        echo "commit or stash your changes first" >&2
        exit 1
    fi
    if ! grep -q "^## $version\$" CHANGELOG.md; then
        echo "CHANGELOG.md needs a '## $version' section" >&2
        exit 1
    fi
    if git rev-parse -q --verify "refs/tags/v$version" > /dev/null; then
        echo "tag v$version already exists" >&2
        exit 1
    fi
fi

old_version="$(sed -n 's/^mod_version=//p' gradle.properties)"
sed -i "s/^mod_version=.*/mod_version=$version/" gradle.properties
mkdir -p build
echo "Building $version for every version and loader..."
nice -n 19 ./gradlew --no-daemon build --max-workers=2 $GRADLE_ARGS > build/release.log 2>&1 || {
    echo "build failed, see build/release.log" >&2
    sed -i "s/^mod_version=.*/mod_version=$old_version/" gradle.properties
    exit 1
}

# Your instance first
if [ -n "$INSTANCE_MODS" ]; then
    jar="versions/$INSTANCE_TARGET/build/libs/tidy-folders-$version+$INSTANCE_TARGET.jar"
    [ -f "$jar" ] || { echo "no $jar" >&2; exit 1; }
    [ -d "$INSTANCE_MODS" ] || { echo "no folder $INSTANCE_MODS" >&2; exit 1; }
    if pgrep -f -- "java.*$(dirname "$INSTANCE_MODS")" > /dev/null; then
        echo "note: the game seems to be running from that instance; restart it to load the new jar"
    fi
    find "$INSTANCE_MODS" -maxdepth 1 -name 'tidy-folders-*.jar' -delete
    cp "$jar" "$INSTANCE_MODS/"
    echo "Installed $(basename "$jar") in $INSTANCE_MODS"
else
    echo "No INSTANCE_MODS in scripts/release.local, so no instance was updated"
fi

if [ "$instance_only" = true ]; then
    sed -i "s/^mod_version=.*/mod_version=$old_version/" gradle.properties
    exit 0
fi

git commit -qm "Release $version" gradle.properties
git tag "v$version"
git push -q origin HEAD "v$version"
echo "Pushed v$version: GitHub Actions now makes the release and uploads to Modrinth."
echo "Watch it with: gh run watch \$(gh run list --workflow publish.yml --limit 1 --json databaseId --jq '.[0].databaseId')"
