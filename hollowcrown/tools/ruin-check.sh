#!/usr/bin/env bash
# Outer camps checked without the game: guards' places, ways out, floating blocks, banners (see RuinCheck).
#   bash hollowcrown/tools/ruin-check.sh [camp name ...]     the four camps in ruins if none is named
# Also writes a view list for those camps to hollowcrown/build/ruins/views.txt. ruin-camp-views.txt is that list for the four:
#   YLOW=60 YHIGH=125 bash hollowcrown/tools/slot.sh bash hollowcrown/tools/render-valley.sh hollowcrown/tools/ruin-camp-views.txt <out folder> above,road,inside
set -e -o pipefail
cd "$(git rev-parse --show-toplevel)"
bash hollowcrown/tools/make-cp.sh
bash hollowcrown/tools/slot.sh compile
[ $# -gt 0 ] || set -- pass-edge frost-edge ember-edge verdant-edge
main=hollowcrown/build/classes/java/main; out=hollowcrown/build/ruins/classes; mkdir -p "$out"
cp="$main;$(cat hollowcrown/build/blocks-cp.txt)"
javac -nowarn -Xlint:none -proc:none -encoding UTF-8 -d "$out" -cp "$cp" hollowcrown/tools/RuinCheck.java
java -Xmx1G -XX:+UseSerialGC -cp "$out;$cp" com.hollowcrown.RuinCheck "$@" views=hollowcrown/build/ruins/views.txt 2>&1 | { grep -v -E 'DEBUG|INFO|WARN|SLF4J' || true; }
