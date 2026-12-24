#!/usr/bin/env bash
# A measuring run in the whole pack (see QcTrial.java). Run it in the background.
#   bash hollowcrown/tools/qc-trial.sh <views file with "#!" steps> <pack folder> [more gradle options]
# The result is in hollowcrown/run/qc-<name of the views file>.log, the pictures in <pack>/screenshots/qc-*.png.
cd "$(git rev-parse --show-toplevel)"
to=hollowcrown/src/main/java/com/hollowcrown/QcTrial.java
views="$1"; pack="$2"; shift 2
log="hollowcrown/run/qc-$(basename "$views" .txt).log"
trap 'rm -f "$to"' EXIT
cp hollowcrown/tools/QcTrial.java "$to"
bash hollowcrown/tools/test-game.sh :hollowcrown:runPackShotsClient "-Pviews=$views" -Pwait=9999999 "-PpackDir=$pack" "$@" > "$log" 2>&1
echo "exit $?"
grep -E "\[qc\]" "$log" | sed 's/.*\[qc\] //'
