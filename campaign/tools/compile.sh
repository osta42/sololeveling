#!/usr/bin/env bash
# Compiles the campaign, at most three builders at a time on this PC. Prints the errors, if any.
common="$(git rev-parse --path-format=absolute --git-common-dir)"; lock=""
while [ -z "$lock" ]; do
  for s in 1 2 3; do
    try="$common/campaign-compile-$s.lock"
    if mkdir "$try" 2>/dev/null; then lock="$try"; break; fi
    owner="$(cat "$try/pid" 2>/dev/null)"
    if [ -n "$owner" ] && ! kill -0 "$owner" 2>/dev/null; then rm -f "$try/pid"; rmdir "$try" 2>/dev/null; fi
  done
  [ -z "$lock" ] && sleep 2
done
echo $$ > "$lock/pid"; trap 'rm -f "$lock/pid"; rmdir "$lock" 2>/dev/null' EXIT
gradle="$(ls -d "$HOME"/.gradle/wrapper/dists/gradle-9.2.1-bin/*/gradle-9.2.1/bin/gradle | head -1)"
out="$("$gradle" --offline -q --max-workers=3 :campaign:compileJava 2>&1)"; code=$?
echo "$out" | grep -A3 -E "error:|went wrong" | head -60; echo "compile $code"; exit $code
