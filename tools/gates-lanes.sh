#!/usr/bin/env bash
# G1, G2 and the first part of G3 of docs/gates/TESTS-OTHER-PC.md in four lanes at once, for the testing PC (16 cores, 31 GB).
#   bash tools/gates-lanes.sh          in the background; DRY=yes only says what it would do
# Every lane is a worktree with a run folder of its own, so no two games share a test world. A lane starts when the one
# before has had its minute, and test-game.sh still waits for 6 GB of free memory before each game: with less memory
# free it becomes slower, not wrong. What is measured in frames (a1) and the whole pack run alone, afterwards.
cd "$(git rev-parse --show-toplevel)" || exit 1
[ "$(hostname)" != eddiespc ] || [ "$DRY" = yes ] || { echo "Not on eddiespc: tests run on the testing PC only (owner, 2026-12-26)."; exit 1; }
[ -d libs ] || [ "$DRY" = yes ] || { echo "No libs folder here: run this in the folder tools/test-pc-setup.sh was run in."; exit 1; }
export SLOTS="b c d e"
top="$PWD"; out="$top/run/lanes"; mkdir -p "$out"; at="$(git rev-parse HEAD)"; began=$(date +%s)
lane() { # lane <number> <work for gate-round.sh> [client]
  n="$1"; dir="$top/.claude/worktrees/lane-$n"; work="$2"; client="$3"
  if [ "$DRY" = yes ]; then echo "lane $n in $dir: $work ${client:+and the client self-test}"; return; fi
  if [ -d "$dir" ]; then git -C "$dir" checkout -q --detach "$at" || return 1; else git worktree add -q --detach "$dir" "$at" || return 1; fi
  mkdir -p "$dir/libs" && cp -r libs/. "$dir/libs/" && rm -f "$dir/run/round1/summary.log"
  ( cd "$dir" || exit 1
    bash tools/gate-round.sh $work
    if [ -n "$client" ]; then
      bash hollowcrown/tools/test-game.sh runSelftestClient -PwithTooltips -PwithJei -PwithPuffish > run/round1/client.log 2>&1
      { echo "== client self-test exit $? $(date +%H:%M)"; grep -h "FAIL\|SUMMARY" run/round1/client.log | sed 's/.*selftest\] //' | sort -u | cut -c1-400; echo "DONE client"; } >> run/round1/summary.log
    fi ) > "$out/lane-$n.log" 2>&1 &
}
lane 1 "selftest2:e1,e2,e5,e6,d1 selftest6:s1,s2,s3,s5,s6"; [ "$DRY" = yes ] || sleep 60
lane 2 "selftest3:d5,d6,d7,c1,c2" client;                   [ "$DRY" = yes ] || sleep 60
lane 3 "selftest4:c5,c7,b1,b2,b3 q11:s1-purge,c1-views";    [ "$DRY" = yes ] || sleep 60
lane 4 "selftest5:a1,a2,a3,a4,a7"
wait
[ "$DRY" = yes ] && exit 0
for n in 1 2 3 4; do echo "######## lane $n"; cat "$top/.claude/worktrees/lane-$n/run/round1/summary.log"; done | tee "$out/summary.log"
echo "commit $at, $(( ($(date +%s) - began) / 60 )) minutes"
echo "self-test parts passed: $(grep -c "^PASSED:.* 0 failed" "$out/summary.log") of 5; client: $(grep -h SUMMARY "$out/summary.log" || echo NO ANSWER); fights won: $(grep "RESULT .*WON after" "$out/summary.log" | grep -vc "NOT WON") of 1"
grep -h "FAIL\|NOT WON\|out of memory: [1-9]" "$out/summary.log"
