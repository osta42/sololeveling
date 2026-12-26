#!/usr/bin/env bash
# The Support Mage in the whole pack, without and with shaders (see support-pack/SupportPack.java): a hunter saved by the
# version before, all six skills on a friend, the Mana Shell, healing spells and holy runes on both paths, a boss fight.
#   bash tools/support-pack.sh "<the shared pack folder>" "<a world saved by the version before>" [plain|shaders]
# PART=caps: instead, the limit on the strongest bosses (CapTrial.java): who it holds, whole fights, how long they last.
# PART=all: both, in one start.
# The world is copied; the one given is not touched. Run it in the background, in the whole-pack slot.
# Pictures: <pack>/screenshots/support-plain and support-shaders. Logs: hollowcrown/run/support-pack-*.log
cd "$(git rev-parse --show-toplevel)" || exit 1
mkdir -p run/trial hollowcrown/run
if grep -hs "^$(git branch --show-current) run" "$(git rev-parse --path-format=absolute --git-common-dir)"/test-game-*.lock/who; then echo "a game runs from this folder: wait for it"; exit 1; fi
pack="$1"; world="$2"; S=src/main/java/com/sololeveling
[ -f "$pack/config/iris.properties" ] && [ -f "$world/level.dat" ] || { echo "give the pack folder and a saved world"; exit 1; }
iris="$pack/config/iris.properties"; keep="hollowcrown/run/iris.properties.support"; opts="hollowcrown/run/options.support"
copy="${pack:?}/saves/sl-support-old"
sources() {
  rm -f src/main/java/com/sololeveling/SupportPack.java src/main/java/com/sololeveling/CapTrial.java src/main/java/com/sololeveling/client/SupportPackClient.java
  rm -f build/classes/java/main/com/sololeveling/SupportPack*.class build/classes/java/main/com/sololeveling/CapTrial*.class build/classes/java/main/com/sololeveling/client/SupportPackClient*.class
}
trap sources EXIT
cp tools/support-pack/SupportPack.java tools/support-pack/CapTrial.java $S/; cp tools/support-pack/SupportPackClient.java $S/client/
gradle="$(ls -d "$HOME"/.gradle/wrapper/dists/gradle-9.2.1-bin/*/gradle-9.2.1/bin/gradle | head -1)"
"$gradle" --offline -q jar > run/support-build.log 2>&1 || { grep -A2 error run/support-build.log | head -60; echo "FAIL it does not build"; exit 1; }
sources
mv -f "$(ls -t build/libs/solo-leveling-system-*-neoforge-*.jar | grep -v sources | head -1)" run/trial/solo-leveling-system-TRIAL-ONLY.jar
[ -n "$BUILD_ONLY" ] && { ls -la run/trial; exit; }
export JAR="$PWD/run/trial/solo-leveling-system-TRIAL-ONLY.jar" _JAVA_OPTIONS="-Dhollowcrown.shots=false -Dsololeveling.supportpack=true -Dsololeveling.supportpack.part=${PART:-main}"
cp "$iris" "$keep"; cp "$pack/options.txt" "$opts"
trap 'sources; cp "$keep" "$iris"; cp "$opts" "$pack/options.txt"; rm -rf "${pack:?}/saves/sl-support-old"' EXIT
# EXPANSION=<jar>: in place of the Silent Gear Expansion in the pack for this run only
if [ -n "$EXPANSION" ]; then
  mkdir -p "$pack/expansion-aside"; mv "$pack"/mods/silent-gear-expansion-*.jar "$pack/expansion-aside/"; cp "$EXPANSION" "$pack/mods/"
  trap 'sources; cp "$keep" "$iris"; cp "$opts" "$pack/options.txt"; rm -rf "${pack:?}/saves/sl-support-old"; rm -f "${pack:?}/mods/$(basename "$EXPANSION")"; mv "$pack"/expansion-aside/*.jar "$pack/mods/"' EXIT
fi
bad=0
for how in ${3:-plain shaders}; do
  on=false; [ "$how" = shaders ] && on=true
  sed "s/^enableShaders=.*/enableShaders=$on/" "$keep" > "$iris"
  rm -rf "${pack:?}/saves/sl-support-old"; cp -r "$world" "$copy"
  log="hollowcrown/run/support-pack-${PART:-main}-$how.log"; to="${pack:?}/screenshots/support-${PART:-main}-$how"
  mkdir -p "$to"; rm -f "${to:?}"/support-*.png "${pack:?}"/screenshots/support-*.png
  bash hollowcrown/tools/test-game.sh :hollowcrown:runPackShotsClient "-PpackDir=$pack" > "$log" 2>&1; code=$?
  echo "== $how exit $code"; mv "$pack"/screenshots/support-*.png "$to/" 2>/dev/null; echo "pictures: $(ls "$to" | wc -l)"
  grep -a 'support pack\]' "$log" | sed 's/.*support pack\] //' | cut -c1-420
  grep -aE 'Using shaderpack|Shaders are disabled|Failed to (compile|load) (program|shader)|crash report|Game crashed|Mixin apply .*failed' "$log" | cut -c1-220 | sort | uniq -c | head
  { [ $code -eq 0 ] && grep -qa 'RESULT PASSED' "$log"; } || bad=1
done
[ $bad = 0 ] && echo "PASSED: support pack" || echo "FAIL: support pack"
