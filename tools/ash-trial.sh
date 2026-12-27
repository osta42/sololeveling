#!/usr/bin/env bash
# Vael in the real game, both mods, a new world: his place by day and night, every attack, a fight to the end, one with two hunters.
#   bash tools/ash-trial.sh [place,acts,fight,two,strong,leave,sign] [more gradle arguments]
# Pictures: run/ash-trial/screenshots. Findings: "[ash trial]" lines, printed at the end. Takes one test slot. Always in the background.
cd "$(git rev-parse --show-toplevel)"
S=src/main/java/com/sololeveling
clean() { rm -f $S/AshTrial.java $S/client/AshTrialClient.java build/classes/java/main/com/sololeveling/AshTrial*.class build/classes/java/main/com/sololeveling/client/AshTrialClient*.class; }
trap clean EXIT
cp tools/ash-trial/AshTrial.java $S/; cp tools/ash-trial/AshTrialClient.java $S/client/
parts="${1:-place,acts,fight,two}"; shift
rm -rf run/ash-trial/saves; mkdir -p run/ash-trial
bash hollowcrown/tools/test-game.sh -I tools/ash-trial/run.gradle runAshTrialClient "-Pparts=$parts" "$@" > run/ash-trial/log.txt 2>&1
grep -a "\[ash trial\]" run/ash-trial/log.txt | sed 's/^.*\[ash trial\] //' | cut -c1-600
grep -aE "error: |TRIAL ERROR|Exception in|crash report|BUILD " run/ash-trial/log.txt | sort | uniq -c | head -20
