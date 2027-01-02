#!/usr/bin/env bash
# Is each fight fair? Three hands that play like people (clumsy, ordinary, good) fight the fights of chapters 1 to 5 several times.
#   bash campaign/tools/fights.sh            all five chapters, two games at a time
#   bash campaign/tools/fights.sh 1 4greer   a chapter, or one fight of it (chapter and name)
# FIGHTS_RUNS=5 runs for each hand, FIGHTS_WEAPON=sword (axe, shield). Logs: campaign/run/fights-<what>.txt. Prints the table's rows.
cd "$(git rev-parse --show-toplevel)" || exit 1
bash campaign/tools/compile.sh || exit 1
[ $# -eq 0 ] && set -- 1 2 3 4 5
run="campaign/run"; mkdir -p "$run"; export FIGHTS_RUNS="${FIGHTS_RUNS:-5}" FIGHTS_WEAPON="${FIGHTS_WEAPON:-sword}"
all=("$@")
lane() {
  for ((i = $1; i < ${#all[@]}; i += 2)); do
    t="${all[$i]}"; log="$run/fights-$t.txt"
    LIMIT="${LIMIT:-90m}" NEED=5 bash hollowcrown/tools/test-game.sh :campaign:runFieldServer "-Pfield=fights$t" > "$log" 2>&1
    grep -q "\[field fights\] \(PASSED\|FAILED\)" "$log" || echo "$t: NO RESULT, see $log"
    sed -n 's/.*\[field fights\] ROW //p' "$log"
    grep -o "\[field fights\] FAIL .*" "$log" | sed 's/\[field fights\] /   /'
  done
}
lane 0 & sleep 1; lane 1 & wait
