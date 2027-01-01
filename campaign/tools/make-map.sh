#!/usr/bin/env bash
# The finished map: a world of seed 3220 in which every place of the campaign stands (docs/campaign/MAP.md).
#   bash campaign/tools/make-map.sh          makes it, or goes on with it, ten minutes a game, until it is done
#   bash campaign/tools/make-map.sh new      from the beginning (throws the map in campaign/run/map away)
#   bash campaign/tools/make-map.sh again emptyfold madder   only these places from their bare land on, after their builders were changed
# MODS=<folder with mods and config of the terrain mods>: where they are copied from, if campaign/run/map has none yet.
# The map: campaign/run/map/world. What was done and how long it took: campaign/run/map/progress.txt. Ends with 1 if it failed.
cd "$(git rev-parse --show-toplevel)" || exit 1
run="campaign/run/map"; mkdir -p "$run"
from="${MODS:-campaign/run/land}"
if ! ls "$run/mods/"*.jar >/dev/null 2>&1; then
  [ -d "$from/mods" ] && [ -d "$from/config" ] || { echo "no terrain mods in $from: say where with MODS="; exit 1; }
  cp -r "$from/mods" "$from/config" "$run/" || exit 1
fi
# too long a path for git on Windows: without it the land is another one
far="hollowcrown/src/main/resources/resourcepacks/height/terrain_tectonic_terralith/data/minecraft/worldgen/density_function/overworld/noise_router/initial_density_without_jaggedness.json"
[ -s "$far" ] || git -c core.longpaths=true checkout -- "$far" || exit 1
# the rivers of a stretch of land take a minute or two to plan: what is planned is kept, it depends on seed and mods alone
if [ "$1" = new ]; then
  rm -rf "$run/rivers"; [ -d "$run/world/streamsreflowing" ] && mv "$run/world/streamsreflowing" "$run/rivers"
  rm -rf "$run/world" "$run/progress.txt" "$run/spots.txt" "$run"/make-*.txt
  [ -d "$run/rivers" ] && mkdir -p "$run/world" && mv "$run/rivers" "$run/world/streamsreflowing"
fi
if [ "$1" = again ]; then shift; for place in "$@"; do # from their bare land on; the camp lies in the same files as the land of the ending, so for that one: new
  case "$place" in
    threescore) x="-61 -56" z="-9 -5" data="town pit" ;;
    emptyfold) x="-51 -48" z="0 4" data="chapter2" ;;
    madder) x="-39 -36" z="-5 -2" data="madder" ;;
    yard) x="-28 -24" z="0 3" data="yard" ;;
    ending) x="1 0" z="1 0" data="" ;; # nothing is taken away: what land is missing is added
    *) echo "again threescore, emptyfold, madder, yard or ending"; exit 1 ;;
  esac
  for folder in region entities poi; do for a in $(seq $x); do for b in $(seq $z); do rm -f "$run/world/$folder/r.$a.$b.mca"; done; done; done
  for one in $data; do rm -f "$run/world/data/hunter_campaign_$one.dat"; done
  sed -i "/^land:$place /d; /^built:$place\$/d; /^note:[a-z]* $place /d" "$run/progress.txt"
done; fi
bash campaign/tools/compile.sh || exit 1
for n in $(seq 1 20); do
  log="$run/make-$n.txt"
  LIMIT=25m NEED=6 bash hollowcrown/tools/test-game.sh :campaign:runMapServer -Pminutes="${MINUTES:-10}" > "$log" 2>&1
  grep "\[map\]" "$log" | sed 's/.*\[map\] //'
  if grep -q "\[map\] DONE" "$log"; then du -sh "$run/world"; exit 0; fi
  grep -q "\[map\] PAUSED" "$log" && ! grep -q "\[map\] FAILED" "$log" || { echo "the map is not done, see $log"; exit 1; }
done
exit 1
