#!/usr/bin/env bash
# Every place where a garrison monster rises, in all 20 camps, whether its eyes would be inside a wall there, and which of the
# camps' own places do not take which monster (see StandCheck). No game. Once per worktree first: bash hollowcrown/tools/make-cp.sh
#   bash hollowcrown/tools/slot.sh bash hollowcrown/tools/stand-check.sh [old]
cd "$(git rev-parse --show-toplevel)"
cp="$(cat hollowcrown/build/blocks-cp.txt)"; classes=hollowcrown/build/stand/classes; mkdir -p "$classes"
javac -nowarn -Xlint:none -proc:none -encoding UTF-8 -d "$classes" -sourcepath hollowcrown/src/main/java -cp "$cp" hollowcrown/tools/StandCheck.java 2>&1 | grep -v '^Note'
java -cp "$classes;$cp" com.hollowcrown.StandCheck "$@" 2>&1 | grep -v -E 'DEBUG|INFO|WARN|SLF4J'
