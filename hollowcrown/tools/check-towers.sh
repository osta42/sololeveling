#!/usr/bin/env bash
# Compares the towers and the chapel's end with a castle saved by render-citadel.sh: check-towers.sh <old file>. Run render-citadel.sh once first.
cd "$(git rev-parse --show-toplevel)"; root="$(pwd -W 2>/dev/null || pwd)"; work="$root/hollowcrown/build/render"
bash hollowcrown/tools/render-citadel.sh probe 0 120 0 >/dev/null # brings the compiled classes up to date
javac -nowarn -Xlint:none -proc:none -encoding UTF-8 -d "$work/classes" -cp "$work/classes;$(cat "$work/cp.txt")" hollowcrown/tools/TowerCheck.java 2>&1 | grep -v '^Note'
java -Dlog4j2.configurationFile="file:///${work// /%20}/log4j2.xml" -Xmx3G -cp "$work/classes;$(cat "$work/cp.txt")" com.hollowcrown.TowerCheck "$1" 2>&1 | grep -v -E 'DEBUG|INFO|WARN|SLF4J'
