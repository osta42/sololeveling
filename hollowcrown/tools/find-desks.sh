#!/usr/bin/env bash
# Names lecterns and free, well-seen spots for the story's pieces: in the Citadel's rooms (DeskFinder.java), or with "sites" at
# the camps and in the ash (SiteFinder.java). The whole log is in hollowcrown/run/find-desks.log
#   bash hollowcrown/tools/find-desks.sh [sites]
cd "$(git rev-parse --show-toplevel)"
if [ "$1" = sites ]; then name=SiteFinder; else name=DeskFinder; fi
to=hollowcrown/src/main/java/com/hollowcrown/$name.java
trap 'rm -f "$to"' EXIT
cp hollowcrown/tools/$name.java "$to"
mkdir -p hollowcrown/run
JAVA_TOOL_OPTIONS="-Dhollowcrown.finddesks=true -Dhollowcrown.findsites=true" bash hollowcrown/tools/test-game.sh :hollowcrown:runProofServer -Psites=none > hollowcrown/run/find-desks.log 2>&1
grep "[ks]* finder\]\|error:" hollowcrown/run/find-desks.log | sed 's/.*\(desk\|site\) finder\] //'
