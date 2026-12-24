#!/usr/bin/env bash
# The valley's camps taken for real, both mods together, and its ten chests opened (see CampTrial). TRIAL_CAMPS=pass-mouth,pass-gate takes others, TRIAL_CAMPS=none only the chests.
# Run it in the background; the result is in hollowcrown/run/trial.log.
#   bash hollowcrown/tools/camp-trial.sh "<a Solo Leveling jar, read only>"
cd "$(git rev-parse --show-toplevel)"
to=hollowcrown/src/main/java/com/hollowcrown/client/CampTrial.java; mods=hollowcrown/run/shots/mods
trap 'rm -f "$to" "$mods/trial-solo-leveling.jar"' EXIT
mkdir -p "$mods"; cp "$1" "$mods/trial-solo-leveling.jar"; cp hollowcrown/tools/CampTrial.java "$to"
echo "trial 0 +12 -960 0 20" > hollowcrown/run/views-trial.txt
bash hollowcrown/tools/test-game.sh :hollowcrown:runShotsClient -Pviews=hollowcrown/run/views-trial.txt -Pwait=${WAIT:-6000} > hollowcrown/run/trial.log 2>&1
grep "camp trial" hollowcrown/run/trial.log
