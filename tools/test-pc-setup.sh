#!/usr/bin/env bash
# Makes a PC ready to run the test games (docs/TEST-PC.md). It only reads the Modrinth pack: it makes a copy of it.
#   bash tools/test-pc-setup.sh "<the Modrinth profile folder, with mods and config in it>"
set -e
cd "$(git rev-parse --show-toplevel)"
from="$1"; to="hollowcrown/run/pack"
[ -d "$from/mods" ] && [ -d "$from/config" ] || { echo "No mods and config folder in: $from"; exit 1; }
[ "$(hostname)" != eddiespc ] || { echo "This is eddiespc: its test copy is kept by its own sessions. Nothing done."; exit 1; }
java -version 2>&1 | grep -q '"21' || { echo "Java 21 (JDK) is needed; found: $(java -version 2>&1 | head -1)"; exit 1; }
if [ -e "$to/mods" ]; then echo "There is a test copy already: $to. Move it aside first if you want a new one."; exit 1; fi
mkdir -p "$to/mods" libs run
# our Hollow Crown comes from the code; the Solo Leveling jar in the copy is replaced for each run by JAR=
for j in "$from"/mods/*.jar; do case "$(basename "$j")" in hollow-crown-*) ;; *) cp "$j" "$to/mods/" ;; esac; done
for d in config defaultconfigs resourcepacks shaderpacks datapacks moonlight-global-datapacks; do [ -d "$from/$d" ] && cp -r "$from/$d" "$to/"; done
# our own settings for the pack, kept in the repository: boss damage limits and the quest book
cp -r pack/config/. "$to/config/"
cp "$from/options.txt" "$to/options.txt"
put() { sed -i "/^$1:/d" "$to/options.txt"; echo "$1:$2" >> "$to/options.txt"; }
put soundCategory_master 0.0; put pauseOnLostFocus false; put fullscreen false; put onboardAccessibility false
# the mods the two light self-tests run with
for j in $(grep -o "[A-Za-z0-9_.+'-]*\.jar" build.gradle | tr -d "'" | sort -u); do [ -e "$from/mods/$j" ] && cp "$from/mods/$j" libs/; done
echo "Test copy: $(ls "$to/mods" | wc -l) mods. Now the build, which needs the internet this once."
./gradlew jar :hollowcrown:jar
./gradlew runSelftestServer
echo "READY on $(hostname)"
