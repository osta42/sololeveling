#!/usr/bin/env bash
# Paints chapter 3's bodies: bash campaign/tools/Chapter3.sh        Looks without a game: bash campaign/tools/Chapter3.sh view OUT.png 220 320 6 7 hesper:STAND:25 ...
# Moths:                     bash campaign/tools/Chapter3.sh moth OUT.png
cd "$(dirname "$0")/../.." || exit 1
main=campaign/src/main/java/com/huntercampaign; tex=campaign/src/main/resources/assets/hunter_campaign/textures/entity
mkdir -p campaign/build/skin3 $tex/folk $tex/c3
javac -nowarn -d campaign/build/skin3 $main/client/{TessParts,FolkParts,FolkPose}.java $main/client/Chapter3Parts.java $main/people/{Look,Stance}.java $main/chapters/Chapter3Looks.java campaign/tools/{TessSkin,FolkSkin,FolkView,Chapter3Skin,Chapter3Moths,Chapter3Weaves}.java || exit 1
case "$1" in
  view) java -cp campaign/build/skin3 Chapter3Skin "$@" ;;
  moth) java -cp campaign/build/skin3 Chapter3Moths view "$2" "$3" ;;
  *) java -cp campaign/build/skin3 Chapter3Skin $tex/folk $tex/c3 && java -cp campaign/build/skin3 Chapter3Moths $tex/c3 && java -cp campaign/build/skin3 Chapter3Weaves $tex/c3 ;;
esac
