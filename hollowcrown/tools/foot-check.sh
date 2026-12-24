#!/usr/bin/env bash
# Checks the mine and the altar (frost-foot, ember-foot) without the game: guard places, ways in, floating blocks, banners (see FootCheck).
#   bash hollowcrown/tools/make-cp.sh once per worktree, then: bash hollowcrown/tools/foot-check.sh
# Prints the findings; the whole result, with a plan of heights, goes to hollowcrown/build/foot-check/result.txt.
# A guard line with nothing after its u,v is good; FLOAT, "NOT REACHED", "low", "block" and "falls" are faults.
cd "$(git rev-parse --show-toplevel)"
[ -s hollowcrown/build/blocks-cp.txt ] || { echo "run make-cp.sh once first"; exit 1; }
out=hollowcrown/build/foot-check; mkdir -p "$out/classes"
bash hollowcrown/tools/slot.sh compile || exit 1
cp="hollowcrown/build/classes/java/main;$(cat hollowcrown/build/blocks-cp.txt)"
javac -nowarn -Xlint:none -proc:none -implicit:none -encoding UTF-8 -d "$out/classes" -cp "$cp" hollowcrown/tools/FootCheck.java || exit 1
java -Xmx1G -cp "$out/classes;$cp" com.hollowcrown.FootCheck 2>&1 | grep -v -E 'DEBUG|INFO|WARN|SLF4J' > "$out/result.txt"
grep -v '^ *-\?[0-9]\+ ' "$out/result.txt"
