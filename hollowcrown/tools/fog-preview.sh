#!/usr/bin/env bash
# Pictures of the fog wall without the game (FogPreview.java): seconds, no turn in the test game needed.
#   bash hollowcrown/tools/fog-preview.sh <out folder> "name dist up yaw pitch hour rd open" ...
#   dist: blocks outside the wall's middle (below 0: in the Greywaste); yaw 0: at the wall; hour: day dusk night;
#   rd: render distance in chunks; open: seconds of the opening, 0 = shut. All views together: <out folder>/sheet.png.
#   TURN=2 looks at another stretch of the ring, TIME=900 at another moment,
#   WAY=painted draws it as under a shader pack, WAY=plain as without its shader,
#   WAY=bliss as under Bliss by its own rules, WAY=blissold the same before 2026-12-24.
cd "$(git rev-parse --show-toplevel)"; src=hollowcrown/src/main; classes=hollowcrown/build/fog-preview; mkdir -p "$classes"
if [ ! -s "$classes/jars.txt" ]; then
  lib="$HOME/.gradle/caches/modules-2/files-2.1"
  find "$lib/org.lwjgl/lwjgl/3.3.3" "$lib/org.lwjgl/lwjgl-glfw/3.3.3" "$lib/org.lwjgl/lwjgl-opengl/3.3.3" "$lib/org.joml/joml" -name '*.jar' | grep -v 'x86\|arm64\|sources\|linux\|macos' | cygpath -w -f - | tr '\n' ';' > "$classes/jars.txt"
fi
jars="$(cat "$classes/jars.txt")"; sheets="$src/java/com/hollowcrown/client/FogSheets.java"
if [ "$sheets" -nt "$classes/FogPreview.class" ] || [ hollowcrown/tools/FogPreview.java -nt "$classes/FogPreview.class" ]; then
  javac -nowarn -cp "$jars" -proc:none -d "$classes" "$sheets" hollowcrown/tools/FogPreview.java || exit 1
fi
java -Dway="${WAY:-direct}" -Dturn="${TURN:-0}" -Dtime="${TIME:-500}" -cp "$classes;$jars" FogPreview "$1" $src/resources/assets/hollow_crown/shaders/core "${@:2}"
