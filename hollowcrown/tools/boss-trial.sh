#!/usr/bin/env bash
# The Citadel's boss fights and the lift taken for real in the whole pack (see BossTrial; some fifteen minutes). Run it
# in the background; the result is in hollowcrown/run/boss-trial.log, the pictures in hollowcrown/run/boss-trial/.
#   bash hollowcrown/tools/boss-trial.sh "<the shared pack folder>" [short|lift|deep|time|west]     short: only a boss off its ground, and Peaceful; lift: only the lift and the ride; deep: the two boss floors; time: how long Ignis and Maledictus last with the damage limits of the pack; timeagain: Ignis alone, three times; rite: a boss called back by its bell, the ending's flowers, the king's bell; west: only the guard of the causeway, from the west
cd "$(git rev-parse --show-toplevel)"
to=hollowcrown/src/main/java/com/hollowcrown/BossTrial.java
trap 'rm -f "$to"' EXIT
cp hollowcrown/tools/BossTrial.java "$to"
mkdir -p hollowcrown/run; echo "trial 0.5 200 230 180 5" > hollowcrown/run/views-boss$2.txt
bash hollowcrown/tools/test-game.sh :hollowcrown:runPackShotsClient -Pviews=hollowcrown/run/views-boss$2.txt -Pwait=${WAIT:-40000} "-PpackDir=$1" > hollowcrown/run/boss-trial$2.log 2>&1
mkdir -p hollowcrown/run/boss-trial; cp "$1"/screenshots/boss-*.png hollowcrown/run/boss-trial/ 2>/dev/null
grep "boss trial\]" hollowcrown/run/boss-trial$2.log | sed 's/.*boss trial\] //'
