#!/usr/bin/env bash
# Every state of the Greywaste's air from three places, with frame rates ("[air]" lines in the log).
#   bash hollowcrown/tools/wasteair-shots.sh            the mod alone
#   bash hollowcrown/tools/wasteair-shots.sh pack [tag] in the shared copy of the pack, with the shader pack its iris.properties names
export JAVA_TOOL_OPTIONS="-Dhollowcrown.airshots=true -Dhollowcrown.shots.rd=${RD:-12} -Dhollowcrown.airshots.tag=${2:-}"
here="$(dirname "$0")"
if [ "$1" = pack ]; then
  bash "$here/test-game.sh" :hollowcrown:runPackShotsClient -Pviews=hollowcrown/tools/wasteair-views.txt -Pwait=1800 -Prd=${RD:-12} "-PpackDir=${PACK_DIR:-C:/Users/kitsc/custom mods/sololeveling/hollowcrown/run/pack}"
else
  bash "$here/test-game.sh" :hollowcrown:runShotsClient -Pviews=hollowcrown/tools/wasteair-views.txt -Pwait=1800
fi
