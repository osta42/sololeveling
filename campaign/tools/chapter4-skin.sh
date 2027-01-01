#!/usr/bin/env bash
# Paints the people and the walking slag of chapter 4: bash campaign/tools/chapter4-skin.sh
cd "$(dirname "$0")/../.." || exit 1
main=campaign/src/main/java/com/huntercampaign
mkdir -p campaign/build/skin4
javac -nowarn -d campaign/build/skin4 $main/client/{TessParts,FolkParts,FolkPose,Chapter4Parts}.java $main/people/{Look,Stance}.java campaign/tools/{TessSkin,FolkSkin,Chapter4Skin}.java || exit 1
java -cp campaign/build/skin4 Chapter4Skin campaign/src/main/resources/assets/hunter_campaign/textures/entity/c4
