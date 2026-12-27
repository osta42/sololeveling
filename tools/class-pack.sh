#!/usr/bin/env bash
# The close fighters in the whole pack. Run it in the background, in the whole-pack slot.
#   EXPANSION=<jar> bash tools/class-pack.sh "<the shared pack folder>" old "<a world saved by an older version>"
#     a trial jar (class-pack/ClassPack.java): the old hunter keeps everything, then floor 10's boss with all nine later skills
#   EXPANSION=<jar> bash tools/class-pack.sh "<the shared pack folder>" shots <Solo Leveling jar>
#     the very jar to install, with shaders: skills, gauges and skill pages in pictures (client/ClassShots.java)
# The world is copied; the one given is not touched. A big one can come without its land (region, entities and poi of the overworld). ONLY=warpath,gauge: just those scenes. SHADERS=true|false.
# Pictures: <pack>/screenshots/class-old and class-shots. Logs: hollowcrown/run/class-pack-*.log
cd "$(git rev-parse --show-toplevel)" || exit 1
pack="$1"; part="$2"; given="$3"; iris="$pack/config/iris.properties"; keep="$PWD/hollowcrown/run/class-pack-keep"; common="$(git rev-parse --path-format=absolute --git-common-dir)"
[ -f "$iris" ] || { echo "give the pack folder"; exit 1; }
if grep -hs "^$(git branch --show-current) " "$common"/test-game-*.lock/who; then echo "a game runs from this folder: wait for it"; exit 1; fi
flags="-Dhollowcrown.shots=false"
if [ "$part" = old ]; then
  [ -f "$given/level.dat" ] || { echo "give a saved world"; exit 1; }
  S=src/main/java/com/sololeveling
  sources() { rm -f $S/ClassPack.java $S/client/ClassPackClient.java build/classes/java/main/com/sololeveling/ClassPack*.class build/classes/java/main/com/sololeveling/client/ClassPackClient*.class; }
  trap sources EXIT
  cp tools/class-pack/ClassPack.java $S/; cp tools/class-pack/ClassPackClient.java $S/client/; mkdir -p run/trial/out hollowcrown/run
  gradle="$(ls -d "$HOME"/.gradle/wrapper/dists/gradle-9.2.1-bin/*/gradle-9.2.1/bin/gradle | head -1)"
  "$gradle" --offline -q compileJava > run/class-build.log 2>&1 || { grep -A2 error run/class-build.log | head -60; echo "FAIL it does not build"; exit 1; }
  # out of the classes and resources, so the jar to install in build/libs stays as it is
  jar="$PWD/run/trial/solo-leveling-system-TRIAL-ONLY.jar"; base="$(ls -t build/libs/solo-leveling-system-*-neoforge-*.jar | grep -v sources | head -1)"
  cp "$base" "$jar"
  (cd build/classes/java/main && "$(ls -d "/c/Program Files/Eclipse Adoptium"/jdk-21*/bin/jar.exe | head -1)" uf "$(cygpath -m "$jar")" com/sololeveling/ClassPack*.class com/sololeveling/client/ClassPackClient*.class) || { echo "FAIL no trial jar"; exit 1; }
  sources; trap - EXIT
  [ -n "$BUILD_ONLY" ] && { ls -la run/trial; exit; }
  flags="$flags -Dsololeveling.classpack=true"
else
  [ -f "$given" ] || { echo "give the jar"; exit 1; }
  jar="$(cd "$(dirname "$given")" && pwd)/$(basename "$given")"; flags="$flags -Dsololeveling.classshots=true -Dsololeveling.classshots.only=$ONLY"
fi
# the shared copy is another run's while a whole-pack game is open: its files are changed only once the slot is free
lock="$common/test-game-a.lock"
until [ ! -d "$lock" ] || ! kill -0 "$(cat "$lock/pid" 2>/dev/null)" 2>/dev/null; do sleep 5; done
mkdir -p "$keep" "$pack/expansion-aside"; cp "$iris" "$pack/options.txt" "$keep/"
back() {
  cp "$keep/iris.properties" "$iris"; cp "$keep/options.txt" "$pack/options.txt"; rm -rf "${pack:?}/saves/sl-classshots" "${pack:?}/saves/sl-class-old"
  if [ -n "$EXPANSION" ]; then rm -f "${pack:?}/mods/$(basename "$EXPANSION")"; mv "$pack"/expansion-aside/*.jar "$pack/mods/"; fi
}
trap back EXIT
if [ -n "$EXPANSION" ]; then mv "$pack"/mods/silent-gear-expansion-*.jar "$pack/expansion-aside/"; cp "$EXPANSION" "$pack/mods/"; fi
[ "$part" = old ] && { rm -rf "${pack:?}/saves/sl-class-old"; cp -r "$given" "$pack/saves/sl-class-old"; }
sed "s/^enableShaders=.*/enableShaders=${SHADERS:-true}/" "$keep/iris.properties" > "$iris"
to="$pack/screenshots/class-$part"; mkdir -p "$to"; rm -f "${to:?}"/class-*.png "${pack:?}"/screenshots/class-*.png
log="hollowcrown/run/class-pack-$part.log"; export JAR="$jar" _JAVA_OPTIONS="$flags"
bash hollowcrown/tools/test-game.sh :hollowcrown:runPackShotsClient "-PpackDir=$pack" > "$log" 2>&1; code=$?
mv "$pack"/screenshots/class-*.png "$to/" 2>/dev/null; echo "== $part exit $code, pictures: $(ls "$to" | wc -l)"
grep -aE 'classshots\]|class pack\]' "$log" | grep -avE 'screenshot|\] view ' | sed -E 's/.*(classshots|class pack)\] //' | cut -c1-420
grep -aE 'Using shaderpack|Shaders are disabled|Failed to (compile|load) (program|shader)|Game crashed|Mixin apply .*failed|view .* failed' "$log" | cut -c1-220 | sort | uniq -c | head
[ $code -eq 0 ] && grep -qaE 'classshots\] done|class pack\] RESULT PASSED' "$log" && echo "PASSED: class pack $part" || echo "FAIL: class pack $part"
