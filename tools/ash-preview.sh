#!/usr/bin/env bash
# Pictures of a Lord of the ash without the game: bash tools/ash-preview.sh <name> [part of a line]
# What is drawn: tools/gate-preview/ash/<name>.txt; it comes out in build/gate-preview/ash-<name>/.
set -e
here="$(cd "$(dirname "$0")" && (pwd -W 2>/dev/null || pwd))"; root="$(cd "$here/.." && (pwd -W 2>/dev/null || pwd))"; out="$root/build/gate-preview"
java="$(ls -d "/c/Program Files/Eclipse Adoptium"/jdk-21*/bin 2>/dev/null | head -1)"; [ -z "$java" ] || PATH="$java:$PATH"
# the gate preview compiles the mod and the tools; it is asked for nothing it would draw
bash "$here/gate-preview/run.sh" none > "$out/ash.log" 2>&1 || grep -q 'No gate none' "$out/ash.log" || { cat "$out/ash.log"; exit 1; }
cd "$here"
exec bash "$here/preview-turn.sh" env -C "$out" java -Xmx1500m -Djava.awt.headless=true --add-opens java.base/java.lang=ALL-UNNAMED --add-opens java.base/java.util=ALL-UNNAMED \
  -cp "$out/tool;$out/mod;$root/src/main/resources;$(cat "$out/cp.txt")" com.sololeveling.client.AshPreview "$root" "$here/gate-preview" "$@" 2>&1 | grep -v StatusConsole
