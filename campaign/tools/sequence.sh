#!/usr/bin/env bash
# The chapters one after the other on a copy of the finished map (SequenceTest, docs/campaign/MAP.md). Make the map first: make-map.sh.
#   bash campaign/tools/sequence.sh            part 0 (the map and the arrivals), then 1 to 8, one hunter and one world handed on
#   bash campaign/tools/sequence.sh 0 3 5      these parts, each on a fresh copy, its hunter set at the chapter's beginning
#   bash campaign/tools/sequence.sh on 4 5 6   these parts, going on with the hunter and the world as the last part left them
# Logs: campaign/run/sequence-<part>.txt. Ends with 1 if a part failed.
cd "$(git rev-parse --show-toplevel)" || exit 1
map="campaign/run/map"; run="campaign/run/sequence"
[ -f "$map/world/level.dat" ] && [ -f "$map/spots.txt" ] || { echo "there is no finished map in $map: bash campaign/tools/make-map.sh"; exit 1; }
bash campaign/tools/compile.sh || exit 1
fresh() { # a file still held open by the last game: wait for it, never play on half a world
  for i in $(seq 1 30); do rm -rf "$run/world" "$run/hunter.nbt" 2>/dev/null; [ -e "$run/world" ] || break; sleep 2; done
  [ -e "$run/world" ] && { echo "cannot clear $run/world: something holds it"; exit 1; }
  mkdir -p "$run"; cp -r "$map/world" "$run/world" || exit 1
}
chain=""; [ $# -eq 0 ] && { set -- 0 1 2 3 4 5 6 7 8; chain=all; }; [ "$1" = on ] && { shift; chain=on; }
[ -d "$run/mods" ] || { mkdir -p "$run"; cp -r "$map/mods" "$map/config" "$run/"; }
bad=0
for part in "$@"; do
  case "$chain:$part" in on:*) ;; all:0 | all:1) fresh ;; all:*) [ -f "$run/hunter.nbt" ] || echo "part $part: nothing was handed over, it begins by itself" ;; *) fresh ;; esac
  log="campaign/run/sequence-$part.txt"
  LIMIT="${LIMIT:-6m}" NEED=6 bash hollowcrown/tools/test-game.sh :campaign:runSequenceServer -Ppart="$part" > "$log" 2>&1
  echo "part $part: $(grep -E "\[field sequence\] (PASSED|FAILED)" "$log" | tail -1 | sed 's/.*\[field sequence\] //')"
  grep -qE "\[field sequence\] PASSED" "$log" || { bad=1; [ "$chain" = all ] && ! grep -q "ok .*is played to its end" "$log" && fresh; # who did not get through is not handed on
    grep -qE "\[field sequence\] FAILED" "$log" || echo "   NO RESULT, see $log"; }
  grep -E "\[field (sequence|scenes real|chapter[2-5]|ending)\] (FAIL |arrival|played|jumped|the hunter died|a blow)" "$log" | sed -E 's/.*\[field ([a-z0-9 ]+)\]/   \1:/' | cut -c1-260
done
exit $bad
