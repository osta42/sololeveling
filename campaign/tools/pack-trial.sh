#!/usr/bin/env bash
# The campaign in the whole pack (docs/campaign/PACK.md): each part is a game of its own and can be run alone. In the background, please.
#   bash campaign/tools/pack-trial.sh setup [<the owner's profile>]   copies the pack into campaign/run/pack (the profile is only read)
#   bash campaign/tools/pack-trial.sh jars                            builds our three mods from this branch and puts them in
#   bash campaign/tools/pack-trial.sh PART [PART ...]                 plays these, one after the other
# Parts:
#   look        a real hunter in chapter 1 on the real land, with every mod's HUD; pictures without and with shaders; keys; frame rate
#   chapter1 to chapter5, ending    the chapter's own test, in a flat world where the other mods may spawn what they like
#   land1 land2 chapters 1 and 2 on the real land, from the place the town has there
#   places      pictures of chapters 6 to 8 at their real places (Peaceful, nothing is fought)
#   ash         the wall of fog below and at level 85, and chapter 6 with the real Vael
#   castle      chapter 7 with the real six bosses
#   bell        chapter 8 with the real eight floors, the ending, and home
#   wall, home  only the wall of fog; only the last floor and the ending
#   map         the finished map (a copy; MAP=<its folder>, made by make-map.sh): longest tick at every place, land newly made, seams
#   road        ash, castle and bell in one game (an hour and a half)
#   all         everything above but wall, home, map and road
# OPT=...  more for client/PackTrial and chapters/PackRoad: calm (no monsters by themselves), rd=12, words=town|walk, from=STEP, to=STEP
# SHADERS=1  a part with shaders from the beginning. LIMIT=90m  how long a part may take. Exit 1 if a part failed.
cd "$(git rev-parse --show-toplevel)" || exit 1
pack="campaign/run/pack"; logs="campaign/run/pack-logs"; mkdir -p "$pack" "$logs"
gradle="$(ls -d "$HOME"/.gradle/wrapper/dists/gradle-9.2.1-bin/*/gradle-9.2.1/bin/gradle | head -1)"

setup() {
  local from="${1:-$HOME/OneDrive/Desktop/modrinth/profiles/Hunter-Pack-1.21.1}"
  [ -d "$from/mods" ] || { echo "FAIL no pack at $from"; exit 1; }
  rm -rf "${pack:?}/mods" "${pack:?}/config"; mkdir -p "$pack/mods"
  cp "$from"/mods/*.jar "$pack/mods/" # what ends in .jar.disabled stays out
  for x in config defaultconfigs resourcepacks shaderpacks moonlight-global-datapacks options.txt; do [ -e "$from/$x" ] && cp -r "$from/$x" "$pack/"; done
  cp "$from"/../../meta/libraries/net/minecraft/client/1.21.1-*/client-1.21.1-*-srg.jar "$pack/clean-minecraft.jar" || exit 1 # for Sinytra Connector, see build.gradle
  # Essential would load more of itself and ask for its terms; Dynamic FPS slows a window that is not in front
  rm -f "$pack"/mods/Essential_*.jar "$pack"/mods/dynamic-fps-*.jar "$pack"/mods/solo-leveling-system-*.jar "$pack"/mods/hollow-crown-*.jar
  sed -i 's/^fullscreen:.*/fullscreen:false/;s/^pauseOnLostFocus:.*/pauseOnLostFocus:false/' "$pack/options.txt"
  echo "$(ls "$pack/mods" | wc -l) jars"
}

jars() {
  "$gradle" --offline -q --max-workers=3 :jar :hollowcrown:jar :campaign:jar 2>&1 | grep -A3 -E "error:|went wrong" | head -40
  rm -f "$pack"/mods/solo-leveling-system-*.jar "$pack"/mods/hollow-crown-*.jar "$pack"/mods/hunter-campaign-*.jar
  for d in build hollowcrown/build campaign/build; do cp "$(ls -t $d/libs/*.jar | grep -v sources | head -1)" "$pack/mods/" || exit 1; done
  # its path is too long for some Windows folders, and then the land of the centre is made wrongly
  unzip -l "$pack"/mods/hollow-crown-*.jar | grep -q initial_density_without_jaggedness.json || { echo "FAIL the Hollow Crown jar lacks initial_density_without_jaggedness.json"; exit 1; }
  ls "$pack/mods" | grep -E 'solo-leveling-system|hollow-crown|hunter-campaign'
}

