#!/usr/bin/env bash
# Runs one Gradle game task in a slot every session on this PC shares: at most two test games at once, at most one of
# them the whole pack. Waits its turn, so always start it in the background. Moves the window to the second monitor.
#   bash hollowcrown/tools/test-game.sh :hollowcrown:runShotsClient -Pviews=hollowcrown/run/views.txt -Pwait=300
#   bash hollowcrown/tools/test-game.sh :hollowcrown:runPackShotsClient -Pviews=... "-PpackDir=C:/Users/kitsc/custom mods/sololeveling/hollowcrown/run/pack"
common="$(git rev-parse --path-format=absolute --git-common-dir)"
here="$(cd "$(dirname "$0")" && pwd)"
# SLOTS="b c d e": more light games at once, only on the testing PC and only from folders of their own (tools/gates-lanes.sh)
case "$*" in *Pack*) slots="a" ;; *) slots="${SLOTS:-b a}" ;; esac
lock=""
while [ -z "$lock" ]; do
  for s in $slots; do
    try="$common/test-game-$s.lock"
    if mkdir "$try" 2>/dev/null; then lock="$try"; break; fi
    owner="$(cat "$try/pid" 2>/dev/null)"
    if [ -n "$owner" ] && ! kill -0 "$owner" 2>/dev/null; then rm -f "$try/pid" "$try/who"; rmdir "$try" 2>/dev/null; fi
  done
  [ -z "$lock" ] && sleep 5
done
echo $$ > "$lock/pid"; echo "$(git branch --show-current) $* $(date +%H:%M)" > "$lock/who"
trap 'back; rm -f "$lock/pid" "$lock/who"; rmdir "$lock" 2>/dev/null; [ -n "$mover" ] && kill "$mover" 2>/dev/null' EXIT
# JAR=<our jar>: put in the shared pack for this run only, in place of the Solo Leveling jar there, which comes back after
if [ -n "$JAR" ]; then
  for a in "$@"; do case "$a" in -PpackDir=*) pack="${a#-PpackDir=}/mods" ;; esac; done
  mkdir -p "$pack/../jar-aside"; mv "$pack"/solo-leveling-system-*.jar "$pack/../jar-aside/" 2>/dev/null; cp "$JAR" "$pack/"
fi
back() { [ -n "$JAR" ] && rm -f "$pack/$(basename "$JAR")" && mv "$pack"/../jar-aside/*.jar "$pack/" 2>/dev/null; }
# wait for free memory too (the owner may be playing): 14 GB for the whole pack, 6 GB for a light game, however long that takes
# what counts is what can still be claimed (commit), not only free RAM: on 2026-12-26 it was down to 0.5 GB with 4 GB of RAM free
# NEED=11: start the pack with less when nothing else will be started beside it (it takes about 10)
need=${NEED:-6}; case "$*" in *Pack*) need=${NEED:-14} ;; esac
while :; do
  free=$(powershell -NoProfile -c "[int][math]::Floor((Get-CimInstance Win32_OperatingSystem).FreeVirtualMemory/1MB)" 2>/dev/null | tr -d '\r')
  [ "${free:-99}" -ge $need ] && break
  sleep 20
done
# the owner plays (javaw; test games are java): no test game beside it, however long that takes (owner's rule)
while powershell -NoProfile -c "if (Get-Process javaw -ErrorAction SilentlyContinue) {exit 0} else {exit 1}"; do sleep 30; done
case "$*" in *Client*) powershell -NoProfile -ExecutionPolicy Bypass -File "$here/move-window.ps1" -Seconds 900 >/dev/null 2>&1 & mover=$! ;; esac
gradle="$(ls -d "$HOME"/.gradle/wrapper/dists/gradle-9.2.1-bin/*/gradle-9.2.1/bin/gradle | head -1)"
# a game that stands still must not hold its slot for hours, as two did on 2026-12-26: LIMIT=3h for a run that needs longer
timeout "${LIMIT:-60m}" "$gradle" --offline "$@"
code=$?; [ $code -eq 124 ] && echo "FAIL the game was still running after ${LIMIT:-60m} and was closed"
exit $code
