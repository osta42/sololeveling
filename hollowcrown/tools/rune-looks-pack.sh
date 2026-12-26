#!/usr/bin/env bash
# The job runes' armour looks in the whole pack (RuneLookTest of Silent Gear Expansion), without and with the shader
# pack chosen in the copy's config/iris.properties. Run it in the background, with both new jars already in the copy.
#   bash hollowcrown/tools/rune-looks-pack.sh "<the shared pack folder>"
# Pictures: <pack>/screenshots/rune-looks-plain and rune-looks-shaders. Logs: hollowcrown/run/rune-looks-*.log
cd "$(git rev-parse --show-toplevel)"; mkdir -p hollowcrown/run
pack="$1"; iris="$pack/config/iris.properties"; keep="hollowcrown/run/iris.properties.before"
cp "$iris" "$keep"; trap 'cp "$keep" "$iris"' EXIT
# these win over what the run itself sets: our picture flight stays off, or two tests would each open a world
export _JAVA_OPTIONS="-Dhollowcrown.shots=false -Dsgexpansion.runelooktest=true -Dsgexpansion.runelooktest.step=80"
for how in plain shaders; do
  on=false; [ "$how" = shaders ] && on=true
  sed "s/^enableShaders=.*/enableShaders=$on/" "$keep" > "$iris"
  log="hollowcrown/run/rune-looks-$how.log"; to="$pack/screenshots/rune-looks-$how"
  rm -f "$pack"/screenshots/looks-*.png; mkdir -p "$to"; rm -f "$to"/looks-*.png
  bash hollowcrown/tools/test-game.sh :hollowcrown:runPackShotsClient "-PpackDir=$pack" > "$log" 2>&1
  echo "== $how exit $?"; mv "$pack"/screenshots/looks-*.png "$to/"; ls "$to" | wc -l
  grep -aE 'runelooktest\] (FAIL|RESULT)|Using shaderpack|Shaders are disabled|Failed to (compile|load)|crash report' "$log" | cut -c1-220 | sort | uniq -c | head -30
done