part() {
  local name="$1" args=() log="$logs/$1.txt" want
  case "$name" in
    look) args=(-Ptrial=look) ;;
    chapter1) args=(-Ptrial=field -Pfield=scenes) ;;
    chapter[2-5]|ending|foes|people) args=(-Ptrial=field "-Pfield=$name") ;;
    land1) args=(-Ptrial=watch -Pviews=scenesland) ;;
    land2) args=(-Ptrial=watch -Pviews=chapter2land) ;;
    places) args=(-Ptrial=watch -Pviews=ending) ;;
    ash) OPT="from=c5_wall,to=c7_pass,$OPT"; args=(-Ptrial=road) ;;
    castle) OPT="from=c7_pass,to=c8_down,$OPT"; args=(-Ptrial=road) ;;
    wall) OPT="from=c5_wall,to=c6_mist,$OPT"; args=(-Ptrial=road) ;;
    home) OPT="from=c8_20,$OPT"; args=(-Ptrial=road) ;;
    bell) OPT="from=c8_down,$OPT"; args=(-Ptrial=road) ;;
    road) args=(-Ptrial=road) ;;
    map) args=(-Ptrial=map); OPT="rd=10,$OPT"; local world="${MAP:-campaign/run/map/world}"
      [ -f "$world/level.dat" ] && [ -d "$world/streamsreflowing" ] || { echo "no finished map at $world"; return 1; }
      rm -rf "$pack/saves/pack-trial-map"; mkdir -p "$pack/saves"; cp -r "$world" "$pack/saves/pack-trial-map" || return 1 ;;
    *) echo "no part $name"; return 1 ;;
  esac
  sed -i "s/^enableShaders=.*/enableShaders=$([ -n "$SHADERS" ] && echo true || echo false)/" "$pack/config/iris.properties"
  rm -f "$pack"/screenshots/*.png
  LIMIT="${LIMIT:-90m}" bash hollowcrown/tools/test-game.sh :campaign:runPackTrialClient "${args[@]}" "-Popt=$OPT" > "$log" 2>&1; local code=$?
  local to="campaign/run/pack-pictures/$name${SHADERS:+-shaders}"; rm -rf "${to:?}"; mkdir -p "$to"; mv "$pack"/screenshots/*.png "$to/" 2>/dev/null
  echo "== $name: exit $code, $(ls "$to" | wc -l) pictures in $to, log $log"
  grep -aE '\[pack (trial|road|map)\] |\[(field [a-z0-9 ]+|ending land|scene land|chapter2 land)\] .*(FAIL|PASSED)' "$log" | grep -avE 'picture |\.png' | sed -E 's/^.*(\[(pack|field|ending|scene|chapter2)[^]]*\])/\1/' | cut -c1-360
  # of ours, in what the game itself has to say
  grep -aE 'hunter_campaign|huntercampaign' "$log" | grep -aiE 'missing|unable|could not|failed|exception|error|mixin' | grep -avE '\[(pack|field|ending|scene|chapter2)[^]]*\]' | sed -E 's/^\[[^]]*\] *//' | cut -c1-240 | sort | uniq -c | sort -rn | head -12
  grep -aE 'Mixin apply .*failed|Game crashed|crash report|Critical injection failure' "$log" | cut -c1-240 | sort | uniq -c | head -5
  grep -qaE 'RESULT .*FAILED| FAIL ' "$log" && return 1
  grep -qaE 'PASSED|RESULT|\[ending land\] done' "$log"
}

bad=0
case "$1" in
  setup) setup "$2"; exit ;;
  jars) jars; exit ;;
  ""|-h|--help) sed -n "2,19p" "$0"; exit ;;
  all) set -- look chapter1 chapter2 chapter3 chapter4 chapter5 ending land1 land2 places ash castle bell ;;
esac
keep="$OPT"
for p in "$@"; do OPT="$keep"; part "$p" || { echo "FAIL: $p"; bad=1; }; done
[ $bad = 0 ] && echo "PASSED: $*"; exit $bad
