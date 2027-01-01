#!/usr/bin/env bash
# Paints the straw people, the Lodger and the people of chapter 2: bash campaign/tools/chapter2-paint.sh
# Looks at the people without a game: bash campaign/tools/chapter2-paint.sh view OUT.png 220 320 6 7 wat:STAND:25 greer:LUNGE:40 ...
cd "$(dirname "$0")/../.." || exit 1
main=campaign/src/main/java/com/huntercampaign; art=campaign/src/main/resources/assets/hunter_campaign/textures/entity
mkdir -p campaign/build/skin2 "$art/c2"
javac -nowarn -d campaign/build/skin2 $main/client/{TessParts,FolkParts,FolkPose,Chapter2Parts}.java $main/people/{Look,Stance}.java $main/chapters/Chapter2Looks.java campaign/tools/{TessSkin,FolkSkin,FolkView,Chapter2Skin,Chapter2Folk}.java || exit 1
if [ "$1" = view ]; then java -cp campaign/build/skin2 Chapter2Folk "$@"; exit; fi
java -cp campaign/build/skin2 Chapter2Skin "$art/c2"; java -cp campaign/build/skin2 Chapter2Folk "$art/folk"
