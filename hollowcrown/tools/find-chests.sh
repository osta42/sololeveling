#!/usr/bin/env bash
# Names free spots for new Citadel chests (see ChestFinder.java); the list is in hollowcrown/run/find-chests.log.
#   bash hollowcrown/tools/find-chests.sh [a list of spots to check, such as hollowcrown/tools/new-chests.txt]
cd "$(git rev-parse --show-toplevel)"
to=hollowcrown/src/main/java/com/hollowcrown/ChestFinder.java
trap 'rm -f "$to"' EXIT
cp hollowcrown/tools/ChestFinder.java "$to"
mkdir -p hollowcrown/run
JAVA_TOOL_OPTIONS="-Dhollowcrown.findchests=true ${1:+-Dhollowcrown.newchests=../../../$1}" bash hollowcrown/tools/test-game.sh :hollowcrown:runProofServer -Psites=none > hollowcrown/run/find-chests.log 2>&1
grep "chest finder\]\|error:" hollowcrown/run/find-chests.log | sed 's/.*chest finder\] //'
