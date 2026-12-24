#!/usr/bin/env bash
# The Greywaste's four roads, block by block, without the game: can the whole length be walked, do enough stones show to follow it,
# has every signpost its words and firm ground (RoadCheck).   bash hollowcrown/tools/slot.sh bash hollowcrown/tools/road-check.sh
set -e
cd "$(git rev-parse --show-toplevel)"
[ -s hollowcrown/build/blocks-cp.txt ] || { echo "run make-cp.sh once first"; exit 1; }
cp="$(cat hollowcrown/build/blocks-cp.txt)"; out=hollowcrown/build/road-check
if [ -n "$(find hollowcrown/src/main/java hollowcrown/tools/RoadCheck.java -name "*.java" -newer "$out/stamp" 2>&1 | head -1)" ]; then
  rm -rf "$out"; mkdir -p "$out"; touch "$out/stamp"
  javac -nowarn -Xlint:none -proc:none -implicit:class -encoding UTF-8 -d "$out" -sourcepath hollowcrown/src/main/java -cp "$cp" hollowcrown/tools/RoadCheck.java 2>&1 | grep -v '^Note' || true
fi
java -Xmx3G -cp "$out;$cp" com.hollowcrown.RoadCheck "$@" 2>&1 | grep -v -E 'DEBUG|INFO|WARN|SLF4J'
