#!/usr/bin/env bash
# The storm within the fog in the game. Start it in the background: it waits for a game slot.
#   bash hollowcrown/tools/fog-inside-shots.sh <file of steps>      (steps: see FogInsideShots.java)
# Pictures: hollowcrown/run/shots/screenshots/hc-fogin-*.png; frame rates: "[fog inside]" lines in run/shots/logs/latest.log.
# For shader packs put Iris, Sodium and the packs in hollowcrown/run/shots/{mods,shaderpacks} (copied from the owner's pack).
steps="$(cygpath -am "$1")"; cd "$(git rev-parse --show-toplevel)"
echo "fog-inside 3060 4 0 90 0" > hollowcrown/run/fog-inside-view.txt
HOLLOWCROWN_FOG_INSIDE="$steps" exec bash hollowcrown/tools/test-game.sh :hollowcrown:runShotsClient -Pviews=hollowcrown/run/fog-inside-view.txt -Pwait=9999999
