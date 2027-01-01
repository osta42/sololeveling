#!/usr/bin/env bash
# Paints everybody of chapter 5:       bash campaign/tools/Chapter5.sh
# Looks at some without a game:        bash campaign/tools/Chapter5.sh view OUT.png CELL_W CELL_H COLUMNS ZOOM ivo:STIR:25 c5_maud:READ:200 bird:STUCK:60:40 ivo:STAND:10:40:0:face ...
cd "$(dirname "$0")/../.." || exit 1
main=campaign/src/main/java/com/huntercampaign; out=campaign/src/main/resources/assets/hunter_campaign/textures/entity/c5
mkdir -p campaign/build/skin5
javac -nowarn -d campaign/build/skin5 $main/client/{TessParts,FolkParts,FolkPose,Chapter5Parts,Chapter5Pose}.java $main/people/{Look,Stance}.java $main/chapters/{Chapter5Looks,Chapter5Acts}.java campaign/tools/{TessSkin,FolkSkin,Chapter5Skin,Chapter5View}.java || exit 1
if [ "$1" = view ]; then shift; java -cp campaign/build/skin5 Chapter5View "$@"; else java -cp campaign/build/skin5 Chapter5Skin $out; fi
