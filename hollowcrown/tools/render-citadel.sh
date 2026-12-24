#!/usr/bin/env bash
# The castle without the game, in seconds: compiles the mod's classes and runs RenderCitadel (see its notes).
#   bash hollowcrown/tools/render-citadel.sh save  hollowcrown/run/castle-before.gz
#   bash hollowcrown/tools/render-citadel.sh diff  hollowcrown/run/castle-before.gz
#   bash hollowcrown/tools/render-citadel.sh views hollowcrown/tools/citadel-views.txt hollowcrown/run/draw [name part,...]
# LOW=1 draws down to y 16, for the basement (basement-views.txt).
# A view is `name x y z yaw pitch [sun]`, as for runShotsClient; sun may hold n and w to light the north or west side.
set -e
cd "$(git rev-parse --show-toplevel)"
root="$(pwd -W 2>/dev/null || pwd)"; src="${SRC:-hollowcrown/src/main/java}" # SRC=<folder>: draw another copy of the source, such as an older commit's
work="$root/hollowcrown/build/render${SRC:+-other}"; mkdir -p "$work/classes"
gradle="$(ls -d "$HOME"/.gradle/wrapper/dists/gradle-9.2.1-bin/*/gradle-9.2.1/bin/gradle | head -1)"
if [ ! -s "$work/cp.txt" ]; then
  echo "allprojects { afterEvaluate { p -> if (p.name=='hollowcrown') p.tasks.register('printCp') { doLast { new File(System.getenv('CPOUT')).text = p.sourceSets.main.runtimeClasspath.files.findAll { !it.path.endsWith('main') || it.path.contains('resources') }.join(';') } } } }" > "$work/cp.gradle"
  CPOUT="$work/cp.txt" "$gradle" --offline -q -I "$work/cp.gradle" :hollowcrown:printCp
fi
# -Xlint:none: the mod's own compile (gradle compileJava) is still the one that counts
# only what the castle needs is compiled, and only when a source is newer than the last run
if [ ! -e "$work/stamp" ] || [ -n "$(find "$src" hollowcrown/tools/RenderCitadel.java -name "*.java" -newer "$work/stamp" -print -quit)" ]; then
  rm -f "$work/stamp"
  javac -nowarn -Xlint:none -proc:none -encoding UTF-8 -d "$work/classes" -sourcepath "$src" -cp "$(cat "$work/cp.txt")" hollowcrown/tools/RenderCitadel.java hollowcrown/tools/Sheet.java
  touch "$work/stamp"
fi
[ -e "$work/log4j2.xml" ] || echo "<Configuration status=\"off\"><Loggers><Root level=\"off\"/></Loggers></Configuration>" > "$work/log4j2.xml"
java -Dlog4j2.configurationFile="file:///${work// /%20}/log4j2.xml" -Xmx3G -XX:TieredStopAtLevel=4 -Xshare:auto -Djava.util.concurrent.ForkJoinPool.common.parallelism=6 -cp "$work/classes;$(cat "$work/cp.txt")" com.hollowcrown.RenderCitadel "$@" 2>&1 | grep -v -E 'DEBUG|INFO|WARN|SLF4J'
