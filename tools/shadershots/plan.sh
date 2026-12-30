#!/bin/sh
# A plan for the camera: sh plan.sh <picture prefix> <preset file in run/shaderpacks> [scene names...]  (none: all of scenes.txt)
# goes to the first scene before loading the preset: Iris builds each dimension on its own, and slowly
p=$1; echo "gui off"; c=$2; shift 2; last=
while IFS='|' read -r n dim pos time; do
  [ $# -gt 0 ] && case " $* " in *" $n "*) ;; *) continue;; esac
  [ -n "$last" ] || { echo "cmd execute in $dim run tp @s $pos"; echo "wait 40"; echo "config $c"; }
  echo "cmd time set $time"; echo "cmd execute in $dim run tp @s $pos"
  k="$dim $(echo "$pos" | cut -d. -f1)"; [ "$k" = "$last" ] || echo "wait ${GO:-120}"; last=$k
  echo "settle 40"; echo "shot $p-$n"
done < scenes.txt
