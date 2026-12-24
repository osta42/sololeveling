#!/usr/bin/env bash
# Draws some views and lays them on one sheet: look.sh <sheet name> <columns> <view name,...>   -> hollowcrown/run/draw/<sheet name>.png
cd "$(git rev-parse --show-toplevel)"
bash hollowcrown/tools/render-citadel.sh views hollowcrown/tools/citadel-views.txt hollowcrown/run/draw/$1 "$3" | grep -v '^Note' || true
java -Xshare:auto -XX:TieredStopAtLevel=1 -cp hollowcrown/build/render/classes Sheet hollowcrown/run/draw/$1.png $2 $((1900 / $2)) $(for v in ${3//,/ }; do echo hollowcrown/run/draw/$1/$v.png; done)
