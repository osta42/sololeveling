#!/usr/bin/env bash
# Looks at the Citadel's rooms without starting the game (about ten seconds): compiles the mod's classes as they are
# now and runs tools/RoomPreview.java. Run it from the repo root, after the project has been compiled once by Gradle.
#   bash hollowcrown/tools/room-preview.sh shots hollowcrown/run/views.txt hollowcrown/run/preview [name prefix,...]
#   bash hollowcrown/tools/room-preview.sh walk        what can be reached on foot, and pieces that hang on nothing
#   bash hollowcrown/tools/room-preview.sh sum         a checksum of the blocks
set -e
art=hollowcrown/build/moddev/artifacts out=hollowcrown/run/preview-classes
lib="$(tr -d '\r' < hollowcrown/build/moddev/shotsClientLegacyClasspath.txt | tr '\n' ';')"
mp="$(sed -n 2p hollowcrown/build/moddev/shotsClientRunVmArgs.txt | tr -d '\r' | sed 's/\\\\/\\/g')"
cp="$out;$lib;$mp;$art/neoforge-21.1.268-merged.jar;$art/neoforge-21.1.268.jar"
mkdir -p "$out" hollowcrown/run/empty
printf -- '-cp\n"%s"\n' "$(echo "$cp" | sed 's/\\/\\\\/g')" > hollowcrown/run/preview.args
find hollowcrown/src/main/java -name '*.java' > hollowcrown/run/preview.src
changed="$(find hollowcrown/src/main/java hollowcrown/tools/RoomPreview.java -newer "$out/stamp" -name "*.java" 2>/dev/null || true)"
compile() { javac -nowarn -proc:none -implicit:none -sourcepath hollowcrown/run/empty -encoding UTF-8 -d "$out" @hollowcrown/run/preview.args "$@" > hollowcrown/run/preview.javac 2>&1; }
if [ ! -e "$out/stamp" ] || [ -n "$changed" ]; then
  touch hollowcrown/run/preview.now
  # only what changed; everything if that does not do
  { [ -e "$out/stamp" ] && compile $changed; } || compile @hollowcrown/run/preview.src hollowcrown/tools/RoomPreview.java || { grep -v "^Note\|^warning" hollowcrown/run/preview.javac; exit 1; }
  mv hollowcrown/run/preview.now "$out/stamp"
fi
java -Xmx3G ${WHOLE:+-Dwhole=true} ${W:+-Dw=$W} -Djava.util.concurrent.ForkJoinPool.common.parallelism=6 -Dassets="$art/neoforge-21.1.268-client-extra-aka-minecraft-resources.jar" @hollowcrown/run/preview.args com.hollowcrown.RoomPreview "$@" 2>&1 | grep -v "WARN\|DEBUG\|^SLF4J"
