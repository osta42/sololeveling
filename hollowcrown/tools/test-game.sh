#!/usr/bin/env bash
# Runs one Gradle game task in a slot every session on this PC shares: at most two test games at once, at most one of
# them the whole pack. Waits its turn, so always start it in the background. Moves the window to the second monitor.
#   bash hollowcrown/tools/test-game.sh :hollowcrown:runShotsClient -Pviews=hollowcrown/run/views.txt -Pwait=300
#   bash hollowcrown/tools/test-game.sh :hollowcrown:runPackShotsClient -Pviews=... "-PpackDir=C:/Users/kitsc/custom mods/sololeveling/hollowcrown/run/pack"
common="$(git rev-parse --path-format=absolute --git-common-dir)"
here="$(cd "$(dirname "$0")" && pwd)"
case "$*" in *Pack*) slots="a" ;; *) slots="b a" ;; esac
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
trap 'rm -f "$lock/pid" "$lock/who"; rmdir "$lock" 2>/dev/null; [ -n "$mover" ] && kill "$mover" 2>/dev/null' EXIT
case "$*" in *Client*) powershell -NoProfile -ExecutionPolicy Bypass -File "$here/move-window.ps1" -Seconds 900 >/dev/null 2>&1 & mover=$! ;; esac
gradle="$(ls -d "$HOME"/.gradle/wrapper/dists/gradle-9.2.1-bin/*/gradle-9.2.1/bin/gradle | head -1)"
"$gradle" --offline "$@"
