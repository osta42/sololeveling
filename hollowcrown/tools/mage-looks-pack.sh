#!/usr/bin/env bash
# The Mage in the whole pack (MageShots of Solo Leveling), without and with the shader pack chosen in the copy's
# config/iris.properties. Run it in the background, with both new jars already in the copy (JAR= the Solo Leveling one).
#   JAR=<jar> bash hollowcrown/tools/mage-looks-pack.sh "<the shared pack folder>"
# Pictures: <pack>/screenshots/mage-plain and mage-shaders. Logs: hollowcrown/run/mage-looks-*.log
cd "$(git rev-parse --show-toplevel)"; mkdir -p hollowcrown/run
pack="$1"; iris="$pack/config/iris.properties"; keep="hollowcrown/run/iris.properties.mage"; opts="hollowcrown/run/options.mage"
cp "$iris" "$keep"; cp "$pack/options.txt" "$opts"; trap 'cp "$keep" "$iris"; cp "$opts" "$pack/options.txt"' EXIT
export _JAVA_OPTIONS="-Dhollowcrown.shots=false -Dsololeveling.mageshots=true"
bad=0
for how in plain shaders; do
  on=false; [ "$how" = shaders ] && on=true
  sed "s/^enableShaders=.*/enableShaders=$on/" "$keep" > "$iris"
  log="hollowcrown/run/mage-looks-$how.log"; to="$pack/screenshots/mage-$how"
  rm -f "$pack"/screenshots/mage-*.png; mkdir -p "$to"; rm -f "$to"/mage-*.png
  bash hollowcrown/tools/test-game.sh :hollowcrown:runPackShotsClient "-PpackDir=$pack" > "$log" 2>&1; code=$?
  echo "== $how exit $code"; mv "$pack"/screenshots/mage-*.png "$to/"; ls "$to" | wc -l
  grep -aE 'mageshots\] (done|view .* failed|no |the )|Using shaderpack|Shaders are disabled|Failed to (compile|load)|crash report|Mixin apply .*failed' "$log" | cut -c1-220 | sort | uniq -c | head -30
  { [ $code -eq 0 ] && grep -qa 'mageshots\] done' "$log"; } || bad=1
done
[ $bad = 0 ] && echo "RESULT mage pictures taken" || echo "FAIL a mage picture run broke off"
