#!/usr/bin/env bash
# Runs one Gradle game task while holding the lock every session shares, so only one test game runs on this PC.
#   bash hollowcrown/tools/test-game.sh :hollowcrown:runPackShotsClient -Ponly=citadel -PpackDir="C:/Users/kitsc/custom mods/sololeveling/hollowcrown/run/pack"
# Waits its turn (start it in the background), moves the window to the second monitor, frees the lock at the end.
lock="$(git rev-parse --path-format=absolute --git-common-dir)/test-game.lock"
here="$(cd "$(dirname "$0")" && pwd)"
until mkdir "$lock" 2>/dev/null; do
  # a lock whose owner's process is gone is stale
  owner="$(cat "$lock/pid" 2>/dev/null)"
  if [ -n "$owner" ] && ! kill -0 "$owner" 2>/dev/null; then
    [ "$(cat "$lock/pid" 2>/dev/null)" = "$owner" ] && rm -f "$lock/pid" "$lock/who" && rmdir "$lock" 2>/dev/null
    continue
  fi
  sleep 5
done
echo $$ > "$lock/pid"; echo "$(git branch --show-current) $* $(date +%H:%M)" > "$lock/who"
trap 'rm -f "$lock/pid" "$lock/who"; rmdir "$lock" 2>/dev/null; [ -n "$mover" ] && kill "$mover" 2>/dev/null' EXIT
case "$*" in *Client*) powershell -NoProfile -ExecutionPolicy Bypass -File "$here/move-window.ps1" -Seconds 900 >/dev/null 2>&1 & mover=$! ;; esac
gradle="$(ls -d "$HOME"/.gradle/wrapper/dists/gradle-9.2.1-bin/*/gradle-9.2.1/bin/gradle | head -1)"
"$gradle" --offline "$@"
