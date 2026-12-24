#!/usr/bin/env bash
# Compiles Solo Leveling, one session at a time: many floor sessions share this PC. Prints the errors, or "compiled".
cd "$(git rev-parse --show-toplevel)"
lock="$(git rev-parse --git-common-dir)/floor-compile.lock"
until mkdir "$lock" 2>/dev/null; do
  owner=$(cat "$lock/pid" 2>/dev/null)
  if [ -n "$owner" ] && ! kill -0 "$owner" 2>/dev/null; then rm -f "$lock/pid"; rmdir "$lock" 2>/dev/null; fi
  sleep 3
done
echo $$ > "$lock/pid"
trap 'rm -f "$lock/pid"; rmdir "$lock" 2>/dev/null' EXIT
mkdir -p run
gradle="$(ls -d "$HOME"/.gradle/wrapper/dists/gradle-9.2.1-bin/*/gradle-9.2.1/bin/gradle | head -1)"
if "$gradle" --offline --max-workers=2 compileJava -q > run/compile.log 2>&1; then echo compiled; else grep -A4 "error:" run/compile.log | head -60; exit 1; fi
