#!/usr/bin/env bash
# The straight parts and the glass garden against a saved castle: wings-check.sh <file from render-citadel.sh save>
set -e
cd "$(git rev-parse --show-toplevel)"
w="$(pwd -W 2>/dev/null || pwd)/hollowcrown/build/render"; cp="$w/classes;$(cat "$w/cp.txt")"
javac -nowarn -Xlint:none -proc:none -encoding UTF-8 -d "$w/classes" -cp "$cp" -sourcepath "hollowcrown/src/main/java" hollowcrown/tools/RenderCitadel.java hollowcrown/tools/WingsCheck.java 2>&1 | grep -v ^Note || true
java -Dlog4j2.configurationFile="file:///${w// /%20}/log4j2.xml" -Xmx3G -Xshare:auto -cp "$cp" com.hollowcrown.WingsCheck "$1" 2>&1 | grep -v -E 'DEBUG|INFO|WARN|SLF4J'
