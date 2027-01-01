#!/usr/bin/env bash
# All tests of the campaign, each in a game of its own, two games at a time (they share one story world otherwise:
# every named person exists once, and scenes move the time of day).   bash campaign/tools/tests.sh [names...]
# Names: ruddock tess town pit people foes scenes chapter2 to chapter5, ending, townlater (none given: all of them). Logs: campaign/run/test-<name>.txt. Ends with 1 if any failed.
cd "$(git rev-parse --show-toplevel)" || exit 1
bash campaign/tools/compile.sh || exit 1
[ $# -eq 0 ] && set -- townlater chapter2 chapter4 ending scenes chapter3 chapter5 foes people tess pit ruddock town townlater
run="campaign/run"; mkdir -p "$run"; queue="$run/tests-queue"; rm -rf "$queue"; mkdir "$queue"; i=10
for t in "$@"; do i=$((i + 1)); echo "$t" > "$queue/$i"; rm -f "$run/test-$t.txt"; done
named() { case $1 in sceneswatch) echo "scenes watch" ;; scenesreal) echo "scenes real" ;; *) echo "$1" ;; esac; }
lane() {
  for q in "$queue"/[0-9][0-9]; do
    mv "$q" "$queue/$1-$(basename "$q")" 2>/dev/null || continue
    t="$(cat "$queue/$1-$(basename "$q")")"; log="$run/test-$t.txt"; n="$(named $t)"
    case $t in ruddock) task=":campaign:runRuddockServer" ;; tess) task=":campaign:runTessServer" ;; *) task=":campaign:runFieldServer -Pfield=$t" ;; esac
    LIMIT=6m NEED=5 bash hollowcrown/tools/test-game.sh $task > "$log" 2>&1
    end="$(grep -E "(\[field $n\]|$t test\]) (PASSED|FAILED)" "$log" | tail -1 | sed -E 's/.*(PASSED|FAILED)/\1/')"
    echo "$t: ${end:-NO RESULT, see $log}"
    grep -E "(\[field $n\]|$t test\]) FAIL " "$log" | sed 's/.*\] FAIL/   FAIL/' | cut -c1-220
  done
}
lane a & sleep 1; lane b & wait
bad=0; for t in "$@"; do n="$(named $t)"; grep -qE "(\[field $n\]|$t test\]) PASSED" "$run/test-$t.txt" || bad=1; done; rm -rf "$queue"; exit $bad
