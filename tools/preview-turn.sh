#!/usr/bin/env bash
# Runs one offline picture or walk program at a time across every session on this PC, so the previews never fill its memory.
#   bash tools/preview-turn.sh java -Xmx1500m -cp ... Main ...
# Wrap only the program that draws, never a script that compiles or calls this again: that would wait for itself.
[ $# -gt 0 ] || { echo "usage: preview-turn.sh <command ...>"; exit 2; }
common="$(cd "$(git -C "$(dirname "$0")" rev-parse --git-common-dir)" && pwd)"
lock="$common/gate-preview.lock"
until mkdir "$lock" 2>/dev/null; do
  owner=$(cat "$lock/pid" 2>/dev/null)
  if [ -n "$owner" ] && ! kill -0 "$owner" 2>/dev/null; then rm -f "$lock/pid"; rmdir "$lock" 2>/dev/null; fi
  sleep 2
done
echo $$ > "$lock/pid"
trap 'rm -f "$lock/pid"; rmdir "$lock" 2>/dev/null' EXIT
"$@"
