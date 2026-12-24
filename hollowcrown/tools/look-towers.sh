#!/usr/bin/env bash
# As look.sh, for the views of citadel-tower-views.txt: look-towers.sh <sheet name> <columns> <view name,...>   -> hollowcrown/run/draw/<sheet name>.png
cd "$(git rev-parse --show-toplevel)"
bash hollowcrown/tools/render-citadel.sh views hollowcrown/tools/citadel-tower-views.txt hollowcrown/run/draw/$1 "$3" | grep -v '^Note' || true
java hollowcrown/tools/Sheet.java hollowcrown/run/draw/$1.png $2 $((1900 / $2)) $(for v in ${3//,/ }; do echo hollowcrown/run/draw/$1/$v.png; done)
