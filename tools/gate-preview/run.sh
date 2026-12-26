#!/usr/bin/env bash
# Pictures and a walk check of a gate without the game: tools/gate-preview/run.sh <id> [what]   (README.md beside this)
set -e
here="$(cd "$(dirname "$0")" && (pwd -W 2>/dev/null || pwd))"
root="$(cd "$here/../.." && (pwd -W 2>/dev/null || pwd))"
[ -n "$1" ] || { echo "usage: $0 <id> [all|check|views|things|creatures|props|<a name>[,<name>...]]"; exit 2; }
out="$root/build/gate-preview"; mkdir -p "$out/mod" "$out/tool"
java="$(ls -d "/c/Program Files/Eclipse Adoptium"/jdk-21*/bin 2>/dev/null | head -1)"; [ -z "$java" ] || PATH="$java:$PATH"

# the game's own classes and pictures, as gradle left them in some checkout of this repository
if [ ! -f "$out/cp.txt" ]; then
  main="$(cd "$(git -C "$root" rev-parse --path-format=absolute --git-common-dir)/.." && (pwd -W 2>/dev/null || pwd))"
  jars=""
  for d in "$root" "$main" "$main"/.claude/worktrees/*; do
    a="$d/build/moddev/artifacts"
    if [ -f "$a/neoforge-21.1.268.jar" ] && [ -f "$a/neoforge-21.1.268-client-extra-aka-minecraft-resources.jar" ]; then
      jars="$a/neoforge-21.1.268.jar;$a/neoforge-21.1.268-client-extra-aka-minecraft-resources.jar"; break
    fi
  done
  [ -n "$jars" ] || { echo "No checkout has build/moddev/artifacts: run tools/floor-compile.sh once"; exit 1; }
  find "$HOME/.gradle/caches/modules-2/files-2.1" -name '*.jar' > "$out/jars.txt"
  while read -r lib; do
    j="$(grep -F "/$lib" "$out/jars.txt" | head -1)" || true
    [ -n "$j" ] || { echo "missing library: $lib"; continue; }
    jars="$jars;$(cygpath -m "$j")"
  done < <(tr -d '\r' < "$here/libs.txt")
  printf '%s' "$jars" > "$out/cp.txt"
fi
cp="$(cat "$out/cp.txt")"

# the mod, then the tool: only when something is newer than the last time
if [ ! -f "$out/mod.ok" ] || [ -n "$(find "$root/src/main/java" -name '*.java' -newer "$out/mod.ok" -print -quit)" ]; then
  echo "compiling the mod ..."
  rm -rf "$out/mod"; mkdir -p "$out/mod"
  find "$root/src/main/java" -name '*.java' | sed 's/^/"/;s/$/"/' > "$out/mod.txt"
  touch "$out/mod.new"
  if ! javac -proc:none -nowarn -encoding UTF-8 -cp "$cp" -d "$out/mod" "@$out/mod.txt" > "$out/mod.log" 2>&1; then grep -A4 'error:' "$out/mod.log" | head -60; exit 1; fi
  mv "$out/mod.new" "$out/mod.ok"
fi
if [ ! -f "$out/tool.ok" ] || [ "$out/mod.ok" -nt "$out/tool.ok" ] || [ -n "$(find "$here/src" -name '*.java' -newer "$out/tool.ok" -print -quit)" ]; then
  rm -rf "$out/tool"; mkdir -p "$out/tool"
  find "$here/src" -name '*.java' | sed 's/^/"/;s/$/"/' > "$out/tool.txt"
  if ! javac -proc:none -nowarn -XDignore.symbol.file -encoding UTF-8 -cp "$out/mod;$cp" -d "$out/tool" "@$out/tool.txt" > "$out/tool.log" 2>&1; then grep -A4 "error:" "$out/tool.log" | head -60; exit 1; fi
  touch "$out/tool.ok"
fi
# one drawing at a time over all sessions on this PC; memory: PREVIEW_MEM=3g bash ... (the default is 1500m)
echo "drawing, when it is this one's turn ..."
cd "$root/tools"   # the turn script looks for the repository from here; the program itself runs in $out, where its logs go
exec bash "$root/tools/preview-turn.sh" env -C "$out" java -Xmx"${PREVIEW_MEM:-1500m}" -Djava.awt.headless=true $PREVIEW_JAVA -XX:+UseParallelGC -XX:+ExitOnOutOfMemoryError --add-opens java.base/java.lang=ALL-UNNAMED --add-opens java.base/java.util=ALL-UNNAMED \
  -cp "$out/tool;$out/mod;$root/src/main/resources;$here;$cp" com.sololeveling.client.Preview "$root" "$here" "$@"
