#!/usr/bin/env bash
# Runs one heavy command (Gradle, a drawing tool) in a slot every session on this PC shares: at most four at once, and only
# while 5 GB of memory is free (it waits up to ten minutes for that).
#   bash hollowcrown/tools/slot.sh compile            the mod's own compile
#   bash hollowcrown/tools/slot.sh <any command ...>
common="$(git rev-parse --path-format=absolute --git-common-dir)"; lock=""
while [ -z "$lock" ]; do
  for s in 1 2 3 4; do
    try="$common/slot-$s.lock"
    if mkdir "$try" 2>/dev/null; then lock="$try"; echo $$ > "$lock/pid"; break; fi
    owner="$(cat "$try/pid" 2>/dev/null)"
    if [ -n "$owner" ] && ! kill -0 "$owner" 2>/dev/null; then rm -f "$try/pid"; rmdir "$try" 2>/dev/null; fi
  done
  [ -z "$lock" ] && sleep 2
done
trap 'rm -f "$lock/pid"; rmdir "$lock" 2>/dev/null' EXIT
for i in $(seq 1 120); do [ "$(awk '/MemFree/{print int($2/1048576)}' /proc/meminfo)" -ge 5 ] && break; sleep 5; done
if [ "$1" = compile ]; then
  "$(ls -d "$HOME"/.gradle/wrapper/dists/gradle-9.2.1-bin/*/gradle-9.2.1/bin/gradle | head -1)" --offline -q :hollowcrown:compileJava :hollowcrown:processResources
else "$@"; fi
