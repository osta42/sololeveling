#!/usr/bin/env bash
# The fallen bastion without the game: draws its views, then walks it (every chest, tower and floor; floating pieces; loose powder).
#   bash hollowcrown/tools/bastion-check.sh [name part,...]     pictures of these views only; "none" draws nothing and only walks
# Pictures and walk.txt go to hollowcrown/build/bastion.
set -e
cd "$(git rev-parse --show-toplevel)"
bash hollowcrown/tools/make-cp.sh
out=hollowcrown/build/bastion; mkdir -p "$out/classes"
# this also compiles the mod's classes, which the walk needs
YLOW=60 YHIGH=145 bash hollowcrown/tools/slot.sh bash hollowcrown/tools/render-valley.sh hollowcrown/tools/bastion-views.txt "$out" "${1:-}"
cp="hollowcrown/build/render-valley/classes;$(cat hollowcrown/build/blocks-cp.txt)"
javac -nowarn -Xlint:none -proc:none -encoding UTF-8 -d "$out/classes" -cp "$cp" hollowcrown/tools/BastionCheck.java
# the spots are the guardians' places in docs/overhaul/outer/ash-bastion.md; a "feet" value of about -89 means no room there
bash hollowcrown/tools/slot.sh java -Xmx1G -cp "$out/classes;$cp" com.hollowcrown.BastionCheck plan \
  14 1 2  21 1 0  -2 1 2  -2 8 2  -5 -6 -2  28 17 0  27 28 9  35 1 26 > "$out/walk.txt" 2>&1 || { tail -20 "$out/walk.txt"; exit 1; }
grep -v -E 'DEBUG|INFO|WARN|SLF4J' "$out/walk.txt"
