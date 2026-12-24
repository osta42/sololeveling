#!/usr/bin/env bash
# Every place where a garrison monster rises, in every camp, and whether its eyes would be inside a wall there (see StandCheck). No game.
#   bash hollowcrown/tools/block-check.sh save <file>   first, which compiles the mod; then: bash hollowcrown/tools/stand-check.sh [old]
cd "$(git rev-parse --show-toplevel)"
cp="$(cat hollowcrown/build/blocks-cp.txt)"; classes=hollowcrown/build/blocks/classes
javac -nowarn -Xlint:none -proc:none -encoding UTF-8 -d "$classes" -cp "$classes;$cp" hollowcrown/tools/StandCheck.java 2>&1 | grep -v '^Note'
java -cp "$classes;$cp" com.hollowcrown.StandCheck "$@" 2>&1 | grep -v -E 'DEBUG|INFO|WARN|SLF4J'
