#!/usr/bin/env bash
# The story in the whole pack: our jar in the shared test copy (never the owner's instance), a new world of the real kind, pictures of the
# Records, a page and the quest book, and three pieces where they lie. Hollow Crown comes from the source.
#   bash tools/story-pack.sh "C:/Users/kitsc/custom mods/sololeveling/hollowcrown/run/pack"
# Pictures: <pack>/screenshots/quest-story-*.png. Puts the pack's old quest book and jar back at the end.
cd "$(git rev-parse --show-toplevel)"; pack="$1"
case "$pack" in *[Mm]odrinth*|"") echo "FAIL give the test copy of the pack"; exit 1 ;; esac
gradle="$(ls -d "$HOME"/.gradle/wrapper/dists/gradle-9.2.1-bin/*/gradle-9.2.1/bin/gradle | head -1)"
# JAR=<a jar already built> takes that one instead of building it here
[ -n "$JAR" ] || { "$gradle" --offline -q jar || { echo "FAIL it does not build"; exit 1; }; }
export JAR="${JAR:-$PWD/$(ls -t build/libs/solo-leveling-system-*-neoforge-*.jar | grep -v sources | head -1)}"
book="$pack/config/ftbquests/quests"; aside="$pack/config/ftbquests/quests-aside-story"
[ -e "$aside" ] && { echo "FAIL $aside is still there from an earlier run"; exit 1; }
back() { rm -rf "$book"; mv "$aside" "$book"; }
mv "$book" "$aside" && trap back EXIT && cp -r pack/config/ftbquests/quests "$book" || exit 1
rm -f "$pack"/screenshots/quest-story-*.png
_JAVA_OPTIONS="-Dhollowcrown.shots=false -Dsololeveling.questshots=true -Dsololeveling.packshots=true -Dsololeveling.packshots.story=true" \
  bash hollowcrown/tools/test-game.sh :hollowcrown:runPackShotsClient "-PpackDir=$pack" > run/story-pack.log 2>&1
grep -a "questshots\] \(PASS\|FAIL\|done\|could not\)" run/story-pack.log | sed 's/^.*questshots\] //'
