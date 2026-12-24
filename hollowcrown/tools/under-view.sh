#!/usr/bin/env bash
# The Greywaste's ways down: pictures with the game's light, and the walk to every chest and back (see UnderView). No game.
#   bash hollowcrown/tools/slot.sh bash hollowcrown/tools/under-view.sh <view file> <out folder> [site,...]
# OVER=<folder with com/hollowcrown/*.java> draws with those classes in place of this branch's (another session's land, say).
cd "$(git rev-parse --show-toplevel)"
work=hollowcrown/build/render-valley; mkdir -p "$work"; : > "$work/none.txt"
export YLOW=${YLOW:-40} YHIGH=${YHIGH:-135}
bash hollowcrown/tools/render-valley.sh "$work/none.txt" "$work" || exit 1
cp="$work/classes;$(cat hollowcrown/build/blocks-cp.txt)"
if [ -n "$OVER" ]; then
  rm -rf "$work/over"; mkdir -p "$work/over"
  javac -nowarn -Xlint:none -proc:none -encoding UTF-8 -d "$work/over" -cp "$cp" "$OVER"/com/hollowcrown/*.java 2>&1 | grep -v '^Note'
  cp="$work/over;$cp"
fi
mkdir -p "$work/view"
javac -nowarn -Xlint:none -proc:none -encoding UTF-8 -d "$work/view" -cp "$cp" hollowcrown/tools/UnderView.java 2>&1 | grep -v '^Note'
java -Xmx3G -XX:+UseSerialGC -cp "$work/view;$cp" com.hollowcrown.UnderView "$@" 2>&1 | grep -v -E 'DEBUG|INFO|WARN|SLF4J'
