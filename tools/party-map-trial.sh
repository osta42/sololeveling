#!/usr/bin/env bash
# The tests of Solo Leveling: Party Map (partymap/), each with finished jars in the games' mods folders, as a player has them.
#   bash tools/party-map-trial.sh <check|no-xaero|two|all> [a Solo Leveling jar; without it: build/libs of this folder]
#   check:    a server without a screen: who is shown to whom, and whether Xaero's maps have been told; then the same without Xaero
#   no-xaero: a game with this mod and without Xaero's maps opens a world
#   two:      two connected games; only the host has the Party Map jar (GUEST=1: both have it)
# Pictures: partymap/run/host/screenshots, partymap/run/guest/screenshots. "two" counts as one test and takes 9 GB.
cd "$(git rev-parse --show-toplevel)" || exit 1
what=${1:-all}; solo=${2:-$(ls -t build/libs/solo-leveling-system-*.jar | head -1)}
run=partymap/run
gradle="$(ls -d "$HOME"/.gradle/wrapper/dists/gradle-9.2.1-bin/*/gradle-9.2.1/bin/gradle | head -1)"
mkdir -p "$run"
"$gradle" --offline -q :partymap:jar :partymap:trialClasses > "$run/build.log" 2>&1 || { grep -A3 "error:" "$run/build.log" | head -40; echo "FAIL it does not build"; exit 1; }
ours=$(ls -t partymap/build/libs/*.jar | head -1); echo "Solo Leveling: $solo ($(sha256sum < "$solo" | cut -c1-12)); Party Map: $ours"
# fill <folder> <jars>: exactly these jars in that game's mods folder
fill() { local to="${run:?}/${1:?}/mods"; shift; mkdir -p "$to"; rm -f "${to:?}"/*.jar; cp "$@" "$to/"; }
clean_bus() { mkdir -p partymap/run/bus; rm -f partymap/run/bus/*; }
say() { grep -a '\[party map' "$1" | sed 's/^.*\(\[party map[^]]*\]\)/\1/' | cut -c1-600; }
one() { NEED=${3:-5} bash hollowcrown/tools/test-game.sh ":partymap:run$1" > "$run/$2.log" 2>&1; say "$run/$2.log"
  grep -aE 'crash report|Game crashed' "$run/$2.log" | head -5
  grep -qa 'RESULT PASSED' "$run/$2.log" && echo "PASSED: $2" || echo "FAIL: $2"; }
case $what in check|all)
  fill check "$solo" "$ours" libs/xaero*.jar; one CheckServer check
  fill check "$solo" "$ours"; one CheckServer check-without-xaero;; esac
case $what in no-xaero|all) clean_bus; fill alone "$solo" "$ours"; one MapAloneClient alone 6;; esac
case $what in two|all)
  clean_bus; rm -f partymap/run/host/screenshots/*.png partymap/run/guest/screenshots/*.png
  fill host "$solo" "$ours" libs/xaero*.jar; fill guest "$solo" libs/xaero*.jar ${GUEST:+"$ours"}
  NEED=9 bash hollowcrown/tools/test-game.sh :partymap:runMapHostClient > "$run/host.log" 2>&1 & host=$!
  # both count as one test: the second game goes in beside the first without a slot of its own
  until grep -qa "Setting user\|BUILD" "$run/host.log"; do sleep 2; kill -0 $host 2>/dev/null || break; done
  powershell -NoProfile -ExecutionPolicy Bypass -File hollowcrown/tools/move-window.ps1 -Seconds 300 >/dev/null 2>&1 &
  timeout 40m "$gradle" --offline :partymap:runMapGuestClient > "$run/guest.log" 2>&1 & guest=$!
  wait $host; sleep 20
  kill -0 $guest 2>/dev/null && { touch "$run/bus/guest.cmd.9999"; echo "the guest's game is still up"; }
  wait $guest
  say "$run/host.log"; grep -aE 'crash report|Game crashed|cannot do it' "$run/host.log" "$run/guest.log" | head
  grep -qa 'RESULT PASSED' "$run/host.log" && echo "PASSED: two games" || echo "FAIL: two games";; esac
