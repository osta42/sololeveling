#!/usr/bin/env bash
# Paints everybody of client/../people/Look.java: bash campaign/tools/folk.sh            (all textures)
# Looks at some without a game:  bash campaign/tools/folk.sh view OUT.png 220 320 6 7 osbert:POLISH:25 osbert:STAND:200 ...
cd "$(dirname "$0")/../.." || exit 1
main=campaign/src/main/java/com/huntercampaign
mkdir -p campaign/build/skin campaign/src/main/resources/assets/hunter_campaign/textures/entity/folk
javac -nowarn -d campaign/build/skin $main/client/{TessParts,FolkParts,FolkPose}.java $main/people/{Look,Stance}.java campaign/tools/{TessSkin,FolkSkin,FolkView}.java || exit 1
if [ "$1" = view ]; then shift; java -cp campaign/build/skin FolkView "$@"; else java -cp campaign/build/skin FolkSkin campaign/src/main/resources/assets/hunter_campaign/textures/entity/folk; fi
