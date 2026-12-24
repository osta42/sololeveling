#!/usr/bin/env bash
# The Greywaste drawn without the game, like render-valley.sh, but with the mod's own blocks (loose ash and cinders) in their own textures.
#   YLOW=50 YHIGH=145 bash hollowcrown/tools/slot.sh bash hollowcrown/tools/render-waste.sh <view file> <out folder> [name part,...]
set -e
cd "$(git rev-parse --show-toplevel)"
own=hollowcrown/build/render-waste; mkdir -p "$own"
# render-valley.sh's own recipe in a folder of its own, with three lines changed in the class it makes
sed -e 's#hollowcrown/build/render-valley#hollowcrown/build/render-waste#g' \
 -e "s#hollowcrown/src/main/java#${SRC:-hollowcrown/src/main/java}#g" \
 -e 's#^cp="$(cat hollowcrown/build/blocks-cp.txt)"#java hollowcrown/tools/RenderOwn.java "$work/src/RenderPlace.java"\ncp="hollowcrown/src/main/resources;$(cat hollowcrown/build/blocks-cp.txt)"#' \
 hollowcrown/tools/render-valley.sh > "$own/run.sh"
bash "$own/run.sh" "$@"
