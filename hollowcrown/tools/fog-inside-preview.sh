#!/usr/bin/env bash
# Pictures of the storm within the fog without the game (seconds instead of a test client). Shots: see FogInsidePreview.java.
#   bash hollowcrown/tools/slot.sh bash hollowcrown/tools/fog-inside-preview.sh <out folder> <shot> [<shot> ...]
#   e.g. in02:2:90:0:1.5:1   (2 blocks deep, facing the Greywaste, 1.5 seconds after stepping in, full day)
out="$(cygpath -m "$(realpath -m "$1")")"; shift
cd "$(git rev-parse --show-toplevel)/hollowcrown"; mkdir -p build/fog-preview
cp="$(cat build/blocks-cp.txt)"; src=src/main/java/com/hollowcrown
javac -nowarn -cp "$cp" -sourcepath src/main/java -d build/fog-preview tools/FogInsidePreview.java && java -cp "build/fog-preview;$cp" com.hollowcrown.client.FogInsidePreview "$out" "$@"
