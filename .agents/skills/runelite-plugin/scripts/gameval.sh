#!/usr/bin/env bash
# Look up RuneLite gameval constants by name or value in the RuneLite version the build uses.
#
#   gameval.sh <Class> <pattern>   e.g. gameval.sh AnimationID snakeboss
#   gameval.sh <Class> <number>    e.g. gameval.sh NpcID 2042
#
# <Class> is a class in net.runelite.api.gameval (ItemID, NpcID, ObjectID, AnimationID,
# SpotanimID, VarbitID, VarPlayerID, InventoryID, InterfaceID, SpriteID, ...). Nested classes
# such as InterfaceID's per-interface components use '$': 'InterfaceID$Bankmain'.
# Needs a JDK on PATH (run through `devenv shell --`) and the RuneLite jars in the Gradle cache
# (run ./gradlew build once).
set -euo pipefail

if [ $# -ne 2 ]; then
	sed -n '2,11p' "$0" | sed 's/^# \{0,1\}//'
	exit 2
fi
class=$1
query=$2

root=$(git -C "$(dirname "$0")" rev-parse --show-toplevel)
version=$(sed -n 's/^runelite = "\(.*\)"/\1/p' "$root/gradle/libs.versions.toml")
jar=$(find "${GRADLE_USER_HOME:-$HOME/.gradle}/caches/modules-2" -name "runelite-api-$version.jar" -print -quit)
if [ -z "$jar" ]; then
	echo "runelite-api-$version.jar is not in the Gradle cache; run ./gradlew build first" >&2
	exit 1
fi

constants=$(javap -cp "$jar" -constants "net.runelite.api.gameval.$class" | grep 'static final')
if [[ $query =~ ^-?[0-9]+$ ]]; then
	grep -E "= $query;" <<<"$constants" || true
else
	grep -iE -- "$query" <<<"$constants" || true
fi
