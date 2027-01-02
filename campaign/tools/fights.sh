#!/usr/bin/env bash
# Is each fight fair? Three hands that play like people (clumsy, ordinary, good) fight the fights of chapters 1 to 5 several times.
#   bash campaign/tools/fights.sh            all five chapters, two games at a time
#   bash campaign/tools/fights.sh 1 4greer   a chapter, or one fight of it (chapter and name)
#   bash campaign/tools/fights.sh 6 7 8      the last chapters, with the real creatures of the other mods: their jars are copied from the
#                                            trial pack (PACK=<its folder>, made by pack-trial.sh setup) into the game's own test folder
# FIGHTS_KIT=full: with class, skills and the gear of the level (plain: an iron sword; from chapter 6 on a diamond set). FIGHTS_ALONE=off: without Alone.java
# FIGHTS_RUNS=5 runs for each hand, FIGHTS_WEAPON=sword (axe, shield). Logs: campaign/run/fights-<what>.txt. Prints the table's rows.
cd "$(git rev-parse --show-toplevel)" || exit 1
bash campaign/tools/compile.sh || exit 1
[ $# -eq 0 ] && set -- 1 2 3 4 5
run="campaign/run"; mkdir -p "$run"; export FIGHTS_RUNS="${FIGHTS_RUNS:-5}" FIGHTS_WEAPON="${FIGHTS_WEAPON:-sword}" FIGHTS_KIT="${FIGHTS_KIT:-plain}"
all=("$@")
common="$(git rev-parse --path-format=absolute --git-common-dir)"
PACK="${PACK:-$(ls -d campaign/run/pack "$common"/../.claude/worktrees/campaign/campaign/run/pack 2>/dev/null | while read -r d; do [ -n "$(ls "$d"/mods/*ataclysm*.jar 2>/dev/null)" ] && echo "$d" && break; done)}"
late() { # the creatures and the metal the last chapters need, and no more of the pack
  local to="$run/field-fights$1"; rm -rf "${to:?}/mods" "${to:?}/config"; mkdir -p "$to/mods" "$to/config"
  for jar in BOMD- CerbonsAPI- cloth-config- geckolib- "L_Ender's Cataclysm" lionfishapi- curios- legendary_monsters- silent-gear- silent-lib- attributefix- bookshelf- prickle-; do
    cp "$PACK/mods/$jar"*.jar "$to/mods/" || { echo "FAIL no $jar in $PACK/mods"; return 1; }
  done
  cp -r "$PACK"/config/{attributefix,bosses_of_mass_destruction.json5,cataclysm-common.toml,legendary_monsters-common.toml,silentgear-common.toml,solo_leveling-*.toml} "$to/config/"
}
lane() {
  for ((i = $1; i < ${#all[@]}; i += 2)); do
    t="${all[$i]}"; log="$run/fights-$t$([ "$FIGHTS_KIT" = plain ] || echo "-$FIGHTS_KIT").txt"
    case "$t" in [678]*) late "$t" || continue ;; esac
    LIMIT="${LIMIT:-90m}" NEED=5 bash hollowcrown/tools/test-game.sh :campaign:runFieldServer -x :campaign:compileJava "-Pfield=fights$t" > "$log" 2>&1
    grep -q "\[field fights\] \(PASSED\|FAILED\)" "$log" || echo "$t: NO RESULT, see $log"
    sed -n 's/.*\[field fights\] ROW //p' "$log"
    grep -o "\[field fights\] FAIL .*" "$log" | sed 's/\[field fights\] /   /'
  done
}
lane 0 & sleep 1; lane 1 & wait
