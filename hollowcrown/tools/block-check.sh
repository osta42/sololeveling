#!/usr/bin/env bash
# Every block of the valley, the mountains' inner side and all camps, compared between two versions without the game (see BlockCheck).
#   SRC=<older checkout>/hollowcrown/src/main/java bash hollowcrown/tools/block-check.sh save hollowcrown/run/blocks-before.bin
#   bash hollowcrown/tools/block-check.sh compare hollowcrown/run/blocks-before.bin
set -e
cd "$(git rev-parse --show-toplevel)"
src="${SRC:-hollowcrown/src/main/java}"
# a place left over from another version would be found by its name and built into this one
work="hollowcrown/build/blocks${SRC:+-other}"; rm -rf "$work/classes"; mkdir -p "$work/classes"
gradle="$(ls -d "$HOME"/.gradle/wrapper/dists/gradle-9.2.1-bin/*/gradle-9.2.1/bin/gradle | head -1)"
cp="hollowcrown/build/blocks-cp.txt"
if [ ! -s "$cp" ]; then
  echo "allprojects { afterEvaluate { p -> if (p.name=='hollowcrown') p.tasks.register('printCp') { doLast { new File(System.getenv('CPOUT')).text = p.sourceSets.main.runtimeClasspath.files.findAll { !it.path.endsWith('main') || it.path.contains('resources') }.join(';') } } } }" > "$work/cp.gradle"
  CPOUT="$(pwd -W 2>/dev/null || pwd)/$cp" "$gradle" --offline -q -I "$work/cp.gradle" :hollowcrown:printCp
fi
# the places found by name (Places) are named here, or javac would leave them out and the check would compare a map without them
javac -nowarn -Xlint:none -proc:none -encoding UTF-8 -d "$work/classes" -sourcepath "$src" -cp "$(cat "$cp")" hollowcrown/tools/BlockCheck.java $(ls "$src"/com/hollowcrown/{WasteSite,ValeSite}?*.java 2>/dev/null) 2>&1 | grep -v '^Note' || true
java -Xmx5G -cp "$work/classes;$(cat "$cp")" com.hollowcrown.BlockCheck "$@" 2>&1 | grep -v -E 'DEBUG|INFO|WARN|SLF4J'
