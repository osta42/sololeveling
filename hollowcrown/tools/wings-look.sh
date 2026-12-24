#!/usr/bin/env bash
# As look.sh, for the views in wings-views.txt: wings-look.sh <sheet name> <columns> <view name,...>
cd "$(git rev-parse --show-toplevel)"
bash hollowcrown/tools/render-citadel.sh views hollowcrown/tools/wings-views.txt hollowcrown/run/draw/$1 "$3" | grep -v '^Note' || true
java hollowcrown/tools/Sheet.java hollowcrown/run/draw/$1.png $2 $((1900 / $2)) $(for v in ${3//,/ }; do echo hollowcrown/run/draw/$1/$v.png; done)
