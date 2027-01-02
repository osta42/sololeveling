#!/usr/bin/env bash
# Each track through the game's own decoder, against the wav it came from.   bash campaign/music/check.sh <folder with wav and ogg> <tracks...>
cd "$(git rev-parse --show-toplevel)" || exit 1
g="$HOME/.gradle/caches/modules-2/files-2.1"; cp=""
add() { local p; p="$(find $1 -name "*.jar" 2>/dev/null | grep -vE "sources|natives|javadoc" | tail -1)"; cp="$cp$(cygpath -m "$p");"; }
cp="$(cygpath -m "$(ls "$PWD"/build/moddev/artifacts/*merged.jar | head -1)");"; add "$g/org.jcraft/jorbis"; add "$g/it.unimi.dsi/fastutil"; add "$g/org.lwjgl/lwjgl"; add "$g/com.google.guava/guava"; add "$g/org.joml/joml"; add "$g/org.slf4j/slf4j-api"; add "$g/com.mojang/logging"; add "$g/org.apache.commons/commons-lang3"; add "$g/com.mojang/datafixerupper"
java -cp "$cp" campaign/music/Check.java "$@" 2>&1 | grep -v "^SLF4J\|^warning\|^  reason\|warnings$"; exit ${PIPESTATUS[0]}
