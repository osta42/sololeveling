#!/usr/bin/env bash
# The gates' quick pass, one game after another in one slot; each game's result lines go to run/round1/summary.log as it ends.
#   bash tools/gate-round.sh selftest:a2,s3 q1:b2-purge,a1-views,... q2:...
# Start it in the background. A game is one Gradle start, so sources brought in while one runs count from the next on.
mkdir -p run/round1; sum=run/round1/summary.log
for job in "$@"; do
  name="${job%%:*}"; list="${job#*:}"; log="run/round1/$name.log"
  if [[ "$name" == selftest* ]]; then
    LIMIT=30m bash hollowcrown/tools/test-game.sh runSelftestServer "-Pgates=$list" > "$log" 2>&1; code=$?
    { echo "== $name $list exit $code $(date +%H:%M) $(git rev-parse --short HEAD)"
      grep -h "FAIL\|PASSED:" "$log" | sed 's/.*selftest\] //' | sort -u | cut -c1-400
      grep -c "OutOfMemory" "$log" | sed 's/^/out of memory: /'; } >> "$sum"
  else
    LIMIT=2h bash hollowcrown/tools/test-game.sh runGateWorldsClient "-Ponly=$list" > "$log" 2>&1; code=$?
    { echo "== $name $list exit $code $(date +%H:%M) $(git rev-parse --short HEAD)"
      grep -h "RESULT\|LORD\|OUT \|lowest\|left for now\|FAIL" "$log" | sed 's/.*gateworlds\] //' | awk '!seen[$0]++' | cut -c1-430
      echo "errors:"; grep -h "/ERROR\]\|Exception" "$log" | grep -i "sololeveling\|Exception:" | grep -v "Error loading class" | sed 's/^\[[^]]*\] //' | sort | uniq -c | sort -rn | head -8 | cut -c1-260; } >> "$sum"
  fi
  echo "DONE $name exit $code" >> "$sum"
done
echo "ALL DONE" >> "$sum"
