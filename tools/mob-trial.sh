#!/usr/bin/env bash
# T33 and T34 in the whole pack (see MobTrial.java): the numbers, then two of every creature with a job. Run it in the background.
#   bash tools/mob-trial.sh "<the shared pack folder>" [numbers|bosses|creatures<n>]     numbers: without the creatures; bosses: only what they lose a second; creatures120: only the creatures, from the 121st on
# The jar with the trial in it is only for this run: never install or commit it.
cd "$(git rev-parse --show-toplevel)"; mkdir -p run/trial hollowcrown/run
# a light game runs from this folder's own classes: building the trial here would put it into that game (happened 2026-12-26)
if grep -hs "^$(git branch --show-current) run" "$(git rev-parse --path-format=absolute --git-common-dir)"/test-game-*.lock/who; then echo "a game runs from this folder: wait for it"; exit 1; fi
to=src/main/java/com/sololeveling/MobTrial.java; views="hollowcrown/run/views-mob$2.txt"; log="hollowcrown/run/mob-trial$2.log"
trap 'rm -f "$to"' EXIT
cp pack/config/cataclysm-common.toml pack/config/legendary_monsters-common.toml "$1/config/"
cp tools/MobTrial.java "$to"; echo "trial 0.5 200 230 180 5" > "$views"
gradle="$(ls -d "$HOME"/.gradle/wrapper/dists/gradle-9.2.1-bin/*/gradle-9.2.1/bin/gradle | head -1)"
"$gradle" --offline -q jar > "$log" 2>&1 || { grep -E 'error|warning: \[' -A2 "$log" | head -60; exit 1; }
rm -f "$to" build/classes/java/main/com/sololeveling/MobTrial*.class
rm -f run/trial/*.jar; mv "$(ls build/libs/solo-leveling-system-*-neoforge-*.jar | grep -v sources | tail -1)" run/trial/solo-leveling-system-TRIAL-ONLY.jar
export JAR="$PWD/run/trial/solo-leveling-system-TRIAL-ONLY.jar"
bash hollowcrown/tools/test-game.sh :hollowcrown:runPackShotsClient -Pviews="$views" -Pwait=400000 "-PpackDir=$1" >> "$log" 2>&1
grep -E "mob trial\]|The move of .* failed|Mixin apply|InvalidInjection" "$log" | sed 's/.*mob trial\] //' | tail -460
